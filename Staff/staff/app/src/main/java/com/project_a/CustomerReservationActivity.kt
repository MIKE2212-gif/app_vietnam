package com.project_a

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.models.CartManager
import com.project_a.models.Reservation
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CustomerReservationActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private lateinit var rvReservations: RecyclerView
    private lateinit var tvNoReservations: TextView
    private lateinit var btnNewReservation: Button
    private lateinit var adapter: CustomerReservationAdapter

    private val allReservations = mutableListOf<Reservation>()
    private var customerName: String = "Khách hàng"
    private var customerPhone: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_reservation)

        rvReservations = findViewById(R.id.rvReservations)
        tvNoReservations = findViewById(R.id.tvNoReservations)
        btnNewReservation = findViewById(R.id.btnNewReservation)

        // Setup RecyclerView
        adapter = CustomerReservationAdapter(mutableListOf())
        rvReservations.layoutManager = LinearLayoutManager(this)
        rvReservations.adapter = adapter

        // Setup back button
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Setup new reservation button
        btnNewReservation.setOnClickListener {
            showMakeReservationDialog()
        }

        loadCustomerProfile()
        setupBottomNavigation()
        loadReservations()
    }

    override fun onResume() {
        super.onResume()
        updateCartBadge()
        loadReservations()
    }

    private fun loadCustomerProfile() {
        val user = auth.currentUser
        if (user != null) {
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        customerName = doc.getString("user_name") ?: "Khách hàng"
                        customerPhone = doc.getString("user_phone") ?: ""
                    }
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                }
        }
    }

    private fun loadReservations() {
        val user = auth.currentUser
        if (user == null) {
            tvNoReservations.visibility = View.VISIBLE
            tvNoReservations.text = "Vui lòng đăng nhập để xem đặt bàn"
            rvReservations.visibility = View.GONE
            return
        }

        db.collection("reservations")
            .whereEqualTo("user_id", user.uid)
            .orderBy("reservation_date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                allReservations.clear()
                for (doc in snapshot.documents) {
                    try {
                        allReservations.add(
                            Reservation(
                                id = doc.id,
                                userId = doc.getString("user_id") ?: "",
                                userName = doc.getString("user_name") ?: "",
                                userEmail = doc.getString("user_email") ?: "",
                                userPhone = doc.getString("user_phone") ?: "",
                                reservationDate = doc.getString("reservation_date") ?: "",
                                reservationTime = doc.getString("reservation_time") ?: "",
                                numberOfGuests = doc.getLong("number_of_guests")?.toInt() ?: 1,
                                table = doc.getString("table") ?: "",
                                notes = doc.getString("notes") ?: "",
                                status = doc.getString("status") ?: "Chờ duyệt",
                                createdAt = doc.getString("created_at") ?: "",
                                updatedAt = doc.getString("updated_at") ?: ""
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                updateReservationUI()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi tải đặt bàn: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateReservationUI() {
        if (allReservations.isEmpty()) {
            tvNoReservations.visibility = View.VISIBLE
            rvReservations.visibility = View.GONE
        } else {
            tvNoReservations.visibility = View.GONE
            rvReservations.visibility = View.VISIBLE
            adapter.updateList(allReservations)
        }
    }

    private fun showMakeReservationDialog() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt bàn", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = android.app.AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.dialog_make_reservation, null)
        dialog.setView(view)

        val etDate = view.findViewById<EditText>(R.id.etReservationDate)
        val etTime = view.findViewById<EditText>(R.id.etReservationTime)
        val etGuests = view.findViewById<EditText>(R.id.etNumberOfGuests)
        val etNotes = view.findViewById<EditText>(R.id.etReservationNotes)
        val btnCancel = view.findViewById<Button>(R.id.btnCancelReservation)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitReservation)

        // Set default values
        val today = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
        etDate.setText(dateFormat.format(today.time))
        etGuests.setText("2")

        // Date picker
        etDate.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    etDate.setText(dateFormat.format(selectedDate.time))
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.minDate = today.timeInMillis
            datePickerDialog.show()
        }

        // Time picker
        etTime.setOnClickListener {
            val timePickerDialog = TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    etTime.setText(String.format("%02d:%02d", hourOfDay, minute))
                },
                today.get(Calendar.HOUR_OF_DAY),
                today.get(Calendar.MINUTE),
                true
            )
            timePickerDialog.show()
        }

        val alertDialog = dialog.create()

        btnCancel.setOnClickListener {
            alertDialog.dismiss()
        }

        btnSubmit.setOnClickListener {
            val date = etDate.text.toString().trim()
            val time = etTime.text.toString().trim()
            val guests = etGuests.text.toString().trim()
            val notes = etNotes.text.toString().trim()

            if (date.isEmpty() || time.isEmpty() || guests.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val guestCount = guests.toIntOrNull() ?: 1
            if (guestCount < 1 || guestCount > 20) {
                Toast.makeText(this, "Số khách phải từ 1 đến 20", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            placeReservation(date, time, guestCount, notes)
            alertDialog.dismiss()
        }

        alertDialog.show()
    }

    private fun placeReservation(date: String, time: String, guests: Int, notes: String) {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
            return
        }

        val now = Calendar.getInstance()
        val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

        val reservationData = hashMapOf(
            "user_id" to user.uid,
            "user_name" to customerName,
            "user_email" to (user.email ?: ""),
            "user_phone" to customerPhone,
            "reservation_date" to date,
            "reservation_time" to time,
            "number_of_guests" to guests,
            "table" to "",
            "notes" to notes,
            "status" to "Chờ duyệt",
            "created_at" to timeFormat.format(now.time),
            "updated_at" to timeFormat.format(now.time)
        )

        db.collection("reservations")
            .add(reservationData)
            .addOnSuccessListener {
                Toast.makeText(this, "Đặt bàn thành công! Vui lòng chờ xác nhận từ nhà hàng", Toast.LENGTH_LONG).show()
                loadReservations()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Đặt bàn thất bại: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
    }

    private fun setupBottomNavigation() {
        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navMenu = findViewById<LinearLayout>(R.id.navMenu)
        val navCart = findViewById<LinearLayout>(R.id.navCart)
        val navOrder = findViewById<LinearLayout>(R.id.navOrder)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)

        // Highlight Reservation tab (temporarily use Order tab space)
        val ivNavOrder = findViewById<ImageView>(R.id.ivNavOrder)
        val tvNavOrder = findViewById<TextView>(R.id.tvNavOrder)
        ivNavOrder?.setColorFilter(Color.parseColor("#C47A3A"))
        tvNavOrder?.setTextColor(Color.parseColor("#C47A3A"))
        tvNavOrder?.setTypeface(null, Typeface.BOLD)

        navHome?.setOnClickListener {
            val intent = Intent(this, CustomerHomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navMenu?.setOnClickListener {
            val intent = Intent(this, CustomerMenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navCart?.setOnClickListener {
            val intent = Intent(this, CustomerCartActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navOrder?.setOnClickListener {
            val intent = Intent(this, CustomerOrderActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }

        navProfile?.setOnClickListener {
            val intent = Intent(this, CustomerProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            startActivity(intent)
        }
    }

    private fun updateCartBadge() {
        val count = CartManager.getItems().sumOf { it.quantity }
        val tvBadge = findViewById<TextView>(R.id.tvCartBadge)
        if (count > 0) {
            tvBadge.visibility = TextView.VISIBLE
            tvBadge.text = count.toString()
        } else {
            tvBadge.visibility = TextView.GONE
        }
    }
}
