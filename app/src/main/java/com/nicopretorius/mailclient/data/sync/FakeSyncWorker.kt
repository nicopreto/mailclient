package com.nicopretorius.mailclient.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nicopretorius.mailclient.core.ServiceLocator
import com.nicopretorius.mailclient.data.db.MessageEntity
import com.nicopretorius.mailclient.widget.MailWidgetProvider
import kotlin.random.Random

class FakeSyncWorker(
    appContext: Context,
    params: WorkerParameters
): CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = ServiceLocator.db(applicationContext)
        val accounts = db.accountDao().getAll()

        val now = System.currentTimeMillis()

        for (account in accounts) {
            db.messageDao().deleteByAccountId(account.id)

            val items = (1..15).map { i ->
                MessageEntity(
                    accountId = account.id,
                    subject = "Test message #$i (${account.emailAddress})",
                    fromName = listOf("Alice", "Bob", "Carol", "Dave").random(),
                    fromEmail = "sender$i@example.com",
                    snippet = "This is a fake snippet for message #$i.",
                    dateReceived = now - i * 60_000L,
                    unread = Random.nextBoolean()
                )
            }

            db.messageDao().insertAll(items)

            MailWidgetProvider.requestWidgetRefreshForAccount(applicationContext, account.id)
        }

        return Result.success()
    }
}