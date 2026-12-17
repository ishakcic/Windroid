package com.windroid.feature.dialer

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract
import com.windroid.core.data.db.FavoriteContactDao
import com.windroid.core.data.db.FavoriteContactEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class ContactEntry(
    val id: String,
    val name: String,
    val phone: String,
)

data class CallLogEntry(
    val number: String,
    val name: String?,
    val timestamp: Long,
    val type: Int,
)

@Singleton
class DialerRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val favoriteDao: FavoriteContactDao,
) {
    val favorites: Flow<List<FavoriteContactEntity>> = favoriteDao.observeAll()

    suspend fun toggleFavorite(contact: ContactEntry, isFav: Boolean) {
        if (isFav) favoriteDao.deleteById(contact.id)
        else favoriteDao.upsert(FavoriteContactEntity(contact.id, contact.name, contact.phone))
    }

    @SuppressLint("Range")
    suspend fun getContacts(): Result<List<ContactEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val result = mutableListOf<ContactEntry>()
            val cursor = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                ),
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC",
            )
            cursor?.use {
                while (it.moveToNext()) {
                    val id = it.getString(0) ?: continue
                    val name = it.getString(1) ?: ""
                    val phone = it.getString(2) ?: ""
                    result.add(ContactEntry(id, name, phone))
                }
            }
            result.distinctBy { it.phone }
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun getCallLogs(limit: Int = 50): Result<List<CallLogEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val list = mutableListOf<CallLogEntry>()
            val cursor = context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.CACHED_NAME, CallLog.Calls.DATE, CallLog.Calls.TYPE),
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )
            cursor?.use {
                var count = 0
                while (it.moveToNext() && count < limit) {
                    list.add(
                        CallLogEntry(
                            number = it.getString(0).orEmpty(),
                            name = it.getString(1),
                            timestamp = it.getLong(2),
                            type = it.getInt(3),
                        )
                    )
                    count++
                }
            }
            list
        }
    }

    fun placeCall(number: String): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /** T9 tus esleme ile isim/numara arama */
    fun matchesT9(contact: ContactEntry, digits: String): Boolean {
        if (digits.isBlank()) return true
        if (contact.phone.replace(" ", "").contains(digits)) return true
        val t9 = contact.name.lowercase().map { ch ->
            when (ch) {
                'a', 'b', 'c' -> '2'
                'd', 'e', 'f' -> '3'
                'g', 'h', 'i' -> '4'
                'j', 'k', 'l' -> '5'
                'm', 'n', 'o' -> '6'
                'p', 'q', 'r', 's' -> '7'
                't', 'u', 'v' -> '8'
                'w', 'x', 'y', 'z' -> '9'
                else -> ch
            }
        }.joinToString("")
        return t9.contains(digits)
    }
}
