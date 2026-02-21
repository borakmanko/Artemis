package com.example.monthlyevaluation.widget

import android.content.Intent
import android.widget.RemoteViewsService

class CalendarGridRemoteViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return CalendarGridRemoteViewsFactory(applicationContext, intent)
    }
}
