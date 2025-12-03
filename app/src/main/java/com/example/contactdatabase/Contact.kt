package com.example.contactdatabase

data class Contact(
    val id: Int,
    val name: String,
    val dob: String, // Date of Birth - Ngày sinh
    val email: String,
    val avatarUri: String // Lưu đường dẫn (URI) của ảnh dưới dạng chuỗi
)
