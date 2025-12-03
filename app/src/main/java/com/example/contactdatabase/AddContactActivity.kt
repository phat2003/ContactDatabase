package com.example.contactdatabase

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import java.util.Calendar

class AddContactActivity : AppCompatActivity() {

    private lateinit var imageViewAvatar: ImageView
    private lateinit var editTextName: TextInputEditText
    private lateinit var editTextDob: TextInputEditText
    private lateinit var editTextEmail: TextInputEditText
    private lateinit var buttonSave: Button
    private lateinit var dbHelper: DatabaseHelper

    // URI của ảnh đại diện đã chọn, ban đầu là null
    private var avatarUri: Uri? = null

    // 1. Trình xử lý kết quả cho việc yêu cầu quyền
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Quyền đã được cấp, gọi trình chọn ảnh
                pickImageFromGallery()
            } else {
                // Quyền bị từ chối, thông báo cho người dùng
                Toast.makeText(this, "Storage permission is needed to select an image", Toast.LENGTH_SHORT).show()
            }
        }

    // 2. Trình xử lý kết quả cho việc chọn ảnh từ thư viện
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                // Lấy Uri của ảnh đã chọn
                val selectedImageUri = result.data?.data
                if (selectedImageUri != null) {
                    // Lưu Uri và hiển thị ảnh lên ImageView
                    avatarUri = selectedImageUri
                    imageViewAvatar.setImageURI(selectedImageUri)
                }
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_contact)

        dbHelper = DatabaseHelper(this)

        // Ánh xạ các thành phần giao diện
        imageViewAvatar = findViewById(R.id.imageViewAvatar)
        editTextName = findViewById(R.id.editTextName)
        editTextDob = findViewById(R.id.editTextDob)
        editTextEmail = findViewById(R.id.editTextEmail)
        buttonSave = findViewById(R.id.buttonSave)

        // Thiết lập Toolbar
        val toolbar: Toolbar = findViewById(R.id.toolbarAddContact)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Hiển thị nút quay lại
        supportActionBar?.setDisplayShowHomeEnabled(true)

        // 3. Xử lý sự kiện khi nhấn vào ảnh đại diện
        imageViewAvatar.setOnClickListener {
            checkPermissionAndPickImage()
        }

        // 4. Xử lý sự kiện khi nhấn vào ô ngày sinh
        editTextDob.setOnClickListener {
            showDatePickerDialog()
        }

        // 5. Xử lý sự kiện khi nhấn nút Lưu (sẽ lập trình ở bước sau)
        buttonSave.setOnClickListener {
            // Lấy thông tin từ các trường nhập liệu
            val name = editTextName.text.toString().trim()
            val dob = editTextDob.text.toString().trim()
            val email = editTextEmail.text.toString().trim()

            // Kiểm tra thông tin có bị bỏ trống không
            if (name.isBlank() || dob.isBlank() || email.isBlank()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // Dừng lại nếu có lỗi
            }

            // Kiểm tra xem người dùng đã chọn ảnh chưa
            if (avatarUri == null) {
                Toast.makeText(this, "Please select an avatar image", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // Dừng lại nếu có lỗi
            }

            // Nếu mọi thông tin đều hợp lệ, tiến hành lưu vào cơ sở dữ liệu
            try {
                avatarUri?.let { uri ->
                    dbHelper.addContact(name, dob, email, uri)
                    Toast.makeText(this, "Contact saved successfully!", Toast.LENGTH_SHORT).show()

                    // Sau khi lưu thành công, đóng màn hình này và quay lại màn hình chính
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error saving contact: ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace() // In lỗi ra Logcat để debug
            }
        }
    }

    // Hàm này sẽ được gọi khi người dùng nhấn nút quay lại trên Toolbar
    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    // Hàm kiểm tra quyền và mở thư viện ảnh
    private fun checkPermissionAndPickImage() {
        // Xác định quyền cần xin dựa trên phiên bản Android
        val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 (API 33) trở lên
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            // Android 12 (API 32) trở xuống
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        // Kiểm tra xem quyền đã được cấp chưa
        when {
            ContextCompat.checkSelfPermission(
                this,
                permissionToRequest
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Quyền đã được cấp, tiến hành chọn ảnh
                pickImageFromGallery()
            }
            shouldShowRequestPermissionRationale(permissionToRequest) -> {
                // (Tùy chọn) Hiển thị giải thích cho người dùng tại sao cần quyền này
                // Ở đây chúng ta sẽ trực tiếp xin quyền luôn
                requestPermissionLauncher.launch(permissionToRequest)
            }
            else -> {
                // Quyền chưa được cấp, tiến hành xin quyền
                requestPermissionLauncher.launch(permissionToRequest)
            }
        }
    }

    // Hàm mở thư viện ảnh
    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher.launch(intent)
    }

    // Hàm hiển thị hộp thoại chọn ngày
    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                // Định dạng ngày tháng năm thành chuỗi "dd/MM/yyyy"
                val selectedDate = String.format("%02d/%02d/%d", selectedDay, selectedMonth + 1, selectedYear)
                editTextDob.setText(selectedDate)
            },
            year,
            month,
            day
        )
        // (Tùy chọn) Giới hạn ngày tối đa là ngày hôm nay
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }
}
