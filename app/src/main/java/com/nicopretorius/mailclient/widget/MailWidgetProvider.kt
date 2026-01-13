package com.nicopretorius.mailclient.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.nicopretorius.mailclient.R
import com.nicopretorius.mailclient.core.ServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MailWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        android.util.Log.d("MailWidget", "onUpdate ids=${appWidgetIds.joinToString()}")
        for (widgetId in appWidgetIds) {
            updateOne(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("MailWidget", "onReceive action=${intent.action}")
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_ONE) {
            val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                updateOne(context, AppWidgetManager.getInstance(context), widgetId)
            }
        }
    }

    private fun updateOne(context: Context, manager: AppWidgetManager, widgetId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = ServiceLocator.db(context)
            val binding = db.widgetBindingDao().get(widgetId)

            val views = RemoteViews(context.packageName, R.layout.widget_mail)

            if (binding == null) {
                views.setTextViewText(R.id.tvAccount, "Not configured")
                views.setTextViewText(R.id.tvUnread, "Unread: —")
                views.setTextViewText(R.id.tvS1, "")
                views.setTextViewText(R.id.tvS2, "")
                views.setTextViewText(R.id.tvS3, "")
                manager.updateAppWidget(widgetId, views)
                return@launch
            }

            val account = db.accountDao().getAll().firstOrNull { it.id == binding.accountId }
            val unread = db.messageDao().unreadCount(binding.accountId)
            val subjects = db.messageDao().latestSubjects(binding.accountId, 3)

            views.setTextViewText(R.id.tvAccount, account?.emailAddress ?: "Account")
            views.setTextViewText(R.id.tvUnread, "Unread: $unread")
            views.setTextViewText(R.id.tvS1, subjects.getOrNull(0) ?: "")
            views.setTextViewText(R.id.tvS2, subjects.getOrNull(1) ?: "")
            views.setTextViewText(R.id.tvS3, subjects.getOrNull(2) ?: "")
            manager.updateAppWidget(widgetId, views)
        }
    }

    companion object {

        private const val ACTION_REFRESH_ONE = "com.nicopretorius.mailclient.widget.REFRESH_ONE"

        fun requestWidgetRefreshForAccount(context: Context, accountId: Long) {
            CoroutineScope(Dispatchers.IO).launch {
                val db = ServiceLocator.db(context)
                val widgetIds = db.widgetBindingDao().widgetIdsForAccount(accountId)
                val manager = AppWidgetManager.getInstance(context)

                widgetIds.forEach { widgetId ->
                    val intent = Intent(context, MailWidgetProvider::class.java).apply {
                        action = ACTION_REFRESH_ONE
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    }
                    context.sendBroadcast(intent)
                }

                val all = manager.getAppWidgetIds(
                    ComponentName(
                        context,
                        MailWidgetProvider::class.java
                    )
                )

                if (all.isNotEmpty()) {
                    manager.notifyAppWidgetViewDataChanged(all, R.id.tvS1)
                }
            }
        }
    }
}