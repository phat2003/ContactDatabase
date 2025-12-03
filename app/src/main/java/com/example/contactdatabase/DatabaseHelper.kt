package com.example.contactdatabase

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    // Tên và phiên bản của cơ sở dữ liệu
    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "ContactDatabase.db"

        // Tên bảng và các cột
        private const val TABLE_CONTACTS = "contacts"
        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_DOB = "dob"
        private const val KEY_EMAIL = "email"
        private const val KEY_AVATAR_URI = "avatar_uri"
    }

    // Phương thức này được gọi khi cơ sở dữ liệu được tạo lần đầu tiên.
    override fun onCreate(db: SQLiteDatabase?) {
        // Câu lệnh SQL để tạo bảng contacts
        val createTableQuery = ("CREATE TABLE " + TABLE_CONTACTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAME + " TEXT,"
                + KEY_DOB + " TEXT,"
                + KEY_EMAIL + " TEXT,"
                + KEY_AVATAR_URI + " TEXT" + ")")
        db?.execSQL(createTableQuery)
    }

    // Phương thức này được gọi khi bạn nâng cấp phiên bản DATABASE_VERSION.
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Xóa bảng cũ nếu nó tồn tại
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTS")
        // Tạo lại bảng
        onCreate(db)
    }

    // --- Các hàm CRUD (Create, Read, Update, Delete) ---

    // Thêm một liên hệ mới
    fun addContact(name: String, dob: String, email: String, avatarUri: Uri) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NAME, name)
            put(KEY_DOB, dob)
            put(KEY_EMAIL, email)
            put(KEY_AVATAR_URI, avatarUri.toString()) // Chuyển Uri thành String để lưu
        }

        // Chèn một hàng mới vào bảng
        db.insert(TABLE_CONTACTS, null, values)
        db.close() // Đóng kết nối database
    }

    // (Chúng ta sẽ hoàn thiện hàm đọc dữ liệu ở bước 6)
    fun getAllContacts(): List<Contact> {
        val contactList = ArrayList<Contact>()
        val selectQuery = "SELECT * FROM $TABLE_CONTACTS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        // Lặp qua tất cả các hàng và thêm vào danh sách
        if (cursor.moveToFirst()) {
            do {
                val contact = Contact(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                    dob = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DOB)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                    avatarUri = cursor.getString(cursor.getColumnIndexOrThrow(KEY_AVATAR_URI))
                )
                contactList.add(contact)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return contactList
    }
}
