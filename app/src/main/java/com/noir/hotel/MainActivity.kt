package com.noir.hotel

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.noir.hotel.databinding.ActivityMainBinding
import com.noir.hotel.databinding.ItemRecordBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HotelRecord(
    var id: String,
    var title: String,
    var detail: String,
    var category: String,
    var status: String,
    var extra: String = ""
)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var currentPage = "Home"
    private var activeFilter = "All"
    private var query = ""

    private val rooms = mutableListOf(
        HotelRecord("101", "Room 101 · Standard", "2 Guests  •  ₹2,500 / night", "Standard", "Available"),
        HotelRecord("102", "Room 102 · Deluxe", "2 Guests  •  ₹4,000 / night", "Deluxe", "Occupied"),
        HotelRecord("201", "Room 201 · Executive", "3 Guests  •  ₹5,500 / night", "Executive", "Available"),
        HotelRecord("202", "Room 202 · Suite", "4 Guests  •  ₹8,500 / night", "Suite", "Maintenance"),
        HotelRecord("203", "Room 203 · Deluxe", "2 Guests  •  ₹4,200 / night", "Deluxe", "Available"),
        HotelRecord("301", "Room 301 · Suite", "4 Guests  •  ₹9,000 / night", "Suite", "Occupied"),
        HotelRecord("302", "Room 302 · Standard", "2 Guests  •  ₹2,700 / night", "Standard", "Available"),
        HotelRecord("303", "Room 303 · Executive", "3 Guests  •  ₹5,800 / night", "Executive", "Occupied")
    )
    private val guests = mutableListOf(
        HotelRecord("G-1001", "Aarav Mehta", "+91 98765 43210", "Male", "Active", "aarav@email.com"),
        HotelRecord("G-1002", "Ananya Rao", "+91 98450 12345", "Female", "Active", "ananya@email.com"),
        HotelRecord("G-1003", "Rohan Kapoor", "+91 99887 66554", "Male", "Active", "rohan@email.com"),
        HotelRecord("G-1004", "Mira Shah", "+91 99001 22334", "Female", "Active", "mira@email.com"),
        HotelRecord("G-1005", "Ishaan Nair", "+91 97400 88776", "Male", "Active", "ishaan@email.com")
    )
    private val bookings = mutableListOf(
        HotelRecord("BK-2401", "Aarav Mehta · Room 102", "12 Dec – 15 Dec 2026  •  ₹12,000", "Deluxe", "Checked In"),
        HotelRecord("BK-2402", "Ananya Rao · Room 201", "13 Dec – 16 Dec 2026  •  ₹16,500", "Executive", "Confirmed"),
        HotelRecord("BK-2403", "Rohan Kapoor · Room 301", "08 Dec – 10 Dec 2026  •  ₹18,000", "Suite", "Checked Out"),
        HotelRecord("BK-2404", "Mira Shah · Room 101", "15 Dec – 17 Dec 2026  •  ₹5,000", "Standard", "Confirmed"),
        HotelRecord("BK-2405", "Ishaan Nair · Room 203", "09 Dec – 11 Dec 2026  •  ₹8,400", "Deluxe", "Cancelled")
    )
    private val payments = mutableListOf(
        HotelRecord("PY-501", "BK-2401 · Aarav Mehta", "₹12,000  •  12 Dec 2026", "UPI", "Paid"),
        HotelRecord("PY-502", "BK-2402 · Ananya Rao", "₹16,500  •  13 Dec 2026", "Card", "Pending"),
        HotelRecord("PY-503", "BK-2403 · Rohan Kapoor", "₹18,000  •  08 Dec 2026", "Cash", "Paid"),
        HotelRecord("PY-504", "BK-2405 · Ishaan Nair", "₹8,400  •  09 Dec 2026", "UPI", "Refunded")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.bottomNav.inflateMenu(R.menu.bottom_nav)
        binding.bottomNav.setOnItemSelectedListener { item ->
            currentPage = when (item.itemId) {
                R.id.nav_rooms -> "Rooms"
                R.id.nav_guests -> "Guests"
                R.id.nav_bookings -> "Bookings"
                R.id.nav_payments -> "Payments"
                else -> "Home"
            }
            activeFilter = "All"; query = ""; render()
            true
        }
        render()
    }

    private fun render() {
        when (currentPage) {
            "Home" -> showDashboard()
            "Rooms" -> showRecords("Rooms", rooms, listOf("All Rooms", "Standard", "Deluxe", "Executive", "Suite", "Available", "Occupied", "Maintenance"))
            "Guests" -> showRecords("Guests", guests, listOf("All Guests", "Male", "Female"))
            "Bookings" -> showRecords("Bookings", bookings, listOf("All Bookings", "Confirmed", "Checked In", "Checked Out", "Cancelled"))
            "Payments" -> showRecords("Payments", payments, listOf("All Payments", "Paid", "Pending", "Refunded"))
        }
    }

    private fun baseColumn(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(16))
            setBackgroundColor(getColor(R.color.noir_bg))
        }
    }

    private fun showDashboard() {
        val root = baseColumn()
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll)
        content.addView(label("NOIR  /  HOTELS", 12, R.color.noir_gold, true))
        content.addView(space(18))
        content.addView(label("Welcome back.", 29, R.color.noir_text, true))
        content.addView(label(SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date()), 13, R.color.noir_muted))
        content.addView(space(22))
        val banner = panel()
        banner.addView(label("THE ART OF\\nHOSPITALITY", 23, R.color.noir_beige, true))
        banner.addView(space(7))
        banner.addView(label("A considered stay. An effortless experience.", 13, R.color.noir_muted))
        content.addView(banner)
        content.addView(space(20))
        content.addView(label("OVERVIEW", 11, R.color.noir_gold, true))
        content.addView(space(10))
        val stats = listOf(
            "TOTAL ROOMS" to rooms.size.toString(),
            "AVAILABLE" to rooms.count { it.status == "Available" }.toString(),
            "OCCUPIED" to rooms.count { it.status == "Occupied" }.toString(),
            "TOTAL GUESTS" to guests.size.toString(),
            "TOTAL BOOKINGS" to bookings.size.toString()
        )
        stats.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { (name, value) ->
                val card = panel()
                card.layoutParams = LinearLayout.LayoutParams(0, dp(88), 1f).apply { marginEnd = dp(8); bottomMargin = dp(8) }
                card.addView(label(name, 10, R.color.noir_muted, true))
                card.addView(label(value, 25, R.color.noir_text, true))
                row.addView(card)
            }
            if (pair.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, dp(88), 1f))
            content.addView(row)
        }
        content.addView(space(12))
        content.addView(label("QUICK ACTIONS", 11, R.color.noir_gold, true))
        content.addView(space(10))
        listOf("＋  Add Guest" to "Guests", "＋  New Booking" to "Bookings", "▦  Manage Rooms" to "Rooms", "↗  View Payments" to "Payments").chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEach { (text, page) ->
                val b = Button(this).apply {
                    this.text = text; isAllCaps = false; setTextColor(getColor(R.color.noir_gold))
                    setBackgroundResource(R.drawable.bg_panel)
                    layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(8); bottomMargin = dp(8) }
                    setOnClickListener { currentPage = page; binding.bottomNav.selectedItemId = when(page) { "Guests" -> R.id.nav_guests; "Bookings" -> R.id.nav_bookings; "Rooms" -> R.id.nav_rooms; else -> R.id.nav_payments } }
                }
                row.addView(b)
            }
            content.addView(row)
        }
        content.addView(space(12))
        content.addView(label("RECENT BOOKINGS", 11, R.color.noir_gold, true))
        bookings.take(3).forEach { content.addView(recordCard(it, null)) }
        binding.contentFrame.removeAllViews(); binding.contentFrame.addView(root)
    }

    private fun showRecords(title: String, source: MutableList<HotelRecord>, filters: List<String>) {
        val root = baseColumn()
        val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val titleCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        titleCol.addView(label(title.uppercase(), 11, R.color.noir_gold, true))
        titleCol.addView(label(when(title) { "Rooms" -> "Spaces & suites"; "Guests" -> "Your guests"; "Bookings" -> "Reservations"; else -> "Transactions" }, 25, R.color.noir_text, true))
        heading.addView(titleCol)
        val add = Button(this).apply { text = "+ Add"; isAllCaps = false; setTextColor(getColor(R.color.noir_bg)); setBackgroundResource(R.drawable.bg_gold_button); setOnClickListener { showEditDialog(source, title, null) } }
        heading.addView(add)
        root.addView(heading)
        root.addView(space(16))
        val search = EditText(this).apply {
            hint = "Search $title..."
            setHintTextColor(getColor(R.color.noir_muted)); setTextColor(getColor(R.color.noir_text))
            setSingleLine(); setPadding(dp(14), 0, dp(14), 0)
            setBackgroundResource(R.drawable.bg_panel)
            setText(query)
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(space(10))
        val filterRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val filterLabel = label("Filter: $activeFilter", 13, R.color.noir_beige, true)
        filterLabel.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        filterRow.addView(filterLabel)
        val filterButton = Button(this).apply {
            text = "☷  Filter"; isAllCaps = false; setTextColor(getColor(R.color.noir_gold)); setBackgroundResource(R.drawable.bg_panel)
            setOnClickListener { showFilterDialog(filters) }
        }
        filterRow.addView(filterButton)
        root.addView(filterRow)
        root.addView(space(12))
        val recycler = RecyclerView(this).apply { layoutManager = LinearLayoutManager(this@MainActivity); isNestedScrollingEnabled = true }
        root.addView(recycler, LinearLayout.LayoutParams(-1, 0, 1f))
        val adapter = RecordAdapter(
            onEdit = { showEditDialog(source, title, it) },
            onDelete = { record -> AlertDialog.Builder(this).setTitle("Delete record?").setMessage("Remove ${record.title} from this session?").setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ -> source.remove(record); render() }.show() }
        )
        recycler.adapter = adapter
        fun updateList() {
            query = search.text.toString()
            val filterValue = activeFilter
            val filtered = source.filter { record ->
                val matchesQuery = listOf(record.id, record.title, record.detail, record.category, record.status, record.extra).any { it.contains(query, true) }
                val filter = when {
                    filterValue.startsWith("All") -> true
                    title == "Rooms" -> record.category.equals(filterValue, true) || record.status.equals(filterValue, true)
                    title == "Guests" -> record.category.equals(filterValue, true)
                    else -> record.status.equals(filterValue, true)
                }
                matchesQuery && filter
            }
            adapter.submit(filtered)
        }
        search.addTextChangedListener(SimpleTextWatcher { updateList() })
        updateList()
        binding.contentFrame.removeAllViews(); binding.contentFrame.addView(root)
    }

    private fun showFilterDialog(options: List<String>) {
        val choices = options.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Filter records")
            .setSingleChoiceItems(choices, options.indexOf(activeFilter).coerceAtLeast(0)) { dialog, which ->
                activeFilter = if (choices[which].startsWith("All")) choices[which] else choices[which]
                dialog.dismiss(); render()
            }
            .setNeutralButton("Reset filter") { dialog, _ -> activeFilter = options.first(); dialog.dismiss(); render() }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showEditDialog(source: MutableList<HotelRecord>, type: String, existing: HotelRecord?) {
        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(8), dp(20), 0) }
        fun input(hint: String, value: String = ""): EditText {
            return EditText(this).apply { this.hint = hint; setSingleLine(); setText(value); setTextColor(getColor(R.color.noir_text)); setHintTextColor(getColor(R.color.noir_muted)) }
                .also { fields.addView(it) }
        }
        val id = input(if (type == "Rooms") "Room number" else "Record ID", existing?.id ?: "")
        val name = input(when(type) { "Rooms" -> "Room type (Standard / Deluxe / Executive / Suite)"; "Guests" -> "Guest full name"; "Bookings" -> "Guest · Room"; else -> "Booking ID · Guest" }, existing?.title?.substringAfter("· ")?.trim() ?: existing?.title ?: "")
        val detail = input(when(type) { "Rooms" -> "Capacity and price"; "Guests" -> "Phone number"; "Bookings" -> "Dates and total amount"; else -> "Amount and date" }, existing?.detail ?: "")
        val category = input(when(type) { "Rooms" -> "Category"; "Guests" -> "Gender"; "Bookings" -> "Room category"; else -> "Payment method" }, existing?.category ?: "")
        val status = input(when(type) { "Rooms" -> "Status"; "Guests" -> "Status"; "Bookings" -> "Booking status"; else -> "Payment status" }, existing?.status ?: "")
        val dialog = AlertDialog.Builder(this).setTitle(if (existing == null) "Add $type record" else "Edit $type record")
            .setView(fields)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (id.text.isNullOrBlank() || name.text.isNullOrBlank()) {
                    Toast.makeText(this, "Please enter the required details", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val titleText = when(type) {
                    "Rooms" -> "Room ${id.text} · ${name.text}"
                    else -> name.text.toString()
                }
                val record = HotelRecord(id.text.toString(), titleText, detail.text.toString(), category.text.toString(), status.text.toString())
                if (existing == null) source.add(0, record) else {
                    val index = source.indexOf(existing)
                    if (index >= 0) source[index] = record
                }
                dialog.dismiss(); render()
                Toast.makeText(this, "$type record saved", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun recordCard(record: HotelRecord, actions: Pair<() -> Unit, () -> Unit>?): View {
        val v = LayoutInflater.from(this).inflate(R.layout.item_record, null)
        val b = ItemRecordBinding.bind(v)
        b.titleText.text = record.title
        b.subtitleText.text = "${record.id}  •  ${record.detail}"
        b.statusText.text = record.status.uppercase()
        b.editButton.visibility = if (actions == null) View.GONE else View.VISIBLE
        b.deleteButton.visibility = if (actions == null) View.GONE else View.VISIBLE
        actions?.let { (onEdit, onDelete) ->
            b.editButton.setOnClickListener { onEdit() }
            b.deleteButton.setOnClickListener { onDelete() }
        }
        return v
    }

    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(16)); background = getDrawable(R.drawable.bg_panel)
    }
    private fun label(text: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text; textSize = size.toFloat(); setTextColor(getColor(color))
        if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    inner class RecordAdapter(
        private val onEdit: (HotelRecord) -> Unit,
        private val onDelete: (HotelRecord) -> Unit
    ) : RecyclerView.Adapter<RecordAdapter.Holder>() {
        private var items: List<HotelRecord> = emptyList()
        fun submit(data: List<HotelRecord>) { items = data; notifyDataSetChanged() }
        inner class Holder(val binding: ItemRecordBinding) : RecyclerView.ViewHolder(binding.root)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
            return Holder(ItemRecordBinding.bind(view))
        }
        override fun getItemCount() = items.size
        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = items[position]
            holder.binding.titleText.text = item.title
            holder.binding.subtitleText.text = "${item.id}  •  ${item.detail}"
            holder.binding.statusText.text = item.status.uppercase()
            holder.binding.editButton.setOnClickListener { onEdit(item) }
            holder.binding.deleteButton.setOnClickListener { onDelete(item) }
        }
    }
}

class SimpleTextWatcher(private val changed: () -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { changed() }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
