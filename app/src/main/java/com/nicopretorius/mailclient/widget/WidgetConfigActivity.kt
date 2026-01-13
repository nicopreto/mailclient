package com.nicopretorius.mailclient.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nicopretorius.mailclient.core.ServiceLocator
import com.nicopretorius.mailclient.data.db.WidgetBindingEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WidgetConfigActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val widgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        setResult(Activity.RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))

        CoroutineScope(Dispatchers.IO).launch {
            val db = ServiceLocator.db(this@WidgetConfigActivity)
            val account = db.accountDao().getAll().firstOrNull()
            if (account == null) {
                finish()
                return@launch
            }

            db.widgetBindingDao().upsert(WidgetBindingEntity(widgetId, account.id))

            val manager = AppWidgetManager.getInstance(this@WidgetConfigActivity)
            MailWidgetProvider().onUpdate(this@WidgetConfigActivity, manager, intArrayOf(widgetId))

            val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }

}