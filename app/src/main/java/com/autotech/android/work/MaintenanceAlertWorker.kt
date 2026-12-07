package com.autotech.android.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.autotech.android.AutoTechApplication
import com.autotech.android.data.mapper.toCycleInputs
import com.autotech.android.domain.ReminderSchedule
import kotlinx.coroutines.flow.first
import java.util.Calendar

class MaintenanceAlertWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    // #TCC segundo plano / verificacao com app fechado / silencio 22h as 8h
    override suspend fun doWork(): Result {
        val app = applicationContext as? AutoTechApplication ?: return Result.success()
        if (app.currentUserId == null) app.restoreSession()
        val uid = app.currentUserId ?: return Result.success()

        val immediate = inputData.getBoolean(AlertScheduler.KEY_IMMEDIATE, false)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (!immediate && hour !in QUIET_END until QUIET_START) return Result.success()
        if (!ReminderNotifier.canPost(app)) return Result.success()

        val store = ReminderStore(app)
        val now = System.currentTimeMillis()
        for (vehicle in app.graph.vehicleRepository.listVehicles(uid)) {
            val cycles = app.graph.maintenanceRepository.observeCycles(vehicle.id).first()
            val records = app.graph.maintenanceRepository.listForPdf(vehicle.id)
            val pending = app.graph.maintenanceRepository.listPending(vehicle.id).map { it.itemKey }.toSet()
            for (r in ReminderSchedule.due(vehicle.currentOdometerKm, toCycleInputs(cycles, records), now, pending)) {
                val key = ReminderNotifier.key(vehicle.id, r)
                if (ReminderSchedule.shouldNotify(r.stage, store.lastStage(key)) || store.snoozeDue(key, now)) {
                    ReminderNotifier.post(app, vehicle, r)
                    store.save(key, r.stage, now)
                    store.clearSnooze(key)
                }
            }
        }
        return Result.success()
    }

    companion object {
        const val QUIET_END = 8
        const val QUIET_START = 22
    }
}
