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

class TodayPanchangWidgetProvider : CalendarWidgetProvider() {
    override fun render(context: Context, data: SharedPreferences, expanded: Boolean): RemoteViews {
        val slot = (0..13).firstOrNull { data.text("day_${it}_iso") == isoToday() }
        fun day(f: String) = slot?.let { data.text("day_${it}_$f") }.orEmpty()
        val tithi = currentTithi(data)
        return RemoteViews(context.packageName, R.layout.widget_today).apply {
            setTextViewText(R.id.widget_today_date, listOf(day("weekday"), day("date")).filter { it.isNotBlank() }
                .joinToString(", ").ifBlank { data.text("widget_app_name", "हिन्दू कैलेंडर") })
            setTextViewText(R.id.widget_today_samvat, day("samvat"))
            setTextViewText(R.id.widget_today_tithi, tithi?.name ?: data.text("widget_open_app", "कैलेंडर खोलें"))
            setTextViewText(R.id.widget_today_details, listOf(day("lunar"), tithi?.paksha.orEmpty())
                .filter { it.isNotBlank() }.joinToString(" "))
            setTextViewText(R.id.widget_today_festival, day("festival"))
            setTextViewText(R.id.widget_today_sunrise, "${data.text("widget_sunrise", "सूर्योदय")} ${day("sunrise")}")
            setTextViewText(R.id.widget_today_sunset, "${data.text("widget_sunset", "सूर्यास्त")} ${day("sunset")}")
            setViewVisibility(R.id.widget_today_festival, if (expanded && day("festival").isNotBlank()) View.VISIBLE else View.GONE)
            setViewVisibility(R.id.widget_today_sun, if (expanded && day("sunrise").isNotBlank()) View.VISIBLE else View.GONE)
            setViewVisibility(R.id.widget_today_moon, if (tithi != null) View.VISIBLE else View.GONE)
            tithi?.let { setImageViewBitmap(R.id.widget_today_moon, moonBitmap(it.raw)) }
        }
    }
}
