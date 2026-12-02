package com.example.clear.data

import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.work.WorkManager
import com.example.clear.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Loescht ALLE gespeicherten Daten wirklich: Datenbank (alle Tabellen, auch Frageboegen und
 * Warnzeichen), kopierte Bilder und Musik, geplante Erinnerungen, Benachrichtigungen, Zwischenspeicher und Einstellungen.
 */
object DataWiper {
    suspend fun deleteEverything(context: Context) = withContext(Dispatchers.IO) {
        val app = context.applicationContext

        // 1. Erinnerungen und Benachrichtigungen stoppen
        WorkManager.getInstance(app).cancelAllWork()
        NotificationManagerCompat.from(app).cancelAll()

        // 2. Alle Tabellen leeren (Room raeumt die Datenbankdatei danach auf)
        ClearDatabase.getInstance(app).clearAllTables()

        // 3. Kopierte Dateien entfernen
        listOf(FileStore.IMAGES, FileStore.MUSIC).forEach { folder ->
            File(app.filesDir, folder).deleteRecursively()
        }
        app.cacheDir.listFiles()?.forEach { it.deleteRecursively() }

        // 4. Kleine Einstellungen zuruecksetzen
        ThemePreferences.reset()
        AnkerPreferences.reset()
        EarlyWarningStore.reset(app)
        AppLanguage.reset(app)
        // "clear_active_ideas", "clear_active_exercise" und "clear_defaults" gibt es nur noch bei Installationen aelterer Versionen
        listOf("clear_active_ideas", "clear_active_exercise", "clear_defaults", "clear_player").forEach { name ->
            app.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().apply()
        }
    }
}
