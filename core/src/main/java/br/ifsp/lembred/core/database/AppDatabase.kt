package br.ifsp.lembred.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import br.ifsp.lembred.core.database.converter.LocalDateTimeConverter
import br.ifsp.lembred.core.database.daos.*
import br.ifsp.lembred.core.database.entities.*

@Database(
    entities = [
        MedicationCompartmentAssignmentEntity::class,
        MedicationAlarmEntity::class,
        MedicationStockReminderEntity::class,
        MedicationEntity::class,
        MedicationHistoryEntity::class,
        PendingSyncEntity::class
    ],
    version = 14,
    exportSchema = true
)
@TypeConverters(LocalDateTimeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicationCompartmentDao(): MedicationCompartmentDao
    abstract fun medicationAlarmDao(): MedicationAlarmDao
    abstract fun medicationStockReminderDao(): MedicationStockReminderDao
    abstract fun medicationDao(): MedicationDao
    abstract fun medicationHistoryDao(): MedicationHistoryDao
    abstract fun pendingSyncDao(): PendingSyncDao
}