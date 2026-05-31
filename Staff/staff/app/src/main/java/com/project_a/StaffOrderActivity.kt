package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.project_a.R
import com.project_a.models.OrderItem

class StaffOrderActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var rvOrders: RecyclerView
    private lateinit var tvNoOrders: TextView
    private var adapter: StaffOrderAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_staff_order)

        rvOrders = findViewById(R.id.rvOrdersStaff)
        tvNoOrders = findViewById(R.id.tvNoOrdersStaff)

        setupBottomNavigation()
        loadRealOrders()
    }

    private fun loadRealOrders() {
        db.collection("orders")
            .orderBy("created_at", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Lỗi kết nối: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }
                
                val orderList = mutableListOf<OrderItem>()
                snapshots?.forEach { doc ->
                    try {
                        @Suppress("UNCHECKED_CAST")
                        val items = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                        
                        val order = OrderItem(
                            orderId = doc.id,
                            userId = doc.getString("user_id") ?: "",
                            userName = doc.getString("user_name") ?: "Khách",
                            table = doc.getString("table") ?: "Bàn --",
                            itemsSummary = doc.getString("items_summary") ?: "",
                            totalPrice = doc.getLong("total_price") ?: 0L,
                            status = doc.getString("status") ?: "Chờ xác nhận",
                            timeString = doc.getString("time_string") ?: "",
                            paymentMethod = doc.getString("payment_method") ?: "Tiền mặt",
                            items = items
                        )
                        // Chỉ hiển thị các đơn chưa hoàn thành
                        if (order.status != "Đã thanh toán" && order.status != "Đã hủy") {
                            orderList.add(order)
                        }
                    } catch (ex: Exception) {
                        ex.printStackTrace()
                    }
                }

                if (orderList.isEmpty()) {
                    tvNoOrders.visibility = View.VISIBLE
                    rvOrders.visibility = View.GONE
                } else {
                    tvNoOrders.visibility = View.GONE
                    rvOrders.visibility = View.VISIBLE
                    updateRecyclerView(orderList)
                }
            }
    }

    private fun updateRecyclerView(list: List<OrderItem>) {
        adapter = StaffOrderAdapter(
            list,
            { id, nextStatus ->
                db.collection("orders").document(id)
                    .update("status", nextStatus)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã cập nhật trạng thái món", Toast.LENGTH_SHORT).show()
                    }
            },
            { orderId ->
                // Mở OrderDetailActivity
                val intent = Intent(this, OrderDetailActivity::class.java)
                intent.putExtra("orderId", orderId)
                startActivity(intent)
            }
        )
        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = adapter
    }

    private fun setupBottomNavigation() {
        val ivNavMenu = findViewById<ImageView>(R.id.ivNavMenu)
        val tvNavMenu = findViewById<TextView>(R.id.tvNavMenu)
        ivNavMenu?.setColorFilter(Color.parseColor("#C47A3A"))
        tvNavMenu?.setTextColor(Color.parseColor("#C47A3A"))
        tvNavMenu?.setTypeface(null, Typeface.BOLD)

        findViewById<LinearLayout>(R.id.navTable)?.setOnClickListener {
            val intent = Intent(this, StaffTableActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.navRequest)?.setOnClickListener {
            val intent = Intent(this, StaffTableRequestDetailActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
        findViewById<LinearLayout>(R.id.navProfile)?.setOnClickListener {
            val intent = Intent(this, StaffProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
    }
}
