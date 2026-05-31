package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class StaffTableActivity : AppCompatActivity() {

    private lateinit var btnFloorGround: TextView
    private lateinit var btnFloor1: TextView
    private lateinit var btnFloor2: TextView
    private lateinit var tvHeaderFloor: TextView
    private lateinit var tvNotificationMessage: TextView
    private lateinit var btnViewNotification: TextView
    private lateinit var layoutNotificationBar: View

    private lateinit var table1: View
    private lateinit var table2: View
    private lateinit var table3: View
    private lateinit var table4: View
    private lateinit var table5: View
    private lateinit var table6: View

    private val db = FirebaseFirestore.getInstance()
    private var tableListener: ListenerRegistration? = null
    private var notificationListener: ListenerRegistration? = null
    private var waitingTableId: String? = null
    private var currentFloor = "Trệt"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_table_list)

        // 1. Ánh xạ View
        btnFloorGround = findViewById(R.id.btnFloorGround)
        btnFloor1 = findViewById(R.id.btnFloor1)
        btnFloor2 = findViewById(R.id.btnFloor2)
        tvHeaderFloor = findViewById(R.id.tvHeaderFloor)
        
        layoutNotificationBar = findViewById(R.id.layoutNotificationBar)
        tvNotificationMessage = findViewById(R.id.tvNotificationMessage)
        btnViewNotification = findViewById(R.id.btnViewNotification)

        table1 = findViewById(R.id.table1)
        table2 = findViewById(R.id.table2)
        table3 = findViewById(R.id.table3)
        table4 = findViewById(R.id.table4)
        table5 = findViewById(R.id.table5)
        table6 = findViewById(R.id.table6)

        // 2. Click listeners
        btnFloorGround.setOnClickListener { selectFloor("Trệt") }
        btnFloor1.setOnClickListener { selectFloor("Lầu 1") }
        btnFloor2.setOnClickListener { selectFloor("Lầu 2") }

        // Mẹo khôi phục: Nhấn giữ vào tiêu đề "Danh sách bàn" để tạo lại dữ liệu chuẩn
        findViewById<View>(R.id.header)?.setOnLongClickListener {
            showResetTablesDialog()
            true
        }

        btnViewNotification.setOnClickListener {
            waitingTableId?.let { id ->
                val intent = Intent(this, StaffTableRequestDetailActivity::class.java)
                intent.putExtra("tableId", id)
                startActivity(intent)
            }
        }

        // 3. Khởi tạo
        selectFloor("Trệt")
        setupBottomNavigation()
        listenToRequests()
    }

    private fun showResetTablesDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Khôi phục danh sách bàn")
            .setMessage("Bạn có muốn xóa dữ liệu cũ và tạo lại 6 bàn mẫu (2 bàn mỗi tầng) không?")
            .setPositiveButton("Khôi phục") { _, _ -> resetAllTables() }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun resetAllTables() {
        Toast.makeText(this, "Đang xử lý...", Toast.LENGTH_SHORT).show()
        db.collection("tables").get().addOnSuccessListener { snapshots ->
            val batch = db.batch()
            // Xóa hết dữ liệu lỗi cũ
            for (doc in snapshots) {
                batch.delete(doc.reference)
            }
            
            // Tạo lại 6 bàn chuẩn
            val tables = listOf(
                mapOf("name" to "Bàn 1", "floor" to "Trệt", "capacity" to "4 chỗ", "status" to "Trống"),
                mapOf("name" to "Bàn 2", "floor" to "Trệt", "capacity" to "2 chỗ", "status" to "Trống"),
                mapOf("name" to "Bàn 3", "floor" to "Lầu 1", "capacity" to "4 chỗ", "status" to "Trống"),
                mapOf("name" to "Bàn 4", "floor" to "Lầu 1", "capacity" to "6 chỗ", "status" to "Trống"),
                mapOf("name" to "Bàn 5", "floor" to "Lầu 2", "capacity" to "4 chỗ", "status" to "Trống"),
                mapOf("name" to "Bàn 6", "floor" to "Lầu 2", "capacity" to "2 chỗ", "status" to "Trống")
            )

            tables.forEach { data ->
                batch.set(db.collection("tables").document(), data)
            }
            
            batch.commit().addOnSuccessListener {
                Toast.makeText(this, "Đã khôi phục bàn thành công!", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun listenToRequests() {
        notificationListener?.remove()
        notificationListener = db.collection("tables")
            .addSnapshotListener { snapshots, _ ->
                val targetTable = snapshots?.documents?.find { 
                    val s = it.getString("status") ?: ""
                    s == "Chờ duyệt" || s == "Yêu cầu thanh toán" 
                }

                if (targetTable != null) {
                    waitingTableId = targetTable.id
                    val name = targetTable.getString("name") ?: ""
                    val status = targetTable.getString("status") ?: ""
                    tvNotificationMessage.text = if (status == "Chờ duyệt") 
                        "$name có yêu cầu ngồi mới" else "$name yêu cầu thanh toán"
                    layoutNotificationBar.visibility = View.VISIBLE
                } else {
                    layoutNotificationBar.visibility = View.GONE
                }
            }
    }

    private fun selectFloor(floor: String) {
        currentFloor = floor
        tvHeaderFloor.text = floor
        updateTabState(btnFloorGround, floor == "Trệt")
        updateTabState(btnFloor1, floor == "Lầu 1")
        updateTabState(btnFloor2, floor == "Lầu 2")
        listenToTables(floor)
    }

    private fun listenToTables(floor: String) {
        tableListener?.remove()
        tableListener = db.collection("tables")
            .addSnapshotListener { snapshots, _ ->
                val tableViews = listOf(table1, table2, table3, table4, table5, table6)
                tableViews.forEach { it.visibility = View.INVISIBLE }
                
                if (snapshots == null || snapshots.isEmpty) {
                    return@addSnapshotListener
                }

                // Lọc chính xác theo tầng (có trim khoảng trắng)
                val filtered = snapshots.documents.filter { 
                    it.getString("floor")?.trim() == floor.trim() 
                }

                if (filtered.isEmpty()) {
                    Toast.makeText(this, "Tầng này chưa có bàn. Nhấn giữ tiêu đề để tạo bàn.", Toast.LENGTH_SHORT).show()
                }

                filtered.forEachIndexed { index, doc ->
                    if (index < tableViews.size) {
                        val view = tableViews[index]
                        view.visibility = View.VISIBLE
                        setTableData(view, doc.id, doc.getString("name")?:"", doc.getString("capacity")?:"", doc.getString("status")?:"Trống")
                    }
                }
            }
    }

    private fun setTableData(view: View, id: String, name: String, cap: String, status: String) {
        val tvName = view.findViewById<TextView>(R.id.tvTableName)
        val tvStatus = view.findViewById<TextView>(R.id.tvTableStatus)
        val tvCap = view.findViewById<TextView>(R.id.tvTableCapacity)
        val layout = view.findViewById<LinearLayout>(R.id.layoutTableCard)
        val ivWarn = view.findViewById<ImageView>(R.id.ivStatusIcon)

        tvName.text = name
        tvStatus.text = status
        tvCap.text = if (cap.isEmpty()) "4 chỗ" else cap
        ivWarn.visibility = if (status == "Chờ duyệt" || status == "Yêu cầu thanh toán") View.VISIBLE else View.GONE

        when (status) {
            "Trống" -> {
                layout.setBackgroundResource(R.drawable.bg_table_card)
                tvStatus.setTextColor(Color.parseColor("#65A30D"))
            }
            "Chờ duyệt" -> {
                layout.setBackgroundResource(R.drawable.bg_table_card)
                tvStatus.setTextColor(Color.parseColor("#D97706"))
            }
            "Yêu cầu thanh toán" -> {
                layout.setBackgroundResource(R.drawable.bg_table_card_occupied)
                tvStatus.setTextColor(Color.parseColor("#D97706"))
            }
            else -> {
                layout.setBackgroundResource(R.drawable.bg_table_card_occupied)
                tvStatus.setTextColor(Color.parseColor("#EF4444"))
            }
        }

        view.setOnClickListener {
            if (status == "Chờ duyệt") {
                startActivity(Intent(this, StaffTableRequestDetailActivity::class.java).putExtra("tableId", id))
            } else if (status == "Yêu cầu thanh toán") {
                showConfirmPaymentDialog(id, name)
            } else {
                Toast.makeText(this, "Bàn $name: $status", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showConfirmPaymentDialog(id: String, name: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Xác nhận thanh toán")
            .setMessage("Giải phóng $name về trạng thái Trống?")
            .setPositiveButton("Xác nhận") { _, _ ->
                db.collection("tables").document(id).update(mapOf(
                    "status" to "Trống", 
                    "current_user_id" to null, 
                    "customer_name" to null,
                    "payment_method" to null
                )).addOnSuccessListener {
                    Toast.makeText(this, "Đã dọn bàn $name", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Đóng", null).show()
    }

    private fun updateTabState(tv: TextView, active: Boolean) {
        if (active) {
            tv.setBackgroundResource(R.drawable.bg_floor_tab_active)
            tv.setTextColor(Color.WHITE)
            tv.setTypeface(null, Typeface.BOLD)
        } else {
            tv.setBackgroundResource(R.drawable.bg_edittext)
            tv.setTextColor(Color.BLACK)
            tv.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivNavTable)?.setColorFilter(Color.parseColor("#C47A3A"))
        findViewById<TextView>(R.id.tvNavTable)?.setTextColor(Color.parseColor("#C47A3A"))
        findViewById<LinearLayout>(R.id.navMenu)?.setOnClickListener {
            startActivity(Intent(this, StaffOrderActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
        }
        findViewById<LinearLayout>(R.id.navProfile)?.setOnClickListener {
            startActivity(Intent(this, StaffProfileActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tableListener?.remove()
        notificationListener?.remove()
    }
}
