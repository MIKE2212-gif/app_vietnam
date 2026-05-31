package com.project_a.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R

data class TableModel(
    val id: String = "",
    val name: String = "",
    val floor: String = "",
    val capacity: String = "",
    val status: String = "Trống"
)

class TableAdapter(
    private var tables: List<TableModel>,
    private val onTableClick: (TableModel) -> Unit
) : RecyclerView.Adapter<TableAdapter.TableViewHolder>() {

    class TableViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvTableName)
        val tvStatus: TextView = view.findViewById(R.id.tvTableStatus)
        val tvCap: TextView = view.findViewById(R.id.tvTableCapacity)
        val layout: LinearLayout = view.findViewById(R.id.layoutTableCard)
        val ivIcon: ImageView = view.findViewById(R.id.ivTableIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table, parent, false)
        return TableViewHolder(view)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int) {
        val table = tables[position]
        holder.tvName.text = table.name
        holder.tvStatus.text = table.status
        holder.tvCap.text = table.capacity

        when (table.status) {
            "Trống" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#65A30D"))
                holder.layout.setBackgroundResource(R.drawable.bg_table_card)
            }
            "Chờ duyệt" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#D97706"))
                holder.layout.setBackgroundResource(R.drawable.bg_table_card)
            }
            else -> {
                holder.tvStatus.setTextColor(Color.parseColor("#EF4444"))
                holder.layout.setBackgroundResource(R.drawable.bg_table_card_occupied)
            }
        }

        holder.itemView.setOnClickListener { onTableClick(table) }
    }

    override fun getItemCount() = tables.size

    fun updateData(newTables: List<TableModel>) {
        tables = newTables
        notifyDataSetChanged()
    }
}
