package br.ifsp.lembred.core.di

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import br.ifsp.lembred.core.database.AppDatabase
import br.ifsp.lembred.core.database.DatabaseManager
import br.ifsp.lembred.core.repository.MedicationRepository
import br.ifsp.lembred.core.repository.MedicationRepositoryImpl
import br.ifsp.lembremed.core.session.SessionManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS medication_compartment_assignments (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId TEXT NOT NULL,
                medicationId TEXT NOT NULL,
                compartmentId TEXT NOT NULL
            )
            """.trimIndent()
        )

        database.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS index_medication_compartment_assignments_userId_compartmentId 
            ON medication_compartment_assignments(userId, compartmentId)
            """.trimIndent()
        )

        database.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS index_medication_compartment_assignments_userId_medicationId 
            ON medication_compartment_assignments(userId, medicationId)
            """.trimIndent()
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS medication_compartment_assignments (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId TEXT NOT NULL,
                medicationId TEXT NOT NULL,
                compartmentId TEXT NOT NULL
            )
            """.trimIndent()
        )

        database.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS index_medication_compartment_assignments_userId_compartmentId 
            ON medication_compartment_assignments(userId, compartmentId)
            """.trimIndent()
        )

        database.execSQL(
            """
            CREATE UNIQUE INDEX IF NOT EXISTS index_medication_compartment_assignments_userId_medicationId 
            ON medication_compartment_assignments(userId, medicationId)
            """.trimIndent()
        )
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("DROP TABLE IF EXISTS medication_alarms")

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS medication_alarms (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId TEXT NOT NULL,
                medicationId TEXT NOT NULL,
                hour INTEGER NOT NULL,
                minute INTEGER NOT NULL,
                isAM INTEGER NOT NULL,
                days TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE medication_alarms ADD COLUMN isInProgress INTEGER NOT NULL DEFAULT 1")
        database.execSQL("ALTER TABLE medication_compartment_assignments ADD COLUMN isInProgress INTEGER NOT NULL DEFAULT 1")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS medication_stock_reminder (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                medicationId TEXT NOT NULL,
                userId TEXT NOT NULL,
                enabled INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                threshold INTEGER NOT NULL,
                isInProgress INTEGER NOT NULL
            )
        """.trimIndent())
    }
}
val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE medication_alarms ADD COLUMN dose INTEGER NOT NULL DEFAULT 1")
    }
}
val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS medications (
                id TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                concentration TEXT NOT NULL,
                pharmaceuticalForm TEXT NOT NULL,
                manufacturer TEXT NOT NULL,
                holder TEXT NOT NULL,
                register TEXT NOT NULL,
                process TEXT NOT NULL,
                lastUpdate INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_9_10 = object : Migration(9, 10) {
    override fun migrate(database: SupportSQLiteDatabase) {
    }
}

val MIGRATION_10_11 = object : Migration(10, 11) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS medications_new (
                id TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                compartmentId TEXT,
                compartmentInProgress INTEGER NOT NULL DEFAULT 1,
                stockEnabled INTEGER NOT NULL DEFAULT 0,
                stockQuantity INTEGER NOT NULL DEFAULT 0,
                stockThreshold INTEGER NOT NULL DEFAULT 0,
                stockInProgress INTEGER NOT NULL DEFAULT 1,
                userId TEXT NOT NULL,
                lastUpdate INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        database.execSQL(
            """
            INSERT INTO medications_new (id, name, userId, lastUpdate)
            SELECT id, name, '' as userId, lastUpdate
            FROM medications
            """.trimIndent()
        )

        database.execSQL("DROP TABLE medications")

        database.execSQL("ALTER TABLE medications_new RENAME TO medications")
    }
}

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Criar tabela medication_history
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS medication_history (
                medicationId TEXT NOT NULL,
                date TEXT NOT NULL,
                alarmId TEXT,
                status TEXT NOT NULL,
                scheduledTime TEXT NOT NULL,
                takenTime INTEGER,
                createdAt INTEGER NOT NULL,
                userId TEXT NOT NULL,
                PRIMARY KEY(medicationId, date)
            )
            """.trimIndent()
        )

        // Criar tabela pending_sync
        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS pending_sync (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                entityType TEXT NOT NULL,
                entityId TEXT NOT NULL,
                action TEXT NOT NULL,
                data TEXT NOT NULL,
                createdAt INTEGER NOT NULL,
                userId TEXT NOT NULL,
                retryCount INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Migration 12 to 13 - empty migration if needed
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Adicionar colunas de duração à tabela medication_stock_reminder
        database.execSQL("ALTER TABLE medication_stock_reminder ADD COLUMN durationType TEXT NOT NULL DEFAULT 'sem_data'")
        database.execSQL("ALTER TABLE medication_stock_reminder ADD COLUMN startDate INTEGER NOT NULL DEFAULT ${System.currentTimeMillis()}")
        database.execSQL("ALTER TABLE medication_stock_reminder ADD COLUMN endDate INTEGER")
        database.execSQL("ALTER TABLE medication_stock_reminder ADD COLUMN durationDays INTEGER")
    }
}

val CoreModule = module {
    single {
        Room.databaseBuilder(
            get(),
            AppDatabase::class.java,
            "lembremed_database"
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
                MIGRATION_7_8,
                MIGRATION_8_9,
                MIGRATION_9_10,
                MIGRATION_10_11,
                MIGRATION_11_12,
                MIGRATION_12_13,
                MIGRATION_13_14
            )
            .build()
    }

    // DAOs compartilhados
    single { get<AppDatabase>().medicationCompartmentDao() }
    single { get<AppDatabase>().medicationAlarmDao() }
    single { get<AppDatabase>().medicationStockReminderDao() }
    single { get<AppDatabase>().medicationDao() }
    single { get<AppDatabase>().medicationHistoryDao() }
    single { SessionManager(androidContext()) }

    // Database Manager
    single { DatabaseManager(get()) }

    // Repositories
    single<MedicationRepository> { MedicationRepositoryImpl(get()) }
}