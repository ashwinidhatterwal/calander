package `in`.hinducalendar.hindu_calendar

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.*
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import es.antonborri.home_widget.HomeWidgetProvider
import java.text.SimpleDateFormat
import java.util.*

internal data class Tithi(val end: Long, val raw: Int, val name: String, val paksha: String)

internal fun SharedPreferences.text(key: String, fallback: String = "") =
    getString(key, fallback) ?: fallback

internal fun isoToday(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

internal fun currentTithi(data: SharedPreferences, now: Long = System.currentTimeMillis()): Tithi? =
    data.text("tithi_timeline").lineSequence().mapNotNull {
        val p = it.split('|')
        val end = p.getOrNull(0)?.toLongOrNull()
        val raw = p.getOrNull(1)?.toIntOrNull()
        if (p.size == 4 && end != null && raw != null) Tithi(end, raw, p[2], p[3]) else null
    }.firstOrNull { it.end > now }

/** Moon for tithi 1..30: waxing is lit on the right, waning on the left. */
internal fun moonBitmap(raw: Int, size: Int = 192): Bitmap {
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.scale(size / 100f, size / 100f)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    var c = Math.cos(Math.toRadians(raw * 12.0)).toFloat()
    val lit = (1 - c) / 2
    if (raw != 30 && lit < .05f) c = .9f
    paint.color = Color.argb((255 * (.05f + .18f * lit)).toInt(), 246, 227, 174)
    canvas.drawCircle(50f, 50f, 49.5f, paint)
    paint.color = Color.rgb(43, 47, 92)
    canvas.drawCircle(50f, 50f, 46f, paint)
    if (raw != 30) {
        val disc = RectF(4f, 4f, 96f, 96f)
        val shape = Path()
        if (raw == 15) {
            shape.addCircle(50f, 50f, 46f, Path.Direction.CW)
        } else {
            val rx = 46f * Math.abs(c)
            shape.arcTo(disc, -90f, 180f, true)
            shape.arcTo(RectF(50 - rx, 4f, 50 + rx, 96f), 90f, if (c > 0) -180f else 180f)
            shape.close()
        }
        canvas.save()
        if (raw > 15) canvas.scale(-1f, 1f, 50f, 50f)
        canvas.clipPath(shape)
        if (raw > 15) canvas.scale(-1f, 1f, 50f, 50f)
        paint.color = Color.WHITE
        paint.shader = RadialGradient(43f, 39f, 68f,
            intArrayOf(Color.rgb(255, 253, 242), Color.rgb(246, 227, 174), Color.rgb(217, 182, 111)),
            floatArrayOf(0f, .7f, 1f), Shader.TileMode.CLAMP)
        canvas.drawCircle(50f, 50f, 46f, paint)
        paint.shader = null
        paint.color = Color.argb(70, 154, 123, 85)
        for (s in listOf(floatArrayOf(38f, 32f, 15f, 12f), floatArrayOf(60f, 41f, 11f, 13f),
            floatArrayOf(33f, 54f, 9f, 15f), floatArrayOf(55f, 66f, 12f, 8f), floatArrayOf(70f, 28f, 5f, 5f))) {
            canvas.drawOval(s[0] - s[2], s[1] - s[3], s[0] + s[2], s[1] + s[3], paint)
        }
        canvas.restore()
    } else {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.argb(140, 201, 205, 245)
        canvas.drawCircle(50f, 50f, 46f, paint)
    }
    return bitmap
}

/** Redraws at the next tithi change or midnight, whichever comes first. */
internal fun scheduleRefresh(context: Context, provider: Class<*>, ids: IntArray, data: SharedPreferences) {
    val midnight = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 5)
    }.timeInMillis
    val at = minOf(currentTithi(data)?.end?.plus(1000) ?: midnight, midnight)
    val intent = Intent(context, provider)
        .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
    val pending = PendingIntent.getBroadcast(context, 200, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) {
        alarms.setExactAndAllowWhileIdle(AlarmManager.RTC, at, pending)
    } else {
        alarms.setAndAllowWhileIdle(AlarmManager.RTC, at, pending)
    }
}

abstract class CalendarWidgetProvider : HomeWidgetProvider() {
    internal abstract fun render(context: Context, data: SharedPreferences, expanded: Boolean): RemoteViews

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        onReceive(context, Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(id)))
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray, widgetData: SharedPreferences) {
        val launch = PendingIntent.getActivity(context, 101, CalendarAlerts.launchIntent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, CalendarWidgetSize.views(appWidgetManager.getAppWidgetOptions(id)) {
                render(context, widgetData, it).apply { setOnClickPendingIntent(R.id.widget_root, launch) }
            })
        }
        scheduleRefresh(context, javaClass, appWidgetIds, widgetData)
    }
}
