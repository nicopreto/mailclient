package com.nicopretorius.mailclient.ui.inbox

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.nicopretorius.mailclient.core.ServiceLocator
import com.nicopretorius.mailclient.data.sync.FakeSyncWorker
import com.nicopretorius.mailclient.databinding.ActivityInboxBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class InboxActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInboxBinding
    private lateinit var adapter: MessageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInboxBinding.inflate(layoutInflater)
        adapter = MessageAdapter()
        setContentView(binding.root)

        binding.recycler.layoutManager = LinearLayoutManager(this)
        binding.recycler.adapter = adapter

        binding.btnSync.setOnClickListener {
            WorkManager.getInstance(this)
                .enqueue(OneTimeWorkRequestBuilder<FakeSyncWorker>().build())
        }

        lifecycleScope.launch {
            val db = ServiceLocator.db(this@InboxActivity)
            if (db.accountDao().getAll().isEmpty()) {
                db.accountDao().upsert(
                    com.nicopretorius.mailclient.data.db.AccountEntity(
                        emailAddress = "test@example.com",
                        displayName = "Test Account",
                        providerType = "IMAP"
                    )
                )
            }
        }

        lifecycleScope.launch {
            val db = ServiceLocator.db(this@InboxActivity)
            val accounts = db.accountDao().getAll()
            val accountId = accounts.firstOrNull()?.id ?: return@launch

            db.messageDao().observeLatest(accountId).collectLatest { list ->
                adapter.submit(list)
            }
        }
    }
}