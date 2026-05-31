package com.project_a

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.project_a.models.CartManager

class CustomerTableActivity : AppCompatActivity() {

    private lateinit var btnFloorGround: TextView
    private lateinit var btnFloor1: TextView
    private lateinit var btnFloor2: TextView
    private lateinit var tvCurrentFloorLabel: TextView
    
    private lateinit var layoutConfirm: LinearLayout
    private lateinit var tvSelectedTableInfo: TextView
    private lateinit var btnConfirmTable: Button

    private lateinit var table1: View
    private lateinit var table2: View
    private lateinit var table3: View
    private lateinit var table4: View
    private lateinit var table5: View
    private lateinit var table6: View

    private var selectedTableId: String? = null
    private var selectedTableName: String? = null
    private var currentFloor = "Trệt"
    private var customerRealName: String = "Khách hàng"
    
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var tableListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_table_list)

        // 1. Ánh xạ View
        btnFloorGround = findViewById(R.id.btnFloorGround)
        btnFloor1 = findViewById(R.id.btnFloor1)
        btnFloor2 = findViewById(R.id.btnFloor2)
        tvCurrentFloorLabel = findViewById(R.id.tvCurrentFloorLabel)
        
        layoutConfirm = findViewById(R.id.layoutConfirm)
        tvSelectedTableInfo = findViewById(R.id.tvSelectedTableInfo)
        btnConfirmTable = findViewById(R.id.btnConfirmTable)

        table1 = findViewById(R.id.table1)
        table2 = findViewById(R.id.table2)
        table3 = findViewById(R.id.table3)
        table4 = findViewById(R.id.table4)
        table5 = findViewById(R.id.table5)
        table6 = findViewById(R.id.table6)

        // 2. Sự kiện nhấn nút tầng
        btnFloorGround.setOnClickListener { selectFloor(0) }
        btnFloor1.setOnClickListener { selectFloor(1) }
        btnFloor2.setOnClickListener { selectFloor(2) }

        loadCustomerInfo()
        selectFloor(0)

        btnConfirmTable.setOnClickListener {
            sendBookingRequest()
        }
    }

    private fun loadCustomerInfo() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get().addOnSuccessListener { doc ->
            customerRealName = doc.getString("user_name") ?: "Khách hàng"
        }
    }

    private fun selectFloor(floorIndex: Int) {
        currentFloor = when(floorIndex) {
            0 -> "Trệt"
            1 -> "Lầu 1"
            else -> "Lầu 2"
        }
        tvCurrentFloorLabel.text = currentFloor
        updateTabState(btnFloorGround, floorIndex == 0)
        updateTabState(btnFloor1, floorIndex == 1)
        updateTabState(btnFloor2, floorIndex == 2)
        
        listenToTables(currentFloor)
    }

    private fun listenToTables(floor: String) {
        tableListener?.remove()
        tableListener = db.collection("tables")
            .whereEqualTo("floor", floor)
            .addSnapshotListener { snapshots, _ ->
                val views = listOf(table1, table2, table3, table4, table5, table6)
                views.forEach { it.visibility = View.INVISIBLE }
                
                snapshots?.documents?.forEachIndexed { index, doc ->
                    if (index < views.size) {
                        val view = views[index]
                        view.visibility = View.VISIBLE
                        setupTableItem(view, doc.id, doc.getString("name") ?: "", doc.getString("capacity") ?: "4 chỗ", doc.getString("status") ?: "Trống")
                    }
                }
            }
    }

    private fun setupTableItem(view: View, id: String, name: String, cap: String, status: String) {
        val tvName = view.findViewById<TextView>(R.id.tvTableName)
        val tvStatus = view.findViewById<TextView>(R.id.tvTableStatus)
        val tvCap = view.findViewById<TextView>(R.id.tvTableCapacity)
        val layout = view.findViewById<LinearLayout>(R.id.layoutTableCard)

        tvName.text = name
        tvStatus.text = status
        tvCap.text = cap
        
        when(status) {
            "Trống" -> {
                tvStatus.setTextColor(Color.parseColor("#65A30D"))
                layout.setBackgroundColor(Color.WHITE)
                view.setOnClickListener {
                    selectedTableId = id
                    selectedTableName = name
                    tvSelectedTableInfo.text = "$name ($currentFloor) đang được chọn"
                    layoutConfirm.visibility = View.VISIBLE
                    
                    // Reset others and highlight selected if needed (simple toast for now)
                    Toast.makeText(this, "Đã chọn $name", Toast.LENGTH_SHORT).show()
                }
            }
            "Chờ duyệt" -> {
                tvStatus.setTextColor(Color.parseColor("#D97706"))
                layout.setBackgroundColor(Color.WHITE)
                view.setOnClickListener { Toast.makeText(this, "Bàn này đang chờ duyệt", Toast.LENGTH_SHORT).show() }
            }
            else -> {
                tvStatus.setTextColor(Color.parseColor("#EF4444"))
                layout.setBackgroundResource(R.drawable.bg_table_card_occupied)
                view.setOnClickListener { Toast.makeText(this, "Bàn đã có người", Toast.LENGTH_SHORT).show() }
            }
        }
    }

    private fun sendBookingRequest() {
        val uid = auth.currentUser?.uid ?: return
        if (selectedTableId == null) return

        btnConfirmTable.isEnabled = false
        btnConfirmTable.text = "Đang gửi..."

        val updateData = mapOf(
            "status" to "Chờ duyệt",
            "current_user_id" to uid,
            "customer_name" to customerRealName
        )

        db.collection("tables").document(selectedTableId!!)
            .update(updateData)
            .addOnSuccessListener {
                CartManager.selectedTable = "$selectedTableName ($currentFloor)"
                Toast.makeText(this, "Đã gửi yêu cầu đặt bàn! Vui lòng chờ nhân viên xác nhận.", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener {
                btnConfirmTable.isEnabled = true
                btnConfirmTable.text = "Xác nhận ↗"
                Toast.makeText(this, "Lỗi: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateTabState(tv: TextView, active: Boolean) {
        if (active) {
            tv.setBackgroundResource(R.drawable.bg_floor_tab_active)
            tv.setTextColor(Color.WHITE)
            tv.setTypeface(null, Typeface.BOLD)
        } else {
            tv.setBackgroundResource(R.drawable.bg_edittext)
            tv.setTextColor(Color.parseColor("#3A2A1A"))
            tv.setTypeface(null, Typeface.NORMAL)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tableListener?.remove()
    }
}
