package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class StaffTableRequestDetailActivity : AppCompatActivity() {
    
    private val db = FirebaseFirestore.getInstance()
    private var tableId: String? = null
    
    private lateinit var tvCustomerName: TextView
    private lateinit var tvRequestedTable: TextView
    private lateinit var tvTableStatus: TextView
    private lateinit var tvTableCapacity: TextView
    private lateinit var spinnerChangeTable: Spinner

    private var currentCustomerId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_table_request_detail)

        tableId = intent.getStringExtra("tableId")

        // Ánh xạ View chính xác từ activity_table_request_detail.xml
        tvCustomerName = findViewById(R.id.tvCustomerName)
        tvRequestedTable = findViewById(R.id.tvRequestedTable)
        tvTableStatus = findViewById(R.id.tvTableStatus)
        tvTableCapacity = findViewById(R.id.tvTableCapacity)
        spinnerChangeTable = findViewById(R.id.spinnerChangeTable)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        setupBottomNavigation()
        loadRequestData()
        setupSpinner()

        findViewById<Button>(R.id.btnApprove).setOnClickListener { approveRequest() }
        findViewById<Button>(R.id.btnReject).setOnClickListener { rejectRequest() }
    }

    private fun loadRequestData() {
        if (tableId == null) return
        db.collection("tables").document(tableId!!).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val name = doc.getString("name") ?: ""
                    val floor = doc.getString("floor") ?: ""
                    val customer = doc.getString("customer_name") ?: "Khách hàng"
                    val capacity = doc.getString("capacity") ?: "4 chỗ"
                    currentCustomerId = doc.getString("current_user_id")
                    
                    tvCustomerName.text = customer
                    tvRequestedTable.text = "$name ($floor)"
                    tvTableCapacity.text = capacity
                    tvTableStatus.text = "Đang chờ duyệt"
                    tvTableStatus.setTextColor(Color.parseColor("#D97706"))
                }
            }
    }

    private fun setupSpinner() {
        // Lấy danh sách bàn Trống để có thể đổi cho khách nếu cần
        db.collection("tables").whereEqualTo("status", "Trống").get()
            .addOnSuccessListener { snapshots ->
                val tablesList = mutableListOf<String>()
                tablesList.add("Giữ nguyên bàn yêu cầu")
                for (doc in snapshots) {
                    val n = doc.getString("name")
                    val f = doc.getString("floor")
                    tablesList.add("$n ($f)")
                }
                val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tablesList)
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerChangeTable.adapter = spinnerAdapter
            }
    }

    private fun approveRequest() {
        if (tableId == null) return
        val selectedOption = spinnerChangeTable.selectedItem.toString()
        
        if (selectedOption == "Giữ nguyên bàn yêu cầu") {
            // Duyệt bàn khách đã chọn
            db.collection("tables").document(tableId!!).update("status", "Đang dùng")
                .addOnSuccessListener {
                    Toast.makeText(this, "Đã duyệt bàn thành công!", Toast.LENGTH_SHORT).show()
                    finish()
                }
        } else {
            // Giải phóng bàn cũ và chuyển khách sang bàn mới
            db.collection("tables").document(tableId!!).update(mapOf(
                "status" to "Trống", 
                "current_user_id" to null, 
                "customer_name" to null
            ))
            
            val newName = selectedOption.substringBefore(" (")
            db.collection("tables").whereEqualTo("name", newName).get().addOnSuccessListener { res ->
                if (!res.isEmpty) {
                    val newDocId = res.documents[0].id
                    db.collection("tables").document(newDocId).update(mapOf(
                        "status" to "Đang dùng",
                        "customer_name" to tvCustomerName.text.toString(),
                        "current_user_id" to currentCustomerId
                    ))
                    Toast.makeText(this, "Đã chuyển khách sang $newName", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun rejectRequest() {
        tableId?.let {
            db.collection("tables").document(it).update(mapOf(
                "status" to "Trống", 
                "current_user_id" to null, 
                "customer_name" to null
            )).addOnSuccessListener {
                Toast.makeText(this, "Đã từ chối yêu cầu", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun setupBottomNavigation() {
        findViewById<LinearLayout>(R.id.navTable)?.setOnClickListener {
            val intent = Intent(this, StaffTableActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
    }
}
