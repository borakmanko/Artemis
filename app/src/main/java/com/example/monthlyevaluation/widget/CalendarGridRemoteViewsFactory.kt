package com.example.monthlyevaluation.widget

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.monthlyevaluation.R
import java.time.LocalDate
import java.time.YearMonth

class CalendarGridRemoteViewsFactory(
    private val context: Context,
    intent: Intent
) : RemoteViewsService.RemoteViewsFactory {

    private val year = intent.getIntExtra(EXTRA_YEAR, LocalDate.now().year)
    private val monthValue = intent.getIntExtra(EXTRA_MONTH, LocalDate.now().monthValue)
    private val periodDays = parseCsv(intent.getStringExtra(EXTRA_PERIOD_DAYS))
    private val fertileDays = parseCsv(intent.getStringExtra(EXTRA_FERTILE_DAYS))
    private val ovulationDays = parseCsv(intent.getStringExtra(EXTRA_OVULATION_DAYS))

    private val month: YearMonth = YearMonth.of(year, monthValue)
    private val startOffset = month.atDay(1).dayOfWeek.value % 7
    private val daysInMonth = month.lengthOfMonth()

    override fun onCreate() = Unit
    override fun onDataSetChanged() = Unit
    override fun onDestroy() = Unit
    override fun getCount(): Int = 42
    override fun hasStableIds(): Boolean = true
    override fun getItemId(position: Int): Long = position.toLong()
    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1

    override fun getViewAt(position: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_calendar_cell)
        val dayNum = position - startOffset + 1

        if (dayNum < 1 || dayNum > daysInMonth) {
            views.setTextViewText(R.id.widget_cell_text, "")
            views.setInt(R.id.widget_cell_text, "setBackgroundResource", R.drawable.widget_cell_bg_default)
            return views
        }

        views.setTextViewText(R.id.widget_cell_text, dayNum.toString())
        val bgRes = when {
            ovulationDays.contains(dayNum) -> R.drawable.widget_cell_bg_ovulation
            periodDays.contains(dayNum) -> R.drawable.widget_cell_bg_period
            fertileDays.contains(dayNum) -> R.drawable.widget_cell_bg_fertile
            else -> R.drawable.widget_cell_bg_default
        }
        views.setInt(R.id.widget_cell_text, "setBackgroundResource", bgRes)
        val textColor = if (bgRes == R.drawable.widget_cell_bg_default) Color.parseColor("#4A2A38") else Color.WHITE
        views.setTextColor(R.id.widget_cell_text, textColor)
        return views
    }

    private fun parseCsv(value: String?): Set<Int> {
        if (value.isNullOrBlank()) return emptySet()
        return value.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    companion object {
        const val EXTRA_YEAR = "extra_year"
        const val EXTRA_MONTH = "extra_month"
        const val EXTRA_PERIOD_DAYS = "extra_period_days"
        const val EXTRA_FERTILE_DAYS = "extra_fertile_days"
        const val EXTRA_OVULATION_DAYS = "extra_ovulation_days"
    }
}
