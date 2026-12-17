package com.windroid.feature.messaging

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class SmsConversation(
    val address: String,
    val lastBody: String,
    val timestamp: Long,
    val unreadCount: Int,
)

data class SmsMessageItem(
    val id: Long,
    val address: String,
    val body: String,
    val timestamp: Long,
    val isOutgoing: Boolean,
)

@Singleton
class MessagingRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    @SuppressLint("Range")
    suspend fun getMessages(limit: Int = 200): Result<List<SmsMessageItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val list = mutableListOf<SmsMessageItem>()
            val cursor = context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms._ID, Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE, Telephony.Sms.TYPE),
                null,
                null,
                "${Telephony.Sms.DATE} DESC",
            )
            cursor?.use {
                var count = 0
                while (it.moveToNext() && count < limit) {
                    val type = it.getInt(4)
                    list.add(
                        SmsMessageItem(
                            id = it.getLong(0),
                            address = it.getString(1).orEmpty(),
                            body = it.getString(2).orEmpty(),
                            timestamp = it.getLong(3),
                            isOutgoing = type == Telephony.Sms.MESSAGE_TYPE_SENT,
                        )
                    )
                    count++
                }
            }
            list
        }
    }

    fun groupConversations(messages: List<SmsMessageItem>): List<SmsConversation> {
        return messages
            .groupBy { it.address }
            .map { (addr, msgs) ->
                val latest = msgs.maxByOrNull { it.timestamp }!!
                SmsConversation(
                    address = addr,
                    lastBody = latest.body,
                    timestamp = latest.timestamp,
                    unreadCount = 0,
                )
            }
            .sortedByDescending { it.timestamp }
    }

    fun sendSms(address: String, body: String): Result<Unit> = runCatching {
        val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
        smsManager.sendTextMessage(address, null, body, null, null)
    }
}
