package com.example.vital

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

data class VitalReminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val triggerAtMillis: Long,
    val repeatDaily: Boolean = false
)

object ReminderStore {
    private const val PREFS = "vital_reminders"
    private const val KEY = "reminders_v1"

    fun loadResult(context: Context): Result<List<VitalReminder>> = runCatching {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY)) return@runCatching emptyList()
        val encrypted = prefs.getString(KEY, null)
            ?: throw IllegalStateException("Хранилище напоминаний повреждено.")
        val raw = AiProvider.decryptLocalResult(encrypted).getOrElse {
            throw IllegalStateException("Не удалось расшифровать напоминания. Данные не изменены.", it)
        }
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.optJSONObject(index)
                ?: throw IllegalStateException("Напоминание №${index + 1} имеет неверный формат.")
            val title = item.optString("title").trim()
            val trigger = item.optLong("triggerAtMillis", 0L)
            require(title.isNotBlank() && trigger > 0L) { "В напоминании №${index + 1} отсутствуют обязательные данные." }
            VitalReminder(
                id = item.optString("id").ifBlank { UUID.randomUUID().toString() },
                title = title,
                triggerAtMillis = trigger,
                repeatDaily = item.optBoolean("repeatDaily", false)
            )
        }.sortedBy { it.triggerAtMillis }
    }

    fun save(context: Context, reminder: VitalReminder): Result<Unit> = runCatching {
        require(reminder.title.isNotBlank()) { "Добавь название напоминания." }
        require(reminder.triggerAtMillis > System.currentTimeMillis()) { "Выбери время в будущем." }
        val existing = loadResult(context).getOrElse {
            throw IllegalStateException("Не удалось безопасно прочитать напоминания. Сохранение отменено.", it)
        }
        persist(context, existing.filterNot { it.id == reminder.id } + reminder).getOrThrow()
    }

    fun delete(context: Context, id: String): Result<Unit> = runCatching {
        val existing = loadResult(context).getOrElse {
            throw IllegalStateException("Не удалось безопасно прочитать напоминания. Удаление отменено.", it)
        }
        persist(context, existing.filterNot { it.id == id }).getOrThrow()
    }

    private fun persist(context: Context, reminders: List<VitalReminder>): Result<Unit> = runCatching {
        val array = JSONArray()
        reminders.sortedBy { it.triggerAtMillis }.forEach { reminder ->
            array.put(JSONObject()
                .put("id", reminder.id)
                .put("title", reminder.title)
                .put("triggerAtMillis", reminder.triggerAtMillis)
                .put("repeatDaily", reminder.repeatDaily))
        }
        val encrypted = AiProvider.encryptLocalResult(array.toString()).getOrElse {
            throw IllegalStateException("Не удалось зашифровать напоминания. Старые данные не изменены.", it)
        }
        val ok = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, encrypted).commit()
        check(ok) { "Android не подтвердил сохранение напоминаний." }
    }
}

object ReminderScheduler {
    private const val CHANNEL_ID = "vital_reminders"

    fun schedule(context: Context, reminder: VitalReminder) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = pendingIntent(context, reminder.id)
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.triggerAtMillis, pending)
    }

    fun cancel(context: Context, id: String) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        manager.cancel(pendingIntent(context, id))
    }

    fun scheduleAll(context: Context) {
        val now = System.currentTimeMillis()
        ReminderStore.loadResult(context).getOrNull()?.forEach { reminder ->
            when {
                reminder.triggerAtMillis > now -> schedule(context, reminder)
                reminder.repeatDaily -> {
                    val calendar = Calendar.getInstance().apply {
                        timeInMillis = reminder.triggerAtMillis
                        add(Calendar.DAY_OF_YEAR, 1)
                    }
                    while (calendar.timeInMillis <= now) calendar.add(Calendar.DAY_OF_YEAR, 1)
                    val next = reminder.copy(triggerAtMillis = calendar.timeInMillis)
                    ReminderStore.save(context, next).onSuccess { schedule(context, next) }
                }
                else -> ReminderStore.delete(context, reminder.id)
            }
        }
    }

    private fun pendingIntent(context: Context, id: String): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).putExtra("reminder_id", id)
        return PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun showNotification(context: Context, reminder: VitalReminder) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Напоминания VITAL", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = launchIntent?.let {
            PendingIntent.getActivity(
                context,
                reminder.id.hashCode(),
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Напоминание VITAL")
            .setContentText("Открой VITAL, чтобы посмотреть детали.")
            .setAutoCancel(true)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            builder.setPriority(Notification.PRIORITY_DEFAULT)
        }
        if (contentIntent != null) builder.setContentIntent(contentIntent)
        if (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            manager.notify(reminder.id.hashCode(), builder.build())
        }
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val id = intent?.getStringExtra("reminder_id") ?: return
        val reminder = ReminderStore.loadResult(context).getOrNull()?.firstOrNull { it.id == id } ?: return
        ReminderScheduler.showNotification(context, reminder)
        if (reminder.repeatDaily) {
            val calendar = Calendar.getInstance().apply {
                timeInMillis = reminder.triggerAtMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            while (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            val next = reminder.copy(triggerAtMillis = calendar.timeInMillis)
            ReminderStore.save(context, next).onSuccess { ReminderScheduler.schedule(context, next) }
        } else {
            ReminderStore.delete(context, reminder.id)
        }
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) ReminderScheduler.scheduleAll(context)
    }
}
