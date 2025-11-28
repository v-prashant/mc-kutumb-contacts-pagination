package com.example.demo.data

import android.content.Context
import android.provider.ContactsContract
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ContactRepo @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun getContacts(pageNo: Int): List<ContactItem> {
        val contactList = ArrayList<ContactItem>()
        val start = (pageNo-1)*20

        val resolver = context.contentResolver
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
        )

        val sortOrder = "${ContactsContract.Contacts.DISPLAY_NAME} ASC LIMIT 20 OFFSET $start"

        val cursor = resolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            sortOrder,
            null
        )

        if(cursor != null && cursor.count >= 0){
            val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            while(cursor.moveToNext()) {
                val name = cursor.getString(nameIndex)
                val phone = cursor.getString(phoneIndex)
                contactList.add(ContactItem(
                    name = name ?: "",
                    number = phone ?: ""
                ))
            }
        }

        return contactList
    }

}