package com.project_a.admin

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.project_a.R

class StorageActivity : AppCompatActivity() {

    // ── Firestore ──────────────────────────────────────────────
    private val db = FirebaseFirestore.getInstance()
    private var ingredientListener: ListenerRegistration? = null
    private var notifListener:      ListenerRegistration? = null

    // ── State ──────────────────────────────────────────────────
    private val allIngredients   = mutableListOf<Ingredient>()
    private val allNotifications = mutableListOf<StorageNotification>()

    // ── Views (activity_storage.xml) ──────────────────────────
    private lateinit var btnBack:           ImageButton
    private lateinit var btnNotification:   ImageButton
    private lateinit var tvBadge:           TextView
    private lateinit var etSearch:          EditText
    private lateinit var spinnerFilter:     Spinner
    private lateinit var tvTotalCount:      TextView
    private lateinit var tvLowCount:        TextView
    private lateinit var btnAddIngredient:  Button
    private lateinit var tvEmpty:           TextView
    private lateinit var rvIngredients:     RecyclerView

    // ── Adapter ────────────────────────────────────────────────
    private lateinit var ingredientAdapter: IngredientAdapter

    // ──────────────────────────────────────────────────────────
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_storage)

        bindViews()
        setupRecyclerView()
        setupSearch()
        setupFilterSpinner()
        setupClickListeners()
        listenIngredients()
        listenNotifications()
    }

    // ── Bind views ─────────────────────────────────────────────
    private fun bindViews() {
        btnBack          = findViewById(R.id.btnBack)
        btnNotification  = findViewById(R.id.btnNotification)
        tvBadge          = findViewById(R.id.tvBadge)
        etSearch         = findViewById(R.id.etSearch)
        spinnerFilter    = findViewById(R.id.spinnerFilter)
        tvTotalCount     = findViewById(R.id.tvTotalCount)
        tvLowCount       = findViewById(R.id.tvLowCount)
        btnAddIngredient = findViewById(R.id.btnAddIngredient)
        tvEmpty          = findViewById(R.id.tvEmpty)
        rvIngredients    = findViewById(R.id.rvIngredients)
    }

    // ── RecyclerView ───────────────────────────────────────────
    private fun setupRecyclerView() {
        ingredientAdapter = IngredientAdapter(
            onEdit    = { showIngredientDialog(it) },
            onDelete  = { confirmDelete(it) },
            onConfirm = { confirmRestockItem(it) }
        )
        rvIngredients.layoutManager = LinearLayoutManager(this)
        rvIngredients.adapter       = ingredientAdapter
    }

    // ── Search ─────────────────────────────────────────────────
    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = applyFilter()
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) = Unit
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int)     = Unit
        })
    }

    // ── Filter spinner ─────────────────────────────────────────
    private fun setupFilterSpinner() {
        val labels = listOf("Tất cả", "Đủ dùng", "Sắp hết", "Hết gấp", "Đã xác nhận")
        spinnerFilter.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            labels
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) { applyFilter() }
            override fun onNothingSelected(p: AdapterView<*>?) = Unit
        }
    }

    private fun currentFilterKey(): String {
        val keys = listOf("all", "ok", "low", "critical", "confirmed")
        return keys.getOrElse(spinnerFilter.selectedItemPosition) { "all" }
    }

    // ── Filter + search ────────────────────────────────────────
    private fun applyFilter() {
        val query     = etSearch.text.toString().trim().lowercase()
        val filterKey = currentFilterKey()

        val filtered = allIngredients.filter { item ->
            val matchSearch = query.isEmpty() ||
                    item.nameVi.lowercase().contains(query) ||
                    item.nameEn.lowercase().contains(query) ||
                    item.category.lowercase().contains(query) ||
                    statusLabel(item.status).contains(query)

            val matchFilter = when (filterKey) {
                "ok"        -> item.status == StockStatus.OK
                "low"       -> item.status == StockStatus.LOW
                "critical"  -> item.status == StockStatus.CRITICAL
                "confirmed" -> item.status == StockStatus.CONFIRMED
                else        -> true
            }
            matchSearch && matchFilter
        }

        tvEmpty.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        ingredientAdapter.submitList(filtered.toList())
        updateStats()
    }

    private fun statusLabel(s: StockStatus) = when (s) {
        StockStatus.OK        -> "đủ dùng"
        StockStatus.LOW       -> "sắp hết"
        StockStatus.CRITICAL  -> "hết gấp"
        StockStatus.CONFIRMED -> "đã xác nhận"
    }

    private fun updateStats() {
        tvTotalCount.text = allIngredients.size.toString()
        tvLowCount.text   = allIngredients.count {
            it.status == StockStatus.LOW || it.status == StockStatus.CRITICAL
        }.toString()
    }

    // ── Clicks ─────────────────────────────────────────────────
    private fun setupClickListeners() {
        btnBack.setOnClickListener          { finish() }
        btnAddIngredient.setOnClickListener { showIngredientDialog(null) }
        btnNotification.setOnClickListener  { showNotificationSheet() }
    }

    // ── Firestore: nguyên liệu ─────────────────────────────────
    private fun listenIngredients() {
        ingredientListener = db.collection("Storage")
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                allIngredients.clear()
                for (doc in snap.documents) {
                    allIngredients.add(
                        Ingredient(
                            id               = doc.id,
                            nameVi           = doc.getString("name_vi") ?: "",
                            nameEn           = doc.getString("name_en") ?: "",
                            category         = doc.getString("category") ?: "",
                            stockQty         = doc.getLong("stock_quantity")?.toDouble()
                                ?: doc.getDouble("stock_quantity") ?: 0.0,
                            minQty           = doc.getLong("minimum_quantity")?.toDouble()
                                ?: doc.getDouble("minimum_quantity") ?: 0.0,
                            unit             = doc.getString("unit") ?: "g",
                            confirmedByAdmin = doc.getBoolean("confirmedByAdmin") ?: false
                        )
                    )
                }
                applyFilter()
            }
    }

    // ── Firestore: thông báo ───────────────────────────────────
    private fun listenNotifications() {
        notifListener = db.collection("notification")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                allNotifications.clear()
                var unread = 0
                for (doc in snap.documents) {
                    val typeStr = doc.getString("type") ?: "warn"
                    val type = when (typeStr.lowercase()) {
                        "chef"  -> NotifType.CHEF
                        "order" -> NotifType.ORDER
                        else    -> NotifType.WARN
                    }
                    val isRead = doc.getBoolean("isRead") ?: false
                    if (!isRead) unread++
                    allNotifications.add(StorageNotification(
                        id                 = doc.id,
                        type               = type,
                        title              = doc.getString("title") ?: "",
                        body               = doc.getString("content") ?: "",
                        timeLabel          = formatTimestamp(doc.getTimestamp("createdAt")),
                        isRead             = isRead,
                        targetIngredientId = doc.getString("targetValue")
                            ?.takeIf { doc.getString("targetType") == "ingredient" }
                    ))
                }
                updateBadge(unread)
            }
    }

    private fun updateBadge(count: Int) {
        tvBadge.text       = count.toString()
        tvBadge.visibility = if (count > 0) View.VISIBLE else View.GONE
    }

    private fun formatTimestamp(ts: Timestamp?): String {
        if (ts == null) return ""
        val diff  = System.currentTimeMillis() - ts.toDate().time
        val mins  = diff / 60_000
        val hours = mins / 60
        val days  = hours / 24
        return when {
            mins  < 1   -> "Vừa xong"
            mins  < 60  -> "$mins phút trước"
            hours < 24  -> "$hours giờ trước"
            days == 1L  -> "Hôm qua"
            else        -> "$days ngày trước"
        }
    }

    // ── Dialog thêm / sửa nguyên liệu ─────────────────────────
    private fun showIngredientDialog(existing: Ingredient?) {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_ingredient, null)

        val tvTitle         = view.findViewById<TextView>(R.id.tvDialogTitle)
        val etName          = view.findViewById<EditText>(R.id.etName)
        val etNameEn        = view.findViewById<EditText>(R.id.etNameEn)
        val etQty           = view.findViewById<EditText>(R.id.etQty)
        val etMin           = view.findViewById<EditText>(R.id.etMin)
        val spinnerUnit     = view.findViewById<Spinner>(R.id.spinnerUnit)
        val spinnerCategory = view.findViewById<Spinner>(R.id.spinnerCategory)
        val btnSave         = view.findViewById<Button>(R.id.btnDialogSave)
        val btnCancel       = view.findViewById<Button>(R.id.btnDialogCancel)
        val btnDelete       = view.findViewById<Button>(R.id.btnDialogDelete)

        // Units
        val units = listOf("g", "kg", "ml", "lít", "hộp", "chai", "bó", "quả")
        spinnerUnit.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, units
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        // Categories
        val categories = listOf("Food", "Drink", "Spice", "Other")
        spinnerCategory.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, categories
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        if (existing != null) {
            tvTitle.text = "Sửa nguyên liệu"
            etName.setText(existing.nameVi)
            etNameEn.setText(existing.nameEn)
            etQty.setText(existing.stockQty.toString())
            etMin.setText(existing.minQty.toString())
            spinnerUnit.setSelection(units.indexOf(existing.unit).coerceAtLeast(0))
            spinnerCategory.setSelection(categories.indexOf(existing.category).coerceAtLeast(0))
            btnDelete.visibility = View.VISIBLE
            btnDelete.setOnClickListener { dialog.dismiss(); confirmDelete(existing) }
        } else {
            tvTitle.text         = "Thêm nguyên liệu"
            btnDelete.visibility = View.GONE
        }

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val nameVi   = etName.text.toString().trim()
            val nameEn   = etNameEn.text.toString().trim()
            val qty      = etQty.text.toString().toDoubleOrNull() ?: 0.0
            val min      = etMin.text.toString().toDoubleOrNull() ?: 0.0
            val unit     = spinnerUnit.selectedItem?.toString() ?: "g"
            val category = spinnerCategory.selectedItem?.toString() ?: "Food"

            if (nameVi.isEmpty()) { etName.error = "Nhập tên tiếng Việt"; return@setOnClickListener }

            val data: Map<String, Any> = mapOf(
                "name_vi"          to nameVi,
                "name_en"          to nameEn,
                "category"         to category,
                "stock_quantity"   to qty,
                "minimum_quantity" to min,
                "unit"             to unit,
                "confirmedByAdmin" to false
            )

            if (existing != null) db.collection("Storage").document(existing.id).update(data)
            else                  db.collection("Storage").add(data)
            dialog.dismiss()
        }

        dialog.show()
    }

    // ── Xóa ───────────────────────────────────────────────────
    private fun confirmDelete(item: Ingredient) {
        AlertDialog.Builder(this)
            .setTitle("Xóa nguyên liệu")
            .setMessage("Bạn có chắc muốn xóa \"${item.nameVi}\" không?")
            .setPositiveButton("Xóa") { _, _ -> db.collection("Storage").document(item.id).delete() }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // ── Xác nhận bổ sung (chuyển xanh) ────────────────────────
    private fun confirmRestockItem(item: Ingredient) {
        db.collection("Storage").document(item.id).update("confirmedByAdmin", true)
    }

    // ── Bottom sheet thông báo ─────────────────────────────────
    private fun showNotificationSheet() {
        val bsDialog = BottomSheetDialog(this)
        val bsView   = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_notifications, null)
        bsDialog.setContentView(bsView)

        val rvNotif   = bsView.findViewById<RecyclerView>(R.id.rvNotifications)
        val tabAll    = bsView.findViewById<TextView>(R.id.tabAll)
        val tabChef   = bsView.findViewById<TextView>(R.id.tabChef)
        val tabOrder  = bsView.findViewById<TextView>(R.id.tabOrder)
        val tabWarn   = bsView.findViewById<TextView>(R.id.tabWarn)
        val tvMarkAll = bsView.findViewById<TextView>(R.id.tvMarkAllRead)
        val btnClose  = bsView.findViewById<ImageButton>(R.id.btnCloseNotif)

        val notifAdapter = NotificationAdapter { ingredientId: String, btn: Button ->
            db.collection("Storage").document(ingredientId).update("confirmedByAdmin", true)
            btn.text               = "✓ Đã bổ sung"
            btn.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#C0DD97"))
            btn.setTextColor(Color.parseColor("#27500A"))
            btn.isEnabled          = false
        }
        rvNotif.layoutManager = LinearLayoutManager(this)
        rvNotif.adapter       = notifAdapter

        val allTabViews = listOf(tabAll, tabChef, tabOrder, tabWarn)
        val allTabKeys  = listOf("all",  "chef",  "order",  "warn")

        fun selectTab(key: String) {
            allTabViews.forEachIndexed { i, tv ->
                if (allTabKeys[i] == key) {
                    tv.setBackgroundResource(R.drawable.bg_tab_active)
                    tv.setTextColor(Color.parseColor("#F5EFE6"))
                } else {
                    tv.setBackgroundResource(R.drawable.bg_tab_inactive)
                    tv.setTextColor(Color.parseColor("#7A5230"))
                }
            }
            val list = if (key == "all") allNotifications.toList()
            else allNotifications.filter { it.type.name.lowercase() == key }
            notifAdapter.submitList(list)
        }

        tabAll.setOnClickListener   { selectTab("all") }
        tabChef.setOnClickListener  { selectTab("chef") }
        tabOrder.setOnClickListener { selectTab("order") }
        tabWarn.setOnClickListener  { selectTab("warn") }

        tvMarkAll.setOnClickListener {
            allNotifications.filter { !it.isRead }.forEach { n ->
                db.collection("notification").document(n.id).update("isRead", true)
            }
        }

        btnClose.setOnClickListener { bsDialog.dismiss() }

        selectTab("all")
        bsDialog.show()
    }

    // ──────────────────────────────────────────────────────────
    override fun onDestroy() {
        super.onDestroy()
        ingredientListener?.remove()
        notifListener?.remove()
    }
}