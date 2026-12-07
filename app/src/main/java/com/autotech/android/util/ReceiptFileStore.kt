package com.autotech.android.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class PendingReceipt(
    val tempPath: String,
    val originalName: String,
    val extension: String
)

// #TCC comprovante / arquivos
object ReceiptFileStore {

    private const val DIR = "comprovantes"
    private const val PENDING = ".pendentes"

    fun dir(context: Context): File = File(context.filesDir, DIR).apply { mkdirs() }

    private fun pendingDir(context: Context): File = File(dir(context), PENDING).apply { mkdirs() }

    // #TCC comprovante / copiar arquivo escolhido
    suspend fun stage(context: Context, uri: Uri): PendingReceipt? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            } ?: "arquivo"
            val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT).takeIf { it.isNotBlank() && it.length <= 8 }
                ?: resolver.getType(uri)?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
                ?: "bin"
            val out = File(pendingDir(context), "${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input -> out.outputStream().use { input.copyTo(it) } }
                ?: return@runCatching null
            PendingReceipt(out.absolutePath, name, ext)
        }.getOrNull()
    }

    private fun clean(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').ifBlank { "x" }

    fun baseName(kind: String, vehicleModel: String?, plate: String?, item: String?, dateMillis: Long): String {
        val vehicle = listOfNotNull(vehicleModel, plate).joinToString("-").ifBlank { "Veiculo" }
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(dateMillis))
        return listOfNotNull(clean(kind), clean(vehicle), item?.let { clean(it) }, date).joinToString("_")
    }

    // #TCC comprovante / salvar com nome final
    fun finalize(context: Context, pending: PendingReceipt, baseName: String): String? {
        val src = File(pending.tempPath)
        if (!src.exists()) return null
        var target = File(dir(context), "$baseName.${pending.extension}")
        var n = 2
        while (target.exists()) {
            target = File(dir(context), "${baseName}_$n.${pending.extension}")
            n++
        }
        return if (src.renameTo(target)) target.absolutePath else null
    }

    fun finalizeAll(context: Context, pending: List<PendingReceipt>, baseName: String): List<Pair<String, PendingReceipt>> =
        pending.mapNotNull { p -> finalize(context, p, baseName)?.let { it to p } }

    fun revertAll(saved: List<Pair<String, PendingReceipt>>) {
        saved.forEach { (path, p) -> revert(path, p) }
    }

    fun revert(finalPath: String, pending: PendingReceipt) {
        runCatching { File(finalPath).renameTo(File(pending.tempPath)) }
    }

    // #TCC comprovante / descartar / apagar
    fun discard(pending: PendingReceipt?) {
        pending?.let { runCatching { File(it.tempPath).delete() } }
    }

    fun cleanupPending(context: Context) {
        val limit = System.currentTimeMillis() - 86_400_000L
        pendingDir(context).listFiles()?.filter { it.lastModified() < limit }?.forEach { it.delete() }
    }

    // #TCC comprovante / abrir em outro app / fileprovider
    fun open(context: Context, path: String) {
        val file = File(path)
        if (!file.exists()) {
            Toast.makeText(context, "Arquivo do comprovante não encontrado.", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.extension.lowercase(Locale.ROOT)) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, mime)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            context.startActivity(Intent.createChooser(intent, "Abrir comprovante").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Nenhum aplicativo para abrir este tipo de arquivo.", Toast.LENGTH_SHORT).show()
        }
    }
}
