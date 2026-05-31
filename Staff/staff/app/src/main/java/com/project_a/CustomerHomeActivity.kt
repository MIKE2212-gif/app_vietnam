package com.project_a

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.project_a.admin.FoodItem
import com.project_a.models.CartManager
import java.text.NumberFormat
import java.util.Locale

class CustomerHomeActivity : AppCompatActivity() {

    private lateinit var tvCurrentTable: TextView
    private lateinit var tvTableStatusLabel: TextView
    private lateinit var btnChangeTable: Button
    private lateinit var layoutTableActions: LinearLayout
    private lateinit var btnCancelTable: Button
    private lateinit var btnRequestPayment: Button
    
    private lateinit var ivFeaturedFood: ImageView
    private lateinit var tvFeaturedFoodName: TextView
    private lateinit var tvFeaturedFoodPrice: TextView

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var tableListener: ListenerRegistration? = null
    private var currentTableId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_home)

        // 1. Ánh xạ View
        tvCurrentTable = findViewById(R.id.tvCurrentTable)
        tvTableStatusLabel = findViewById(R.id.tvTableStatusLabel)
        btnChangeTable = findViewById(R.id.btnChangeTable)
        layoutTableActions = findViewById(R.id.layoutTableActions)
        btnCancelTable = findViewById(R.id.btnCancelTable)
        btnRequestPayment = findViewById(R.id.btnRequestPayment)
        
        ivFeaturedFood = findViewById(R.id.ivFeaturedFood)
        tvFeaturedFoodName = findViewById(R.id.tvFeaturedFoodName)
        tvFeaturedFoodPrice = findViewById(R.id.tvFeaturedFoodPrice)

        // 2. Các sự kiện chính
        btnChangeTable.setOnClickListener {
            startActivity(Intent(this, CustomerTableActivity::class.java))
        }

        btnCancelTable.setOnClickListener {
            showCancelConfirmDialog()
        }

        btnRequestPayment.setOnClickListener {
            calculateTotalAndShowOptions()
        }

        findViewById<View>(R.id.btnQuickMenu).setOnClickListener {
            startActivity(Intent(this, CustomerMenuActivity::class.java))
        }

        findViewById<View>(R.id.btnQuickCart).setOnClickListener {
            startActivity(Intent(this, CustomerCartActivity::class.java))
        }

        findViewById<View>(R.id.btnQuickReservation).setOnClickListener {
            startActivity(Intent(this, CustomerTableActivity::class.java))
        }

        // Chatbot button
        findViewById<View>(R.id.btnChatBot).setOnClickListener {
            startActivity(Intent(this, CustomerChatBotActivity::class.java))
        }

        // 3. Khởi tạo dữ liệu
        loadFeaturedFood()
        setupBottomNavigation()
    }

    private fun showCancelConfirmDialog() {
        AlertDialog.Builder(this)
            .setTitle("Hủy đặt bàn")
            .setMessage("Bạn có chắc chắn muốn hủy yêu cầu đặt bàn này?")
            .setPositiveButton("Hủy ngay") { _, _ -> cancelTableRequest() }
            .setNegativeButton("Quay lại", null)
            .show()
    }

    private fun calculateTotalAndShowOptions() {
        val user = auth.currentUser ?: return
        val tableName = CartManager.selectedTable
        
        // Tính tổng tiền các đơn hàng chưa thanh toán của bàn này
        db.collection("orders")
            .whereEqualTo("user_id", user.uid)
            .whereEqualTo("table", tableName)
            .get()
            .addOnSuccessListener { snapshots ->
                var total: Long = 0
                snapshots.forEach { doc ->
                    val status = doc.getString("status") ?: ""
                    if (status != "Đã thanh toán" && status != "Đã hủy") {
                        total += doc.getLong("total_price") ?: 0L
                    }
                }
                showPaymentMethodDialog(total)
            }
            .addOnFailureListener {
                showPaymentMethodDialog(0)
            }
    }

    private fun showPaymentMethodDialog(totalAmount: Long) {
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        val amountStr = formatter.format(totalAmount)
        
        val methods = arrayOf("Tiền mặt ($amountStr)", "Chuyển khoản Online ($amountStr)")
        AlertDialog.Builder(this)
            .setTitle("Chọn phương thức thanh toán")
            .setItems(methods) { _, which ->
                if (which == 1) showQRCodeDialog(totalAmount)
                else sendPaymentRequest("Tiền mặt", totalAmount)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showQRCodeDialog(amount: Long) {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_payment, null)
        builder.setView(dialogView)
        val dialog = builder.create()

        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
        dialogView.findViewById<TextView>(R.id.tvQRCodeInfo)?.text = 
            "Ngân hàng: MB Bank\nSTK: 0123456789\nTên: QUAN NHA VIET\nSố tiền: ${formatter.format(amount)}"

        dialogView.findViewById<Button>(R.id.btnPaidOffline).setOnClickListener {
            sendPaymentRequest("Chuyển khoản", amount)
            dialog.dismiss()
        }
        dialogView.findViewById<Button>(R.id.btnCancelPayment).setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun sendPaymentRequest(method: String, amount: Long) {
        currentTableId?.let { id ->
            db.collection("tables").document(id)
                .update(mapOf(
                    "status" to "Yêu cầu thanh toán",
                    "payment_method" to method,
                    "total_amount" to amount
                ))
                .addOnSuccessListener {
                    Toast.makeText(this, "Đã gửi yêu cầu thanh toán. Vui lòng chờ giây lát!", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun cancelTableRequest() {
        currentTableId?.let { id ->
            db.collection("tables").document(id)
                .update(mapOf(
                    "status" to "Trống",
                    "current_user_id" to null,
                    "customer_name" to null
                ))
                .addOnSuccessListener {
                    Toast.makeText(this, "Đã hủy yêu cầu thành công", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun listenToUserTable() {
        val user = auth.currentUser ?: return
        tableListener?.remove()
        tableListener = db.collection("tables")
            .whereEqualTo("current_user_id", user.uid)
            .addSnapshotListener { snapshots, _ ->
                if (snapshots == null || snapshots.isEmpty) {
                    resetUI()
                    return@addSnapshotListener
                }

                val doc = snapshots.documents[0]
                currentTableId = doc.id
                val status = doc.getString("status") ?: ""
                val name = doc.getString("name") ?: ""
                val floor = doc.getString("floor") ?: ""
                
                CartManager.selectedTable = "$name ($floor)"
                tvCurrentTable.text = CartManager.selectedTable
                layoutTableActions.visibility = View.VISIBLE
                btnChangeTable.visibility = View.GONE

                when (status) {
                    "Chờ duyệt" -> {
                        tvTableStatusLabel.text = "Đang chờ nhân viên duyệt..."
                        tvTableStatusLabel.setTextColor(Color.parseColor("#D97706"))
                        btnCancelTable.visibility = View.VISIBLE
                        btnRequestPayment.visibility = View.GONE
                    }
                    "Đang dùng" -> {
                        tvTableStatusLabel.text = "Bạn đang ngồi bàn này"
                        tvTableStatusLabel.setTextColor(Color.parseColor("#65A30D"))
                        btnCancelTable.visibility = View.GONE
                        btnRequestPayment.visibility = View.VISIBLE
                        btnRequestPayment.isEnabled = true
                        btnRequestPayment.text = "Thanh toán"
                    }
                    "Yêu cầu thanh toán" -> {
                        tvTableStatusLabel.text = "Đang chờ thu tiền..."
                        tvTableStatusLabel.setTextColor(Color.parseColor("#D97706"))
                        btnCancelTable.visibility = View.GONE
                        btnRequestPayment.visibility = View.VISIBLE
                        btnRequestPayment.isEnabled = false
                        btnRequestPayment.text = "Đang xử lý..."
                    }
                }
            }
    }

    private fun resetUI() {
        tvCurrentTable.text = "Chưa chọn bàn"
        tvTableStatusLabel.text = "Vị trí bàn hiện tại"
        tvTableStatusLabel.setTextColor(Color.GRAY)
        layoutTableActions.visibility = View.GONE
        btnChangeTable.visibility = View.VISIBLE
        CartManager.selectedTable = "Chưa chọn bàn"
    }

    private fun loadFeaturedFood() {
        db.collection("foodlist")
            .whereEqualTo("is_available", true)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val foodList = result.toObjects(FoodItem::class.java)
                    val featured = foodList.random()
                    tvFeaturedFoodName.text = featured.food_name
                    val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
                    tvFeaturedFoodPrice.text = formatter.format(featured.price)
                    if (featured.imageUrl.isNotEmpty()) {
                        Glide.with(this).load(featured.imageUrl).centerCrop().into(ivFeaturedFood)
                    }
                }
            }
    }

    override fun onStart() {
        super.onStart()
        listenToUserTable()
    }

    override fun onStop() {
        super.onStop()
        tableListener?.remove()
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivNavHome)?.setColorFilter(Color.parseColor("#C47A3A"))
        findViewById<TextView>(R.id.tvNavHome)?.apply {
            setTextColor(Color.parseColor("#C47A3A"))
            setTypeface(null, Typeface.BOLD)
        }

        findViewById<LinearLayout>(R.id.navMenu)?.setOnClickListener {
            startActivity(Intent(this, CustomerMenuActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
        }
        findViewById<LinearLayout>(R.id.navCart)?.setOnClickListener {
            startActivity(Intent(this, CustomerCartActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
        }
        findViewById<LinearLayout>(R.id.navOrder)?.setOnClickListener {
            startActivity(Intent(this, CustomerOrderActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
        }
        findViewById<LinearLayout>(R.id.navProfile)?.setOnClickListener {
            startActivity(Intent(this, CustomerProfileActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT })
        }
    }

    private fun updateCartBadge() {
        val count = CartManager.getItems().sumOf { it.quantity }
        val tvBadge = findViewById<TextView>(R.id.tvCartBadge)
        if (tvBadge != null) {
            if (count > 0) {
                tvBadge.visibility = View.VISIBLE
                tvBadge.text = count.toString()
            } else {
                tvBadge.visibility = View.GONE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
    }
}
