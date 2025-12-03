package com.example.contactdatabase

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView

class ContactAdapter(private val context: Context, private val contactList: List<Contact>) :
    RecyclerView.Adapter<ContactAdapter.ContactViewHolder>() {

    // 1. Lớp ViewHolder: Giữ các tham chiếu đến các view trong item_contact.xml
    inner class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatar: ImageView = itemView.findViewById(R.id.imageViewAvatar)
        val name: TextView = itemView.findViewById(R.id.textViewName)
        val email: TextView = itemView.findViewById(R.id.textViewEmail)
        val dob: TextView = itemView.findViewById(R.id.textViewDob)
    }

    // 2. onCreateViewHolder: Được gọi khi RecyclerView cần một ViewHolder mới.
    // Nó "thổi phồng" (inflate) layout item_contact.xml để tạo ra view.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactViewHolder(itemView)
    }

    // 3. onBindViewHolder: Được gọi để điền dữ liệu vào một ViewHolder cụ thể.
    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val currentContact = contactList[position]

        // Gán dữ liệu từ đối tượng Contact vào các view
        holder.name.text = currentContact.name
        holder.email.text = currentContact.email
        holder.dob.text = currentContact.dob

        // Chuyển đổi String URI từ database thành đối tượng Uri và đặt ảnh
        if (currentContact.avatarUri.isNotBlank()) {
            val imageUri = Uri.parse(currentContact.avatarUri)
            holder.avatar.setImageURI(imageUri)
        } else {
            // Nếu không có URI, đặt ảnh mặc định
            holder.avatar.setImageResource(R.mipmap.ic_launcher_round)
        }
    }

    // 4. getItemCount: Trả về tổng số mục trong danh sách.
    override fun getItemCount(): Int {
        return contactList.size
    }
}
