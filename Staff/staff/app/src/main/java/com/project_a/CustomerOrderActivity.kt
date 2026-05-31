package com.project_a

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.project_a.models.CartManager
import com.project_a.models.OrderItem

class CustomerOrderActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var orderListener: ListenerRegistration? = null

    private lateinit var rvOrders: RecyclerView
    private lateinit var tvNoOrders: TextView
    private lateinit var adapter: CustomerOrderAdapter

    private lateinit var tvTabProcessing: TextView
    private lateinit var tvTabCompleted: TextView
    private lateinit var tvTabCancelled: TextView
    private lateinit var indicatorProcessing: View
    private lateinit var indicatorCompleted: View
    private lateinit var indicatorCancelled: View

    private val allOrders = mutableListOf<OrderItem>()
    private var currentTab = "processing"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_order)

        rvOrders = findViewById(R.id.rvOrders)
        tvNoOrders = findViewById(R.id.tvNoOrders)

        // Ánh xạ tab components
        tvTabProcessing = findViewById(R.id.tvTabProcessing)
        tvTabCompleted = findViewById(R.id.tvTabCompleted)
        tvTabCancelled = findViewById(R.id.tvTabCancelled)
        indicatorProcessing = findViewById(R.id.indicatorProcessing)
        indicatorCompleted = findViewById(R.id.indicatorCompleted)
        indicatorCancelled = findViewById(R.id.indicatorCancelled)

        adapter = CustomerOrderAdapter(mutableListOf())
        rvOrders.layoutManager = LinearLayoutManager(this)
        rvOrders.adapter = adapter

        findViewById<LinearLayout>(R.id.btnTabProcessing).setOnClickListener { selectTab("processing") }
        findViewById<LinearLayout>(R.id.btnTabCompleted).setOnClickListener { selectTab("completed") }
        findViewById<LinearLayout>(R.id.btnTabCancelled).setOnClickListener { selectTab("cancelled") }

        setupBottomNavigation()
        startListeningToOrders()
    }

    private fun startListeningToOrders() {
        val user = auth.currentUser ?: return
        orderListener?.remove()
        orderListener = db.collection("orders")
            .whereEqualTo("user_id", user.uid)
            .orderBy("created_at", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener
                allOrders.clear()
                snapshots?.forEach { doc ->
                    try {
                        allOrders.add(OrderItem(
                            orderId = doc.id,
                            userId = doc.getString("user_id") ?: "",
                            userName = doc.getString("user_name") ?: "",
                            table = doc.getString("table") ?: "",
                            itemsSummary = doc.getString("items_summary") ?: "",
                            totalPrice = doc.getLong("total_price") ?: 0L,
                            status = doc.getString("status") ?: "Đang nấu",
                            timeString = doc.getString("time_string") ?: ""
                        ))
                    } catch (ex: Exception) {}
                }
                applyFilter()
            }
    }

    private fun selectTab(tab: String) {
        currentTab = tab
        updateTabUI(tab)
        applyFilter()
    }

    private fun updateTabUI(tab: String) {
        val primary = Color.parseColor("#C47A3A")
        val gray = Color.parseColor("#888888")

        tvTabProcessing.setTextColor(if (tab == "processing") primary else gray)
        tvTabProcessing.setTypeface(null, if (tab == "processing") Typeface.BOLD else Typeface.NORMAL)
        indicatorProcessing.setBackgroundColor(if (tab == "processing") primary else Color.TRANSPARENT)
        
        tvTabCompleted.setTextColor(if (tab == "completed") primary else gray)
        tvTabCompleted.setTypeface(null, if (tab == "completed") Typeface.BOLD else Typeface.NORMAL)
        indicatorCompleted.setBackgroundColor(if (tab == "completed") primary else Color.TRANSPARENT)

        tvTabCancelled.setTextColor(if (tab == "cancelled") primary else gray)
        tvTabCancelled.setTypeface(null, if (tab == "cancelled") Typeface.BOLD else Typeface.NORMAL)
        indicatorCancelled.setBackgroundColor(if (tab == "cancelled") primary else Color.TRANSPARENT)
    }

    private fun applyFilter() {
        val filtered = when (currentTab) {
            "completed" -> allOrders.filter { it.status.contains("thanh toán", true) || it.status.contains("hoàn thành", true) }
            "cancelled" -> allOrders.filter { it.status.contains("hủy", true) || it.status.contains("từ chối", true) }
            else -> allOrders.filter { !it.status.contains("thanh toán", true) && !it.status.contains("hủy", true) && !it.status.contains("hoàn thành", true) }
        }

        if (filtered.isEmpty()) {
            tvNoOrders.visibility = View.VISIBLE
            rvOrders.visibility = View.GONE
        } else {
            tvNoOrders.visibility = View.GONE
            rvOrders.visibility = View.VISIBLE
            adapter.updateList(filtered)
        }
    }

    private fun setupBottomNavigation() {
        findViewById<ImageView>(R.id.ivNavOrder)?.setColorFilter(Color.parseColor("#C47A3A"))
        findViewById<TextView>(R.id.tvNavOrder)?.apply {
            setTextColor(Color.parseColor("#C47A3A"))
            setTypeface(null, Typeface.BOLD)
        }
        findViewById<LinearLayout>(R.id.navHome)?.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        super.onDestroy()
        orderListener?.remove()
    }
}
