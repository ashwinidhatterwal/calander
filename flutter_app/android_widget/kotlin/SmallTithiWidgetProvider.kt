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

class SmallTithiWidgetProvider : CalendarWidgetProvider() {
    override fun render(context: Context, data: SharedPreferences, expanded: Boolean): RemoteViews {
        val slot = (0..13).firstOrNull { data.text("day_${it}_iso") == isoToday() }
        fun day(f: String) = slot?.let { data.text("day_${it}_$f") }.orEmpty()
        val tithi = currentTithi(data)
        return RemoteViews(context.packageName, R.layout.widget_small).apply {
            setTextViewText(R.id.widget_small_tithi, tithi?.name ?: data.text("widget_open_app", "कैलेंडर खोलें"))
            setTextViewText(R.id.widget_small_paksha, tithi?.paksha.orEmpty())
            setTextViewText(R.id.widget_small_date, day("date"))
            setViewVisibility(R.id.widget_small_moon, if (tithi != null) View.VISIBLE else View.GONE)
            tithi?.let { setImageViewBitmap(R.id.widget_small_moon, moonBitmap(it.raw)) }
        }
    }
}
