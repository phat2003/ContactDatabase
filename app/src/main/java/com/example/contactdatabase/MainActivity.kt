package com.example.contactdatabase

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var contactAdapter: ContactAdapter
    private var contactList: List<Contact> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Thiết lập Toolbar
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Khởi tạo DatabaseHelper
        dbHelper = DatabaseHelper(this)

        // Ánh xạ RecyclerView
        recyclerView = findViewById(R.id.recyclerViewContacts)
        // Thiết lập LayoutManager để RecyclerView biết cách sắp xếp các mục (dọc)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Xử lý sự kiện click cho FAB để mở AddContactActivity
        val fab: FloatingActionButton = findViewById(R.id.fabAddContact)
        fab.setOnClickListener {
            val intent = Intent(this, AddContactActivity::class.java)
            startActivity(intent)
        }

        // Tải và hiển thị danh sách liên hệ (sẽ được gọi trong onResume)
        // loadContacts()
    }

    override fun onResume() {
        super.onResume()
        // Tải lại danh sách mỗi khi quay lại màn hình này
        loadContacts()
    }

    private fun loadContacts() {
        // Lấy tất cả liên hệ từ cơ sở dữ liệu
        contactList = dbHelper.getAllContacts()

        // Khởi tạo Adapter với danh sách liên hệ mới nhất
        contactAdapter = ContactAdapter(this, contactList)

        // Gán Adapter cho RecyclerView
        recyclerView.adapter = contactAdapter
    }
}
