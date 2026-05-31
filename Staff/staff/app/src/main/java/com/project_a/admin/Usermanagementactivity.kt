package com.project_a.admin

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Window
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R
import com.project_a.admin.adapter.UserAdapter
import com.project_a.models.User
import com.google.firebase.firestore.FirebaseFirestore

class UserManagementActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: UserAdapter
    private lateinit var etSearch: EditText
    private lateinit var btnAdd: ImageButton
    private lateinit var btnBack: ImageButton

    private val db = FirebaseFirestore.getInstance()
    private val userList     = mutableListOf<User>()
    private val filteredList = mutableListOf<User>()

    private val roles = listOf("customer", "staff", "chef", "admin")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        recyclerView = findViewById(R.id.recyclerUsers)
        etSearch     = findViewById(R.id.etSearch)
        btnAdd       = findViewById(R.id.btnAddUser)
        btnBack      = findViewById(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        adapter = UserAdapter(
            userList     = filteredList,
            onDeleteClick = { user -> confirmDelete(user) },
            onEditClick   = { user -> showEditUserDialog(user) }   // ✅
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnAdd.setOnClickListener { showAddUserDialog() }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterUsers(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadUsersFromFirestore()
    }

    // ─── LOAD realtime ────────────────────────────────────────────────
    private fun loadUsersFromFirestore() {
        db.collection("users")
            .addSnapshotListener { snapshots, e ->
                if (e != null || snapshots == null) return@addSnapshotListener
                userList.clear()
                for (doc in snapshots.documents) {
                    val user = doc.toObject(User::class.java)?.copy(uid = doc.id)
                    user?.let { userList.add(it) }
                }
                filterUsers(etSearch.text.toString())
            }
    }

    // ─── FILTER ───────────────────────────────────────────────────────
    private fun filterUsers(query: String) {
        filteredList.clear()
        val q = query.lowercase()
        userList.filterTo(filteredList) {
            q.isEmpty() ||
                    it.user_name.lowercase().contains(q) ||
                    it.user_email.lowercase().contains(q)
        }
        adapter.updateList(filteredList)
    }

    // ─── XÓA USER ─────────────────────────────────────────────────────
    private fun confirmDelete(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Xóa người dùng")
            .setMessage("Bạn có chắc muốn xóa \"${user.user_name}\" không?")
            .setPositiveButton("Xóa") { _, _ -> deleteUser(user) }
            .setNegativeButton("Huỷ", null)
            .show()
    }

    private fun deleteUser(user: User) {
        if (user.uid.isEmpty()) return
        db.collection("users").document(user.uid)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xóa ${user.user_name}", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // ─── DIALOG THÊM USER ─────────────────────────────────────────────
    private fun showAddUserDialog() {
        val dialog = buildUserDialog(title = "Thêm User mới")
        val etName  = dialog.findViewById<EditText>(R.id.etUserName)
        val etEmail = dialog.findViewById<EditText>(R.id.etUserEmail)
        val etPhone = dialog.findViewById<EditText>(R.id.etUserPhone)
        val etPass  = dialog.findViewById<EditText>(R.id.etUserPass)
        val spRole  = dialog.findViewById<Spinner>(R.id.spUserRole)

        etPass.isEnabled = true

        dialog.findViewById<Button>(R.id.btnSave).setOnClickListener { btnView ->
            val name  = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val pass  = etPass.text.toString().trim()
            val role  = spRole.selectedItem.toString()

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin bắt buộc (*)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val saveButton = btnView as Button
            saveButton.isEnabled = false
            saveButton.text = "Đang lưu..."

            val newUser = hashMapOf(
                "user_name"  to name,
                "user_email" to email,
                "user_phone" to phone,
                "user_pass"  to pass,
                "user_role"  to role,
                "address"    to "",
                "status"     to true
            )

            db.collection("users").add(newUser)
                .addOnSuccessListener { docRef ->
                    docRef.update("uid", docRef.id)
                    Toast.makeText(this, "Thêm user thành công!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener { ex ->
                    saveButton.isEnabled = true
                    saveButton.text = "Lưu"
                    Toast.makeText(this, "Lỗi: ${ex.message}", Toast.LENGTH_SHORT).show()
                }
        }

        dialog.show()
    }

    // ─── DIALOG SỬA USER ──────────────────────────────────────────────
    private fun showEditUserDialog(user: User) {
        val dialog = buildUserDialog(title = "Chỉnh sửa User")
        val etName  = dialog.findViewById<EditText>(R.id.etUserName)
        val etEmail = dialog.findViewById<EditText>(R.id.etUserEmail)
        val etPhone = dialog.findViewById<EditText>(R.id.etUserPhone)
        val etPass  = dialog.findViewById<EditText>(R.id.etUserPass)
        val spRole  = dialog.findViewById<Spinner>(R.id.spUserRole)

        // ✅ Điền sẵn dữ liệu hiện tại
        etName.setText(user.user_name)
        etEmail.setText(user.user_email)
        etPhone.setText(user.user_phone)

        // ✅ Mật khẩu không bắt buộc khi sửa — để trống = giữ nguyên
        etPass.hint = "Để trống nếu không đổi mật khẩu"

        // ✅ Chọn đúng role hiện tại
        val roleIndex = roles.indexOf(user.user_role).coerceAtLeast(0)
        spRole.setSelection(roleIndex)

        dialog.findViewById<Button>(R.id.btnSave).setOnClickListener { btnView ->
            val name  = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val pass  = etPass.text.toString().trim()
            val role  = spRole.selectedItem.toString()

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Tên và Email không được để trống!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (user.uid.isEmpty()) return@setOnClickListener

            val saveButton = btnView as Button
            saveButton.isEnabled = false
            saveButton.text = "Đang lưu..."

            // ✅ Chỉ update các field thay đổi; pass chỉ update nếu nhập mới
            val updatedData = hashMapOf<String, Any>(
                "user_name"  to name,
                "user_email" to email,
                "user_phone" to phone,
                "user_role"  to role
            )
            if (pass.isNotEmpty()) updatedData["user_pass"] = pass

            db.collection("users").document(user.uid)
                .update(updatedData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Đã cập nhật \"$name\"!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener { ex ->
                    saveButton.isEnabled = true
                    saveButton.text = "Lưu"
                    Toast.makeText(this, "Lỗi: ${ex.message}", Toast.LENGTH_SHORT).show()
                }
        }

        dialog.show()
    }

    // ─── HELPER: tạo dialog dùng chung cho thêm & sửa ─────────────────
    private fun buildUserDialog(title: String): Dialog {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_user)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        // ✅ Đổi tiêu đề dialog
        dialog.findViewById<TextView>(R.id.tvDialogTitle)?.text = title

        // Setup spinner roles
        dialog.findViewById<Spinner>(R.id.spUserRole)?.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, roles).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }

        dialog.findViewById<Button>(R.id.btnCancel)?.setOnClickListener { dialog.dismiss() }

        return dialog
    }
}