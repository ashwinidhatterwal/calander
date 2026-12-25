package `in`.hinducalendar.hindu_calendar

import android.widget.FrameLayout
import android.widget.RemoteViews
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetLayoutTest {
    @Test fun layoutsInflate() {
        val context = RuntimeEnvironment.getApplication()
        for (layout in listOf(R.layout.widget_today, R.layout.widget_small, R.layout.widget_upcoming)) {
            assertNotNull(RemoteViews(context.packageName, layout).apply(context, FrameLayout(context)))
        }
    }

    @Test fun moonsDrawForAllTithis() {
        for (raw in 1..30) assertEquals(192, moonBitmap(raw).width)
    }
}
