package com.project_a.admin

import android.annotation.SuppressLint
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.project_a.R

class RecipeIngredientAdapter(
    private val onRemove: (RecipeIngredient) -> Unit
) : RecyclerView.Adapter<RecipeIngredientAdapter.ViewHolder>() {

    private val items: ArrayList<RecipeIngredient> = ArrayList()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView       = view.findViewById(R.id.tvIngredientName)
        val etQty: EditText        = view.findViewById(R.id.etQty)
        val tvUnit: TextView       = view.findViewById(R.id.tvUnit)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemoveIngredient)
        var qtyWatcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.itemrecipeingredient, parent, false)
        return ViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item: RecipeIngredient = items[position]

        holder.tvName.text = item.ingredient_name
        holder.tvUnit.text = item.unit

        val oldWatcher: TextWatcher? = holder.qtyWatcher
        if (oldWatcher != null) {
            holder.etQty.removeTextChangedListener(oldWatcher)
        }

        val qtyText: String = if (item.quantity % 1.0 == 0.0) {
            item.quantity.toInt().toString()
        } else {
            item.quantity.toString()
        }
        holder.etQty.setText(qtyText)

        val newWatcher: TextWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s == null) return
                val qty: Double = s.toString().toDoubleOrNull() ?: return
                val idx: Int = holder.adapterPosition
                if (idx >= 0 && idx < items.size) {
                    items[idx] = items[idx].copy(quantity = qty)
                }
            }
        }
        holder.etQty.addTextChangedListener(newWatcher)
        holder.qtyWatcher = newWatcher

        holder.btnRemove.setOnClickListener {
            val idx: Int = holder.adapterPosition
            if (idx >= 0 && idx < items.size) {
                val removed: RecipeIngredient = items[idx]
                items.removeAt(idx)
                notifyItemRemoved(idx)
                onRemove(removed)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<RecipeIngredient>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    fun addItem(item: RecipeIngredient) {
        items.add(item)
        notifyItemInserted(items.size - 1)
    }

    fun removeByName(name: String) {
        val idx = items.indexOfFirst { it.ingredient_name == name }
        if (idx != -1) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }

    fun getItems(): List<RecipeIngredient> = items.toList()

    fun containsIngredient(name: String): Boolean = items.any { it.ingredient_name == name }
}