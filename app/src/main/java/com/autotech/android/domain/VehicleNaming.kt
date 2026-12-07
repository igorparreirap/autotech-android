package com.autotech.android.domain

// #TCC veiculo / nome exibido
object VehicleNaming {

    const val MAX_LENGTH = 40

    fun original(brand: String, model: String): String = "$brand $model".trim()

    fun display(nickname: String?, brand: String, model: String): String =
        nickname?.takeIf { it.isNotBlank() } ?: original(brand, model)

    fun short(nickname: String?, model: String): String =
        nickname?.takeIf { it.isNotBlank() } ?: model

    fun normalizeNickname(input: String?, brand: String, model: String): String? =
        input?.trim()?.take(MAX_LENGTH)
            ?.takeIf { it.isNotBlank() && !it.equals(original(brand, model), ignoreCase = true) }
}
