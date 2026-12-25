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

class UpcomingWidgetProvider : CalendarWidgetProvider() {
    override fun render(context: Context, data: SharedPreferences, expanded: Boolean): RemoteViews {
        val today = isoToday()
        val slots = (0..11).filter { data.text("event_${it}_iso") >= today && data.text("event_${it}_title").isNotBlank() }
        fun event(n: Int, f: String) = slots.getOrNull(n)?.let { data.text("event_${it}_$f") }.orEmpty()
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val days = if (slots.isEmpty()) null else
            (parser.parse(event(0, "iso"))!!.time - parser.parse(today)!!.time) / 86_400_000L
        fun row(n: Int) = if (slots.size > n) "${event(n, "title")} • ${event(n, "date")}" else ""
        return RemoteViews(context.packageName, R.layout.widget_upcoming).apply {
            setTextViewText(R.id.widget_upcoming_count, when (days) { null -> "–"; 0L -> data.text("widget_today", "आज"); else -> days.toString() })
            setTextViewText(R.id.widget_upcoming_count_label, data.text("widget_days_left", "दिन बाकी"))
            setViewVisibility(R.id.widget_upcoming_count_label, if (days != null && days > 0) View.VISIBLE else View.GONE)
            setTextViewText(R.id.widget_upcoming_title, event(0, "title").ifBlank { data.text("widget_empty_upcoming", "कोई आगामी कार्यक्रम नहीं") })
            setTextViewText(R.id.widget_upcoming_date, event(0, "date"))
            setTextViewText(R.id.widget_upcoming_next, row(1))
            setTextViewText(R.id.widget_upcoming_later, row(2))
            setViewVisibility(R.id.widget_upcoming_next, if (expanded && slots.size > 1) View.VISIBLE else View.GONE)
            setViewVisibility(R.id.widget_upcoming_later, if (expanded && slots.size > 2) View.VISIBLE else View.GONE)
        }
    }
}
