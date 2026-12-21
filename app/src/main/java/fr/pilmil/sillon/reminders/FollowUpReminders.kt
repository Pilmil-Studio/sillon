package fr.pilmil.sillon.reminders

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.WorkManager
import fr.pilmil.sillon.MainActivity
import fr.pilmil.sillon.R
import fr.pilmil.sillon.data.DiseaseCatalog
import fr.pilmil.sillon.data.GardenFile
import fr.pilmil.sillon.data.GardenRepository
import fr.pilmil.sillon.engine.DiagnosticJournal
import fr.pilmil.sillon.engine.DiagnosticJournalLocation
import fr.pilmil.sillon.engine.FollowUpSchedule
import fr.pilmil.sillon.model.DiagnosticJournalEntry
import fr.pilmil.sillon.model.Garden
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/** Une seule alarme pour toutes les entrées à revérifier le même jour. */
object FollowUpReminders {

    private const val CHANNEL_ID = "suivi"
    private const val TAG = "suivi-diagnostic"
    private const val PREFS = "follow_up_alarms"
    private const val KEY_DAY = "scheduled_day"
    private const val KEY_DELIVERED_DAY = "delivered_day"
    private const val ACTION_OPEN = "fr.pilmil.sillon.action.OPEN_FOLLOW_UP"
    internal const val ACTION_FIRE = "fr.pilmil.sillon.action.FOLLOW_UP_ALARM"
    private var legacyCancelled = false

    fun canScheduleExact(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true

    fun entryToOpen(intent: Intent?): String? =
        intent?.takeIf { it.action == ACTION_OPEN }?.data?.lastPathSegment

    @Synchronized
    fun sync(context: Context, firedDay: String? = null) {
        if (!legacyCancelled) {
            WorkManager.getInstance(context).cancelAllWorkByTag(TAG)
            legacyCancelled = true
        }
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val scheduledDay = prefs.getString(KEY_DAY, null)?.let { LocalDate.parse(it) }
        val deliveredDay = prefs.getString(KEY_DELIVERED_DAY, null)?.let { LocalDate.parse(it) }
        if (firedDay != null && firedDay != scheduledDay?.toString()) return

        val zone = TimeZone.currentSystemDefault()
        val now = Clock.System.now()
        val localNow = now.toLocalDateTime(zone)
        val garden = (GardenRepository(context).readGarden() as? GardenFile.Found)?.garden
        val entries = garden?.let(DiagnosticJournal::reminderEntries).orEmpty()
        // Au retour dans l’appli, rattrape aussi une alarme que le système aurait supprimée.
        val dueEntries = if (scheduledDay == localNow.date && scheduledDay != deliveredDay &&
            localNow.time >= FollowUpSchedule.time && SowingReminders.canNotify(context)
        ) {
            entries.filter { it.followUpOn == scheduledDay }
        } else {
            emptyList()
        }
        val lastDelivered = if (dueEntries.isEmpty()) deliveredDay else localNow.date

        val next = entries.mapNotNull { entry ->
            val day = entry.followUpOn ?: return@mapNotNull null
            if (day == lastDelivered) null else FollowUpSchedule.triggerAt(day, localNow)
        }.minOrNull()

        val intent = Intent(context, FollowUpAlarmReceiver::class.java)
            .setAction(ACTION_FIRE)
            .putExtra(KEY_DAY, next?.date?.toString())
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val exact = PendingIntent.getBroadcast(context, 0, intent, flags)
        val fallback = PendingIntent.getBroadcast(context, 1, intent, flags)
        val changes = prefs.edit().putString(KEY_DELIVERED_DAY, lastDelivered?.toString())
        if (next == null) {
            alarms.cancel(exact)
            alarms.cancel(fallback)
            changes.remove(KEY_DAY).apply()
        } else {
            changes.putString(KEY_DAY, next.date.toString()).apply()
            arm(context, alarms, next.toInstant(zone).toEpochMilliseconds(), exact, fallback)
        }
        dueEntries.forEach { notify(context, garden, it) }
    }

    @SuppressLint("ScheduleExactAlarm", "MissingPermission")
    private fun arm(context: Context, alarms: AlarmManager, at: Long, exact: PendingIntent, fallback: PendingIntent) {
        // Le retrait de l’accès exact supprime l’alarme exacte sans prévenir l’appli.
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, fallback)
        if (canScheduleExact(context)) {
            try {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, exact)
            } catch (_: SecurityException) {
                // L’accès a pu être retiré depuis la vérification.
            }
        }
    }

    @SuppressLint("MissingPermission") // Vérifiée par SowingReminders.canNotify.
    private fun notify(context: Context, garden: Garden?, entry: DiagnosticJournalEntry) {
        if (!SowingReminders.canNotify(context)) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.followup_channel_name), NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = context.getString(R.string.followup_channel_desc)
        manager.createNotificationChannel(channel)

        val intent = Intent(context, MainActivity::class.java)
            .setAction(ACTION_OPEN)
            .setData(Uri.Builder().scheme("sillon").authority("followup").appendPath(entry.id).build())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val slotLabel = context.getString(R.string.followup_slot_label, entry.row + 1, entry.col + 1)
        val subject = DiagnosticJournalLocation.formatFollowUpSubject(
            plantName = DiagnosticJournal.vegetableName(entry),
            diseaseName = entry.diseaseId?.let(DiseaseCatalog::getById)?.name,
            parcelName = DiagnosticJournalLocation.parcelNameFor(garden, entry.parcelId),
            slotLabel = slotLabel,
        )
        val body = context.getString(R.string.followup_text, subject)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.followup_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify("$TAG:${entry.id}", 0, notification)
    }

    internal fun firedDay(intent: Intent): String? = intent.getStringExtra(KEY_DAY)
}

class FollowUpAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val firedDay = if (intent.action == FollowUpReminders.ACTION_FIRE) {
            FollowUpReminders.firedDay(intent) ?: return
        } else {
            null
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                FollowUpReminders.sync(context.applicationContext, firedDay)
            } finally {
                pending.finish()
            }
        }
    }
}
