package com.project_a

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.project_a.admin.FoodItem
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class CustomerChatBotActivity : AppCompatActivity() {

    private lateinit var rvChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: CardView
    private lateinit var btnBack: android.widget.ImageView
    private lateinit var layoutQuickReplies: LinearLayout

    private lateinit var adapter: ChatMessageAdapter
    private val messages = mutableListOf<ChatMessage>()
    private val db = FirebaseFirestore.getInstance()

    // Dữ liệu thực đơn từ Firestore
    private val foodList = mutableListOf<FoodItem>()
    private var isBotTyping = false

    // Danh sách gợi ý câu hỏi nhanh
    private val quickReplies = listOf(
        "🏠 Giới thiệu quán",
        "🍜 Xem thực đơn",
        "🍽️ Món ngon nhất",
        "💰 Giá cả",
        "📍 Địa chỉ",
        "⏰ Giờ mở cửa",
        "📞 Liên hệ",
        "🪑 Đặt bàn"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_chatbot)

        // Ánh xạ view
        rvChat = findViewById(R.id.rvChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)
        btnBack = findViewById(R.id.btnBack)
        layoutQuickReplies = findViewById(R.id.layoutQuickReplies)

        // Setup RecyclerView
        adapter = ChatMessageAdapter(messages)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvChat.layoutManager = layoutManager
        rvChat.adapter = adapter

        // Nút back
        btnBack.setOnClickListener { finish() }

        // Nút gửi
        btnSend.setOnClickListener { sendUserMessage() }

        // Gửi khi nhấn Enter
        etMessage.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER)) {
                sendUserMessage()
                true
            } else false
        }

        // Setup Quick Replies
        setupQuickReplies()

        // Load thực đơn từ Firestore
        loadFoodData()

        // Tin nhắn chào mừng
        Handler(Looper.getMainLooper()).postDelayed({
            addBotMessage(
                "Xin chào! 👋 Tôi là Bot Nhà Việt – trợ lý ảo của Quán Nhà Việt.\n\n" +
                "Tôi có thể giúp bạn:\n" +
                "• Tìm hiểu về nhà hàng 🏠\n" +
                "• Xem thực đơn & giá cả 🍜\n" +
                "• Hướng dẫn đặt bàn 🪑\n" +
                "• Giải đáp mọi thắc mắc ❓\n\n" +
                "Bạn cần hỗ trợ gì không?"
            )
        }, 400)
    }

    private fun setupQuickReplies() {
        layoutQuickReplies.removeAllViews()
        quickReplies.forEach { reply ->
            val chip = TextView(this).apply {
                text = reply
                setTextColor(android.graphics.Color.parseColor("#C47A3A"))
                textSize = 13f
                setPadding(24, 12, 24, 12)
                setBackgroundResource(R.drawable.bg_quick_reply_chip)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(8, 0, 8, 0)
                layoutParams = params
                setOnClickListener {
                    etMessage.setText(reply)
                    sendUserMessage()
                }
            }
            layoutQuickReplies.addView(chip)
        }
    }

    private fun loadFoodData() {
        db.collection("foodlist")
            .whereEqualTo("is_available", true)
            .get()
            .addOnSuccessListener { snapshot ->
                foodList.clear()
                for (doc in snapshot.documents) {
                    try {
                        foodList.add(
                            FoodItem(
                                id = doc.id,
                                food_name = doc.getString("food_name") ?: "",
                                price = doc.getLong("price") ?: 0L,
                                category_id = doc.getString("category_id") ?: "",
                                imageUrl = doc.getString("imageUrl") ?: "",
                                is_available = doc.getBoolean("is_available") ?: true
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
    }

    private fun sendUserMessage() {
        val text = etMessage.text.toString().trim()
        if (text.isEmpty() || isBotTyping) return

        // Xóa emoji prefix nếu là quick reply
        val cleanText = text.replaceFirst(Regex("^[\\p{So}\\p{Sk}]+ "), "")

        addUserMessage(text)
        etMessage.setText("")

        // Giả lập bot đang gõ
        isBotTyping = true
        val delay = (800..1500).random().toLong()
        Handler(Looper.getMainLooper()).postDelayed({
            isBotTyping = false
            val response = generateBotResponse(cleanText.lowercase())
            addBotMessage(response)
        }, delay)
    }

    private fun generateBotResponse(input: String): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))

        return when {
            // ---- Chào hỏi ----
            containsAny(input, "xin chào", "hello", "hi", "chào", "alo") ->
                "Xin chào bạn! 😊 Rất vui được gặp bạn tại Quán Nhà Việt.\nBạn muốn biết thêm điều gì? Tôi luôn sẵn sàng hỗ trợ bạn nhé! 🌟"

            // ---- Giới thiệu quán ----
            containsAny(input, "giới thiệu", "quán", "nhà hàng", "về quán", "thông tin") ->
                "🏠 **Quán Nhà Việt** – Hương vị thuần Việt, trải nghiệm đậm đà!\n\n" +
                "• Chuyên các món ăn truyền thống Việt Nam\n" +
                "• Không gian ấm cúng, thoáng mát\n" +
                "• Phục vụ từ 07:00 – 22:00 mỗi ngày\n" +
                "• Đội ngũ phục vụ nhiệt tình, chu đáo\n\n" +
                "Hãy để chúng tôi mang đến cho bạn trải nghiệm ẩm thực tuyệt vời nhất! 🍜"

            // ---- Thực đơn ----
            containsAny(input, "thực đơn", "menu", "có món gì", "món ăn") -> {
                if (foodList.isEmpty()) {
                    "📋 Thực đơn của chúng tôi rất phong phú! Bạn vui lòng vào mục **Menu** để xem đầy đủ nhé.\n\nHoặc bạn có thể hỏi tôi về:\n• 🍽️ Món ăn (cơm, phở, bún,...)\n• 🥤 Đồ uống (trà, nước ép,...)"
                } else {
                    val foods = foodList.filter { it.category_id.equals("food", true) }.take(5)
                    val drinks = foodList.filter { it.category_id.equals("drink", true) }.take(3)
                    val sb = StringBuilder("📋 **Thực đơn nổi bật:**\n\n")
                    if (foods.isNotEmpty()) {
                        sb.append("🍽️ **Món ăn:**\n")
                        foods.forEach { sb.append("• ${it.food_name} – ${formatter.format(it.price)}\n") }
                    }
                    if (drinks.isNotEmpty()) {
                        sb.append("\n🥤 **Đồ uống:**\n")
                        drinks.forEach { sb.append("• ${it.food_name} – ${formatter.format(it.price)}\n") }
                    }
                    sb.append("\nXem đầy đủ tại tab **Menu** nhé! 😊")
                    sb.toString()
                }
            }

            // ---- Món ngon nhất ----
            containsAny(input, "món ngon", "ngon nhất", "đặc sản", "nên ăn gì", "gợi ý") -> {
                if (foodList.isNotEmpty()) {
                    val topFoods = foodList.shuffled().take(3)
                    val sb = StringBuilder("⭐ **Gợi ý món ngon hôm nay:**\n\n")
                    topFoods.forEach { sb.append("✅ ${it.food_name} – ${formatter.format(it.price)}\n") }
                    sb.append("\nMón nào cũng ngon và được khách hàng yêu thích! 🌟")
                    sb.toString()
                } else {
                    "⭐ Quán có rất nhiều món ngon! Bạn hãy vào tab **Menu** để khám phá nhé.\nĐội ngũ bếp của chúng tôi luôn chuẩn bị những món ăn tươi ngon nhất! 👨‍🍳"
                }
            }

            // ---- Giá cả ----
            containsAny(input, "giá", "tiền", "bao nhiêu", "chi phí", "đắt", "rẻ") -> {
                if (foodList.isNotEmpty()) {
                    val minPrice = foodList.minOfOrNull { it.price } ?: 0
                    val maxPrice = foodList.maxOfOrNull { it.price } ?: 0
                    "💰 **Giá cả tại Quán Nhà Việt:**\n\n" +
                    "• Giá từ: ${formatter.format(minPrice)}\n" +
                    "• Giá cao nhất: ${formatter.format(maxPrice)}\n\n" +
                    "Chúng tôi cam kết giá cả hợp lý, xứng đáng với chất lượng!\nXem chi tiết giá tại tab **Menu** nhé 😊"
                } else {
                    "💰 Giá cả tại Quán Nhà Việt rất hợp lý và phải chăng!\nBạn vào tab **Menu** để xem giá chi tiết từng món nhé 😊"
                }
            }

            // ---- Địa chỉ ----
            containsAny(input, "địa chỉ", "ở đâu", "chỗ nào", "tìm đường", "đường đi", "vị trí") ->
                "📍 **Địa chỉ Quán Nhà Việt:**\n\n" +
                "123 Đường số 4, Phường Linh Chiểu,\nQuận Thủ Đức, TP. Hồ Chí Minh\n\n" +
                "🗺️ Dễ tìm, gần trường Đại học Nông Lâm\n" +
                "🅿️ Có bãi đỗ xe rộng rãi\n\n" +
                "Bạn cần hướng dẫn đường đi không? 🚗"

            // ---- Giờ mở cửa ----
            containsAny(input, "giờ", "mở cửa", "đóng cửa", "hoạt động", "buổi", "sáng", "tối") ->
                "⏰ **Giờ hoạt động:**\n\n" +
                "• 🌅 Sáng: 07:00 – 11:00\n" +
                "• 🌞 Trưa: 11:00 – 14:00\n" +
                "• 🌆 Chiều – Tối: 17:00 – 22:00\n\n" +
                "Mở cửa **7 ngày/tuần**, kể cả cuối tuần và lễ Tết!\n" +
                "Bạn có thể đến bất cứ lúc nào trong khung giờ trên 😊"

            // ---- Liên hệ ----
            containsAny(input, "liên hệ", "số điện thoại", "hotline", "gọi", "điện thoại", "phone") ->
                "📞 **Thông tin liên hệ:**\n\n" +
                "• Hotline: **0987 654 321**\n" +
                "• Email: quannhaviet@gmail.com\n" +
                "• Facebook: /QuanNhaViet\n\n" +
                "Gọi ngay để được tư vấn và đặt bàn!\nChúng tôi luôn sẵn sàng phục vụ 24/7 📱"

            // ---- Đặt bàn ----
            containsAny(input, "đặt bàn", "book", "reservation", "đặt trước", "chỗ ngồi") ->
                "🪑 **Hướng dẫn đặt bàn:**\n\n" +
                "1️⃣ Vào tab **Trang chủ** → nhấn **Chọn bàn**\n" +
                "2️⃣ Chọn tầng và bàn phù hợp\n" +
                "3️⃣ Gửi yêu cầu – nhân viên sẽ xác nhận\n\n" +
                "⚡ Xác nhận trong vài phút!\n" +
                "📌 Bạn cũng có thể gọi **0987 654 321** để đặt bàn trực tiếp 😊"

            // ---- Thanh toán ----
            containsAny(input, "thanh toán", "trả tiền", "payment", "qr", "chuyển khoản", "tiền mặt") ->
                "💳 **Các hình thức thanh toán:**\n\n" +
                "• 💵 Tiền mặt\n" +
                "• 📱 Chuyển khoản QR (MB Bank)\n\n" +
                "Sau khi dùng xong, nhấn **Thanh toán** ở trang chủ.\nNhân viên sẽ đến phục vụ ngay! 😊"

            // ---- Khuyến mãi ----
            containsAny(input, "khuyến mãi", "giảm giá", "ưu đãi", "voucher", "coupon", "sale") ->
                "🎉 **Ưu đãi tại Quán Nhà Việt:**\n\n" +
                "• 🌟 Giảm 10% cho lần đầu ghé quán\n" +
                "• 🎂 Sinh nhật – tặng món tráng miệng\n" +
                "• 👥 Nhóm từ 10 người – giảm 15%\n" +
                "• 📅 Thứ 3 hàng tuần – giảm 20% đồ uống\n\n" +
                "Theo dõi fanpage để cập nhật ưu đãi mới nhất! 🔔"

            // ---- Đánh giá / Review ----
            containsAny(input, "đánh giá", "review", "feedback", "nhận xét", "chất lượng") ->
                "⭐⭐⭐⭐⭐ **Khách hàng nói gì về chúng tôi?**\n\n" +
                "\"Món ăn ngon, phục vụ nhiệt tình, giá hợp lý!\"\n" +
                "– Khách hàng Minh Tuấn\n\n" +
                "\"Không gian đẹp, sạch sẽ, rất thích hợp để tụ tập!\"\n" +
                "– Khách hàng Thu Hà\n\n" +
                "Hơn 500+ đánh giá 5 sao trên Google Maps! 🌟"

            // ---- WiFi ----
            containsAny(input, "wifi", "wi-fi", "mạng", "internet") ->
                "📶 **Quán Nhà Việt có WiFi miễn phí!**\n\n" +
                "• Tên mạng: QuanNhaViet_Free\n" +
                "• Mật khẩu: nhaviet2024\n\n" +
                "Tốc độ nhanh, ổn định – thoải mái làm việc và giải trí! 💻"

            // ---- Cảm ơn ----
            containsAny(input, "cảm ơn", "thanks", "thank you", "ok", "được rồi", "oke") ->
                "😊 Rất vui được giúp bạn!\n\n" +
                "Nếu bạn cần hỗ trợ thêm, đừng ngại hỏi nhé.\n" +
                "Chúc bạn có bữa ăn ngon miệng tại Quán Nhà Việt! 🍜✨"

            // ---- Tạm biệt ----
            containsAny(input, "tạm biệt", "bye", "goodbye", "thôi", "ra về") ->
                "👋 Tạm biệt bạn!\n\n" +
                "Hẹn gặp lại bạn tại Quán Nhà Việt nhé!\n" +
                "Chúc bạn một ngày thật vui vẻ! ☀️"

            // ---- Không hiểu ----
            else ->
                "🤔 Xin lỗi, tôi chưa hiểu câu hỏi của bạn.\n\n" +
                "Bạn có thể hỏi tôi về:\n" +
                "• 🏠 Giới thiệu quán\n" +
                "• 🍜 Thực đơn & giá cả\n" +
                "• 📍 Địa chỉ & giờ mở cửa\n" +
                "• 🪑 Đặt bàn & thanh toán\n" +
                "• 📞 Liên hệ & hỗ trợ\n\n" +
                "Hoặc nhấn một trong các gợi ý ở trên nhé! 👆"
        }
    }

    private fun containsAny(input: String, vararg keywords: String): Boolean {
        return keywords.any { input.contains(it, ignoreCase = true) }
    }

    private fun addBotMessage(text: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        adapter.addMessage(ChatMessage(text, isBot = true, time = time))
        rvChat.scrollToPosition(adapter.itemCount - 1)
    }

    private fun addUserMessage(text: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        adapter.addMessage(ChatMessage(text, isBot = false, time = time))
        rvChat.scrollToPosition(adapter.itemCount - 1)
    }
}
