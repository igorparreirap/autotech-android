package com.autotech.android.data.repository

import com.autotech.android.data.local.dao.MaintenanceCycleDao
import com.autotech.android.data.local.dao.MaintenanceDao
import com.autotech.android.data.local.dao.VehicleDao
import com.autotech.android.data.local.entity.MaintenanceCycleEntity
import com.autotech.android.data.local.entity.MaintenanceRecordEntity
import com.autotech.android.domain.OdometerRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// #TCC manutencao / repositorio
class MaintenanceRepository(
    private val maintenanceDao: MaintenanceDao,
    private val vehicleDao: VehicleDao,
    private val cycleDao: MaintenanceCycleDao,
    private val pendingDao: com.autotech.android.data.local.dao.PendingMaintenanceDao,
    private val receiptDao: com.autotech.android.data.local.dao.ReceiptDao,
    private val vehicleRepository: VehicleRepository
) {

    fun observeRecords(vehicleId: Long): Flow<List<MaintenanceRecordEntity>> =
        maintenanceDao.observeByVehicle(vehicleId)

    // #TCC comprovante / lista das manutencoes
    fun observeReceipts(vehicleId: Long): Flow<Map<Long, List<String>>> =
        receiptDao.observeMaintenanceByVehicle(vehicleId).map { l -> l.groupBy({ it.maintenanceRecordId ?: 0L }, { it.path }) }

    suspend fun listReceipts(vehicleId: Long): Map<Long, List<String>> =
        receiptDao.listMaintenanceByVehicle(vehicleId).groupBy({ it.maintenanceRecordId ?: 0L }, { it.path })

    // #TCC manutencao / salvar no banco / registrar
    suspend fun addRecord(
        record: MaintenanceRecordEntity,
        updateVehicleOdometerTo: Long?,
        receipts: List<String> = emptyList()
    ): Result<Long> {
        val vehicle = vehicleDao.getById(record.vehicleId) ?: return Result.failure(IllegalStateException("Veículo não encontrado."))
        OdometerRules.validateAgainstOdometer(record.eventKm, vehicle.currentOdometerKm, updateVehicleOdometerTo).onFailure {
            return Result.failure(it)
        }
        if (updateVehicleOdometerTo != null) {
            OdometerRules.validateEventVsCurrent(record.eventKm, updateVehicleOdometerTo).onFailure { return Result.failure(it) }
            OdometerRules.validateNoOdometerRegression(updateVehicleOdometerTo, vehicleRepository.maxHistoricalKm(record.vehicleId))
                .onFailure { return Result.failure(it) }
        }
        OdometerRules.validateTimeline(record.eventDateMillis, record.eventKm, vehicleRepository.odometerEvents(record.vehicleId))
            .onFailure { return Result.failure(it) }
        val id = maintenanceDao.insert(record)
        if (receipts.isNotEmpty()) {
            val now = System.currentTimeMillis()
            receiptDao.insertAll(receipts.mapIndexed { i, p -> com.autotech.android.data.local.entity.ReceiptEntity(maintenanceRecordId = id, fuelRecordId = null, path = p, position = i, createdAtMillis = now) })
        }
        pendingDao.deleteByItem(record.vehicleId, record.itemKey)
        if (updateVehicleOdometerTo != null) {
            val fresh = vehicleDao.getById(record.vehicleId)
            if (fresh != null && updateVehicleOdometerTo >= fresh.currentOdometerKm) {
                vehicleDao.update(fresh.copy(currentOdometerKm = updateVehicleOdometerTo))
            }
        }
        return Result.success(id)
    }

    // #TCC pdf / dados das manutencoes
    suspend fun listForPdf(vehicleId: Long): List<MaintenanceRecordEntity> =
        maintenanceDao.listByVehicle(vehicleId)

    fun observePendingByUser(userId: Long) = pendingDao.observeByUser(userId)

    fun observePending(vehicleId: Long) = pendingDao.observeByVehicle(vehicleId)

    suspend fun listPending(vehicleId: Long) = pendingDao.listByVehicle(vehicleId)

    suspend fun getPending(id: Long) = pendingDao.getById(id)

    // #TCC servico pendente / ja fiz / criar
    suspend fun markDone(vehicleId: Long, itemKey: String, doneDateMillis: Long): Long =
        pendingDao.upsert(
            com.autotech.android.data.local.entity.PendingMaintenanceEntity(
                vehicleId = vehicleId,
                itemKey = itemKey,
                doneDateMillis = doneDateMillis,
                createdAtMillis = System.currentTimeMillis()
            )
        )

    // #TCC servico pendente / desfazer ja fiz
    suspend fun undoPending(id: Long) = pendingDao.deleteById(id)

    suspend fun lastCycleFor(vehicleId: Long, itemKey: String): MaintenanceCycleEntity? {
        val dates = maintenanceDao.listByVehicle(vehicleId).associate { it.id to it.eventDateMillis }
        return cycleDao.observeByVehicle(vehicleId).first()
            .filter { it.itemKey == itemKey }
            .maxByOrNull { dates[it.linkedMaintenanceId] ?: 0L }
    }

    // #TCC ciclo / personalizado / intervalo de troca / RF-11
    suspend fun addCustomCycle(
        vehicleId: Long,
        maintenanceId: Long,
        itemKey: String,
        intervalKm: Int?,
        intervalMonths: Int?
    ): Long {
        return cycleDao.insert(
            MaintenanceCycleEntity(
                vehicleId = vehicleId,
                linkedMaintenanceId = maintenanceId,
                itemKey = itemKey,
                intervalKm = intervalKm,
                intervalMonths = intervalMonths
            )
        )
    }

    fun observeCycles(vehicleId: Long): Flow<List<MaintenanceCycleEntity>> =
        cycleDao.observeByVehicle(vehicleId)
}
