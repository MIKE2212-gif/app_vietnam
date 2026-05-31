package com.project_a.admin

import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayout
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.R
import com.project_a.imagefood.CloudinaryRepository
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class FoodManagementActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val cloudinaryRepo = CloudinaryRepository()

    private lateinit var rvFoodList: RecyclerView
    private lateinit var tabAll: TextView
    private lateinit var tabFood: TextView
    private lateinit var tabDrink: TextView
    private lateinit var etSearch: EditText

    private val allFoods = mutableListOf<FoodItem>()
    private lateinit var adapter: FoodAdminAdapter

    // ─── Lưu tab đang active để kết hợp với search
    private var currentTab = "all"

    private var onImagePicked: ((Uri) -> Unit)? = null
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { onImagePicked?.invoke(it) }
        }

    private val unitOptions = listOf("g", "ml", "kg", "l", "cái", "muỗng")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_food_management)

        rvFoodList = findViewById(R.id.rvFoodList)
        tabAll     = findViewById(R.id.tabAll)
        tabFood    = findViewById(R.id.tabFood)
        tabDrink   = findViewById(R.id.tabDrink)
        etSearch   = findViewById(R.id.etSearch)

        adapter = FoodAdminAdapter(
            foodList          = mutableListOf(),
            onToggleAvailable = { food, isAvailable -> updateAvailability(food.id, isAvailable) },
            onDelete          = { food -> confirmDelete(food) },
            onEdit            = { food -> showEditFoodDialog(food) }
        )
        rvFoodList.layoutManager = LinearLayoutManager(this)
        rvFoodList.adapter = adapter

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnAddFood).setOnClickListener { showAddFoodDialog() }

        tabAll.setOnClickListener   { filterFoods("all") }
        tabFood.setOnClickListener  { filterFoods("food") }
        tabDrink.setOnClickListener { filterFoods("drink") }

        // ── Search listener ─────────────────────────────────────────────
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { applyFilter() }
        })

        setActiveTab("all")
        loadFoods()
    }

    // ═══════════════════════════════════════════════════════════════════
    //  LOAD / FILTER / UPDATE
    // ═══════════════════════════════════════════════════════════════════

    private fun loadFoods() {
        db.collection("foodlist").get()
            .addOnSuccessListener { snapshot ->
                allFoods.clear()
                for (doc in snapshot.documents) {
                    allFoods.add(
                        FoodItem(
                            id           = doc.id,
                            food_name    = doc.getString("food_name") ?: "",
                            price        = doc.getLong("price") ?: 0L,
                            category_id  = doc.getString("category_id") ?: "",
                            imageUrl     = doc.getString("imageUrl") ?: "",
                            is_available = doc.getBoolean("is_available") ?: true
                        )
                    )
                }
                applyFilter()
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE", "Lỗi load: ${e.message}")
                Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun filterFoods(category: String) {
        currentTab = category
        setActiveTab(category)
        applyFilter()
    }

    /**
     * Áp dụng đồng thời filter tab + từ khóa search.
     * Mọi chỗ cập nhật danh sách đều gọi hàm này thay vì adapter.updateList trực tiếp.
     */
    private fun applyFilter() {
        val query = etSearch.text.toString().trim()
        val byTab = when (currentTab) {
            "food"  -> allFoods.filter { it.category_id == "food" }
            "drink" -> allFoods.filter { it.category_id == "drink" }
            else    -> allFoods.toList()
        }
        val result = if (query.isBlank()) byTab
        else byTab.filter { it.food_name.contains(query, ignoreCase = true) }
        adapter.updateList(result)
    }

    private fun setActiveTab(active: String) {
        val white    = 0xFFFFFFFF.toInt()
        val darkText = 0xFF3A2A1A.toInt()
        tabAll.setTextColor(if (active == "all")    white else darkText)
        tabFood.setTextColor(if (active == "food")  white else darkText)
        tabDrink.setTextColor(if (active == "drink") white else darkText)
        tabAll.setBackgroundResource(if (active == "all")    R.drawable.bg_btn_primary else R.drawable.bg_menu_item)
        tabFood.setBackgroundResource(if (active == "food")  R.drawable.bg_btn_primary else R.drawable.bg_menu_item)
        tabDrink.setBackgroundResource(if (active == "drink") R.drawable.bg_btn_primary else R.drawable.bg_menu_item)
    }

    private fun updateAvailability(foodId: String, isAvailable: Boolean) {
        db.collection("foodlist").document(foodId)
            .update("is_available", isAvailable)
            .addOnFailureListener {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show()
            }
    }

    private fun confirmDelete(food: FoodItem) {
        AlertDialog.Builder(this)
            .setTitle("Xóa món ăn")
            .setMessage("Bạn có chắc muốn xóa \"${food.food_name}\"?")
            .setPositiveButton("Xóa") { _, _ ->
                db.collection("foodlist").document(food.id).delete()
                    .addOnSuccessListener {
                        RecipeManager.deleteRecipe(
                            foodName  = food.food_name,
                            onSuccess = { Log.d("DELETE", "Đã xóa công thức của \"${food.food_name}\"") },
                            onError   = { e ->
                                Log.e("DELETE", "Xóa công thức thất bại: ${e.message}")
                                Toast.makeText(this@FoodManagementActivity, "Xóa công thức thất bại: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        )
                        allFoods.removeAll { it.id == food.id }
                        applyFilter()
                        Toast.makeText(this, "Đã xóa \"${food.food_name}\"", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Xóa thất bại!", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    // ═══════════════════════════════════════════════════════════════════
    //  DIALOG: THÊM MÓN ĂN MỚI
    // ═══════════════════════════════════════════════════════════════════

    private fun showAddFoodDialog() {
        val dialogView      = LayoutInflater.from(this).inflate(R.layout.dialog_add_food, null)
        val ivPreview       = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val btnPickImage    = dialogView.findViewById<Button>(R.id.btnPickImage)
        val etFoodName      = dialogView.findViewById<EditText>(R.id.etFoodName)
        val etPrice         = dialogView.findViewById<EditText>(R.id.etPrice)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinnerCategory)

        dialogView.findViewById<TextView>(R.id.tvDialogTitle).text = "Thêm món ăn"

        val categories = listOf("food" to "🍽️ Món ăn", "drink" to "🥤 Đồ uống")
        spinnerCategory.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, categories.map { it.second }
        )

        var pickedUri: Uri? = null
        onImagePicked = { uri -> pickedUri = uri; ivPreview.setImageURI(uri) }
        btnPickImage.setOnClickListener { pickImageLauncher.launch("image/*") }

        dialogView.findViewById<TextView>(R.id.tabRecipe).visibility = View.GONE
        dialogView.findViewById<View>(R.id.panelRecipe).visibility   = View.GONE

        val dialog = AlertDialog.Builder(this).setView(dialogView).setCancelable(true).create()

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener { dialog.dismiss() }

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener { btnSave ->
            val name       = etFoodName.text.toString().trim()
            val priceStr   = etPrice.text.toString().trim()
            val categoryId = categories[spinnerCategory.selectedItemPosition].first

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pickedUri == null) {
                Toast.makeText(this, "Vui lòng chọn ảnh!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price      = priceStr.toLongOrNull() ?: 0L
            val saveButton = btnSave as Button
            saveButton.isEnabled = false
            saveButton.text      = "Đang lưu..."

            lifecycleScope.launch {
                val imageUrl = cloudinaryRepo.uploadImage(pickedUri!!, this@FoodManagementActivity)
                if (imageUrl == null) {
                    runOnUiThread {
                        saveButton.isEnabled = true
                        saveButton.text      = "Lưu"
                        Toast.makeText(this@FoodManagementActivity, "Upload ảnh thất bại!", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val foodData = hashMapOf(
                    "food_name"    to name,
                    "price"        to price,
                    "category_id"  to categoryId,
                    "imageUrl"     to imageUrl,
                    "is_available" to true,
                    "created_at"   to FieldValue.serverTimestamp()
                )

                db.collection("foodlist").add(foodData)
                    .addOnSuccessListener { docRef ->
                        allFoods.add(
                            FoodItem(
                                id           = docRef.id,
                                food_name    = name,
                                price        = price,
                                category_id  = categoryId,
                                imageUrl     = imageUrl,
                                is_available = true
                            )
                        )
                        applyFilter()
                        Toast.makeText(this@FoodManagementActivity, "Thêm \"$name\" thành công!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                    .addOnFailureListener {
                        saveButton.isEnabled = true
                        saveButton.text      = "Lưu"
                        Toast.makeText(this@FoodManagementActivity, "Lưu thất bại!", Toast.LENGTH_SHORT).show()
                    }
            }
        }
        dialog.show()
    }

    // ═══════════════════════════════════════════════════════════════════
    //  DIALOG: SỬA MÓN ĂN + TAB CÔNG THỨC
    // ═══════════════════════════════════════════════════════════════════

    private fun showEditFoodDialog(food: FoodItem) {
        val dialogView      = LayoutInflater.from(this).inflate(R.layout.dialog_add_food, null)
        val tvTitle         = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val ivPreview       = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val btnPickImage    = dialogView.findViewById<Button>(R.id.btnPickImage)
        val etFoodName      = dialogView.findViewById<EditText>(R.id.etFoodName)
        val etPrice         = dialogView.findViewById<EditText>(R.id.etPrice)
        val spinnerCategory = dialogView.findViewById<Spinner>(R.id.spinnerCategory)

        val tabInfoBtn   = dialogView.findViewById<TextView>(R.id.tabInfo)
        val tabRecipeBtn = dialogView.findViewById<TextView>(R.id.tabRecipe)
        val panelInfo    = dialogView.findViewById<View>(R.id.panelInfo)
        val panelRecipe  = dialogView.findViewById<View>(R.id.panelRecipe)

        val rvRecipe             = dialogView.findViewById<RecyclerView>(R.id.rvRecipeIngredients)
        val tvEmptyRecipe        = dialogView.findViewById<TextView>(R.id.tvEmptyRecipe)
        val etSearchIngredient   = dialogView.findViewById<EditText>(R.id.etSearchIngredient)
        val flexChips            = dialogView.findViewById<FlexboxLayout>(R.id.flexStorageChips)
        val layoutAddForm        = dialogView.findViewById<View>(R.id.layoutAddIngredientForm)
        val tvSelectedName       = dialogView.findViewById<TextView>(R.id.tvSelectedIngredientName)
        val etIngredientQty      = dialogView.findViewById<EditText>(R.id.etIngredientQty)
        val spinnerUnit          = dialogView.findViewById<Spinner>(R.id.spinnerUnit)
        val btnCancelIngredient  = dialogView.findViewById<Button>(R.id.btnCancelIngredient)
        val btnConfirmIngredient = dialogView.findViewById<Button>(R.id.btnConfirmIngredient)
        val btnSaveRecipe        = dialogView.findViewById<Button>(R.id.btnSaveRecipe)

        // ── Fill dữ liệu ────────────────────────────────────────────────
        tvTitle.text = "Chỉnh sửa món ăn"
        etFoodName.setText(food.food_name)
        etPrice.setText(food.price.toString())

        val categories = listOf("food" to "🍽️ Món ăn", "drink" to "🥤 Đồ uống")
        spinnerCategory.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, categories.map { it.second }
        )
        val idx = categories.indexOfFirst { it.first == food.category_id }
        if (idx >= 0) spinnerCategory.setSelection(idx)

        if (food.imageUrl.isNotEmpty()) loadPreviewFromUrl(food.imageUrl, ivPreview)

        var pickedUri: Uri? = null
        onImagePicked = { uri -> pickedUri = uri; ivPreview.setImageURI(uri) }
        btnPickImage.setOnClickListener { pickImageLauncher.launch("image/*") }

        // ── Tab switching ────────────────────────────────────────────────
        fun activateTab(tab: String) {
            val white    = 0xFFFFFFFF.toInt()
            val darkText = 0xFF3A2A1A.toInt()
            if (tab == "info") {
                panelInfo.visibility   = View.VISIBLE
                panelRecipe.visibility = View.GONE
                tabInfoBtn.setBackgroundResource(R.drawable.bg_btn_primary); tabInfoBtn.setTextColor(white)
                tabRecipeBtn.setBackgroundResource(R.drawable.bg_menu_item); tabRecipeBtn.setTextColor(darkText)
            } else {
                panelInfo.visibility   = View.GONE
                panelRecipe.visibility = View.VISIBLE
                tabRecipeBtn.setBackgroundResource(R.drawable.bg_btn_primary); tabRecipeBtn.setTextColor(white)
                tabInfoBtn.setBackgroundResource(R.drawable.bg_menu_item); tabInfoBtn.setTextColor(darkText)
            }
        }
        tabInfoBtn.setOnClickListener   { activateTab("info") }
        tabRecipeBtn.setOnClickListener { activateTab("recipe") }
        activateTab("info")

        // ── Adapter công thức ────────────────────────────────────────────
        var recipeAdapter: RecipeIngredientAdapter? = null
        recipeAdapter = RecipeIngredientAdapter(
            onRemove = { removed ->
                for (i in 0 until flexChips.childCount) {
                    val chip = flexChips.getChildAt(i) as? TextView ?: continue
                    if (chip.text.toString() == removed.ingredient_name) { setChipState(chip, added = false); break }
                }
                recipeAdapter?.let { updateRecipeEmptyState(it, tvEmptyRecipe, rvRecipe) }
            }
        )
        rvRecipe.layoutManager = LinearLayoutManager(this)
        rvRecipe.adapter = recipeAdapter
        rvRecipe.isNestedScrollingEnabled = false

        spinnerUnit.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, unitOptions)

        // ── Load công thức ───────────────────────────────────────────────
        RecipeManager.loadRecipe(
            foodName  = food.food_name,
            onSuccess = { list ->
                recipeAdapter?.submitList(list)
                recipeAdapter?.let { updateRecipeEmptyState(it, tvEmptyRecipe, rvRecipe) }
                val addedNames = list.map { it.ingredient_name }.toSet()
                for (i in 0 until flexChips.childCount) {
                    val chip = flexChips.getChildAt(i) as? TextView ?: continue
                    if (addedNames.contains(chip.text.toString())) setChipState(chip, added = true)
                }
            },
            onError = { e ->
                Toast.makeText(this, "Lỗi load công thức: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        )

        // ── Load kho nguyên liệu ─────────────────────────────────────────
        var selectedStorage: StorageItem? = null
        RecipeManager.loadStorageItems(
            onSuccess = { items ->
                buildStorageChips(
                    items         = items,
                    flexChips     = flexChips,
                    recipeAdapter = recipeAdapter!!,
                    onChipClick   = { storageItem ->
                        selectedStorage = storageItem
                        tvSelectedName.text = "Nguyên liệu: ${storageItem.name_vi}"
                        val unitIdx = unitOptions.indexOf(storageItem.unit)
                        if (unitIdx >= 0) spinnerUnit.setSelection(unitIdx)
                        etIngredientQty.setText("")
                        layoutAddForm.visibility = View.VISIBLE
                        etIngredientQty.requestFocus()
                    }
                )
            },
            onError = { Toast.makeText(this, "Không load được kho nguyên liệu", Toast.LENGTH_SHORT).show() }
        )

        // ── Search chips ─────────────────────────────────────────────────
        etSearchIngredient.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()
                for (i in 0 until flexChips.childCount) {
                    val chip = flexChips.getChildAt(i) as? TextView ?: continue
                    chip.visibility = if (chip.text.toString().lowercase().contains(query)) View.VISIBLE else View.GONE
                }
            }
        })

        btnCancelIngredient.setOnClickListener { layoutAddForm.visibility = View.GONE; selectedStorage = null }

        btnConfirmIngredient.setOnClickListener {
            val storage = selectedStorage ?: return@setOnClickListener
            val qty = etIngredientQty.text.toString().trim().toDoubleOrNull()
            if (qty == null || qty <= 0) { etIngredientQty.error = "Nhập số lượng hợp lệ"; return@setOnClickListener }
            val unit = unitOptions[spinnerUnit.selectedItemPosition]
            recipeAdapter?.addItem(RecipeIngredient(food_name = food.food_name, ingredient_name = storage.name_vi, quantity = qty, unit = unit))
            for (i in 0 until flexChips.childCount) {
                val chip = flexChips.getChildAt(i) as? TextView ?: continue
                if (chip.text.toString() == storage.name_vi) { setChipState(chip, added = true); break }
            }
            layoutAddForm.visibility = View.GONE
            selectedStorage = null
            recipeAdapter?.let { updateRecipeEmptyState(it, tvEmptyRecipe, rvRecipe) }
        }

        btnSaveRecipe.setOnClickListener {
            btnSaveRecipe.isEnabled = false
            btnSaveRecipe.text      = "Đang lưu..."
            RecipeManager.saveRecipe(
                foodName    = food.food_name,
                ingredients = recipeAdapter?.getItems() ?: emptyList(),
                onSuccess   = { btnSaveRecipe.isEnabled = true; btnSaveRecipe.text = "Lưu công thức"; Toast.makeText(this, "Đã lưu công thức!", Toast.LENGTH_SHORT).show() },
                onError     = { e -> btnSaveRecipe.isEnabled = true; btnSaveRecipe.text = "Lưu công thức"; Toast.makeText(this, "Lỗi: ${e.message}", Toast.LENGTH_SHORT).show() }
            )
        }

        val dialog = AlertDialog.Builder(this).setView(dialogView).setCancelable(true).create()

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener { dialog.dismiss() }

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener { btnSave ->
            val name       = etFoodName.text.toString().trim()
            val priceStr   = etPrice.text.toString().trim()
            val categoryId = categories[spinnerCategory.selectedItemPosition].first

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price      = priceStr.toLongOrNull() ?: 0L
            val saveButton = btnSave as Button
            saveButton.isEnabled = false
            saveButton.text      = "Đang lưu..."

            lifecycleScope.launch {
                val imageUrl = if (pickedUri != null) {
                    cloudinaryRepo.uploadImage(pickedUri!!, this@FoodManagementActivity) ?: run {
                        runOnUiThread { saveButton.isEnabled = true; saveButton.text = "Lưu"; Toast.makeText(this@FoodManagementActivity, "Upload ảnh thất bại!", Toast.LENGTH_SHORT).show() }
                        return@launch
                    }
                } else food.imageUrl

                val updatedData = hashMapOf<String, Any>(
                    "food_name"   to name,
                    "price"       to price,
                    "category_id" to categoryId,
                    "imageUrl"    to imageUrl
                )

                db.collection("foodlist").document(food.id).update(updatedData)
                    .addOnSuccessListener {
                        val i = allFoods.indexOfFirst { it.id == food.id }
                        if (i >= 0) allFoods[i] = food.copy(food_name = name, price = price, category_id = categoryId, imageUrl = imageUrl)
                        applyFilter()
                        Toast.makeText(this@FoodManagementActivity, "Đã cập nhật \"$name\"!", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                    .addOnFailureListener {
                        saveButton.isEnabled = true
                        saveButton.text      = "Lưu"
                        Toast.makeText(this@FoodManagementActivity, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        dialog.show()
    }

    // ═══════════════════════════════════════════════════════════════════
    //  HELPER
    // ═══════════════════════════════════════════════════════════════════

    private fun buildStorageChips(
        items: List<StorageItem>,
        flexChips: FlexboxLayout,
        recipeAdapter: RecipeIngredientAdapter,
        onChipClick: (StorageItem) -> Unit
    ) {
        flexChips.removeAllViews()
        items.forEach { storage ->
            val chip = TextView(this).apply {
                text = storage.name_vi
                textSize = 12f
                setPadding(24, 10, 24, 10)
                val lp = FlexboxLayout.LayoutParams(FlexboxLayout.LayoutParams.WRAP_CONTENT, FlexboxLayout.LayoutParams.WRAP_CONTENT)
                lp.setMargins(0, 0, 16, 16)
                layoutParams = lp
                setChipState(this, added = false)
                setOnClickListener {
                    if (recipeAdapter.containsIngredient(storage.name_vi)) return@setOnClickListener
                    onChipClick(storage)
                }
            }
            flexChips.addView(chip)
        }
    }

    private fun setChipState(chip: TextView, added: Boolean) {
        if (added) {
            chip.alpha = 0.4f
            chip.setBackgroundResource(R.drawable.bg_menu_item)
            chip.setTextColor(0xFF9A7A5A.toInt())
            chip.isClickable = false
        } else {
            chip.alpha = 1f
            chip.setBackgroundResource(R.drawable.bg_btn_primary)
            chip.setTextColor(0xFFFFFFFF.toInt())
            chip.isClickable = true
        }
    }

    private fun updateRecipeEmptyState(adapter: RecipeIngredientAdapter, tvEmpty: TextView, rv: RecyclerView) {
        if (adapter.itemCount == 0) { tvEmpty.visibility = View.VISIBLE; rv.visibility = View.GONE }
        else { tvEmpty.visibility = View.GONE; rv.visibility = View.VISIBLE }
    }

    private fun loadPreviewFromUrl(url: String, imageView: ImageView) {
        Executors.newSingleThreadExecutor().execute {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000; conn.readTimeout = 8000; conn.doInput = true; conn.connect()
                val bitmap = BitmapFactory.decodeStream(conn.inputStream)
                Handler(Looper.getMainLooper()).post {
                    if (bitmap != null) { imageView.setImageBitmap(bitmap); imageView.scaleType = ImageView.ScaleType.CENTER_CROP }
                }
            } catch (e: Exception) { Log.e("PREVIEW", "Lỗi load preview: ${e.message}") }
        }
    }
}