package com.project_a

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.adapters.OrderItemsAdapter
import java.text.NumberFormat
import java.util.Locale

class OrderDetailActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var orderId: String? = null
    
    private lateinit var tvOrderId: TextView
    private lateinit var tvCustomerName: TextView
    private lateinit var tvTableNumber: TextView
    private lateinit var tvOrderStatus: TextView
    private lateinit var tvTimeCreated: TextView
    private lateinit var rvOrderItems: RecyclerView
    private lateinit var tvSubtotal: TextView
    private lateinit var tvTax: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvPaymentMethod: TextView
    private lateinit var tvNotes: TextView
    private lateinit var btnBack: ImageButton
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_detail)

        orderId = intent.getStringExtra("orderId")
        
        initializeViews()
        setupListeners()
        
        if (orderId != null) {
            loadOrderDetails(orderId!!)
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy đơn hàng", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun initializeViews() {
        tvOrderId = findViewById(R.id.tvOrderIdDetail)
        tvCustomerName = findViewById(R.id.tvCustomerNameDetail)
        tvTableNumber = findViewById(R.id.tvTableNumberDetail)
        tvOrderStatus = findViewById(R.id.tvOrderStatusDetail)
        tvTimeCreated = findViewById(R.id.tvTimeCreatedDetail)
        rvOrderItems = findViewById(R.id.rvOrderItemsDetail)
        tvSubtotal = findViewById(R.id.tvSubtotalDetail)
        tvTax = findViewById(R.id.tvTaxDetail)
        tvTotal = findViewById(R.id.tvTotalDetail)
        tvPaymentMethod = findViewById(R.id.tvPaymentMethodDetail)
        tvNotes = findViewById(R.id.tvNotesDetail)
        btnBack = findViewById(R.id.btnBackDetail)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }
    }

    private fun loadOrderDetails(id: String) {
        db.collection("orders").document(id).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    displayOrderDetails(doc)
                } else {
                    Toast.makeText(this, "Đơn hàng không tồn tại", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi tải dữ liệu: ${it.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }

    private fun displayOrderDetails(doc: com.google.firebase.firestore.DocumentSnapshot) {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        
        tvOrderId.text = "Đơn #${doc.id.take(8)}"
        tvCustomerName.text = doc.getString("user_name") ?: "Khách hàng"
        tvTableNumber.text = doc.getString("table") ?: "Bàn --"
        tvOrderStatus.text = doc.getString("status") ?: "Chưa xác định"
        tvTimeCreated.text = doc.getString("time_string") ?: "N/A"
        
        val totalPrice = doc.getLong("total_price") ?: 0
        val tax = (totalPrice * 0.1).toLong()
        val subtotal = totalPrice - tax
        
        tvSubtotal.text = formatter.format(subtotal)
        tvTax.text = formatter.format(tax)
        tvTotal.text = formatter.format(totalPrice)
        tvPaymentMethod.text = doc.getString("payment_method") ?: "Tiền mặt"
        
        val notes = doc.getString("notes") ?: ""
        if (notes.isNotEmpty()) {
            tvNotes.text = notes
            findViewById<View>(R.id.layoutNotes).visibility = View.VISIBLE
        } else {
            findViewById<View>(R.id.layoutNotes).visibility = View.GONE
        }
        
        // Hiển thị trạng thái với màu sắc
        when (tvOrderStatus.text.toString()) {
            "Chờ xác nhận" -> tvOrderStatus.setTextColor(Color.parseColor("#6B7280"))
            "Đang chuẩn bị", "Đang nấu" -> tvOrderStatus.setTextColor(Color.parseColor("#EF4444"))
            "Hoàn thành", "Đã phục vụ" -> tvOrderStatus.setTextColor(Color.parseColor("#D97706"))
            "Đã thanh toán" -> tvOrderStatus.setTextColor(Color.parseColor("#65A30D"))
            else -> tvOrderStatus.setTextColor(Color.parseColor("#374151"))
        }
        
        // Tải danh sách các món ăn
        @Suppress("UNCHECKED_CAST")
        val items = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
        setupOrderItemsRecyclerView(items)
    }

    private fun setupOrderItemsRecyclerView(items: List<Map<String, Any>>) {
        val adapter = OrderItemsAdapter(items)
        rvOrderItems.layoutManager = LinearLayoutManager(this)
        rvOrderItems.adapter = adapter
    }
}
