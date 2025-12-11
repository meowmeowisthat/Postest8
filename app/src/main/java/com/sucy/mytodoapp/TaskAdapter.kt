package com.sucy.mytodoapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sucy.mytodoapp.R
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private var items: MutableList<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onToggle: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val chk = view.findViewById<CheckBox>(R.id.chkDone)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvDesc = view.findViewById<TextView>(R.id.tvDesc)
        val tvDeadline = view.findViewById<TextView>(R.id.tvDeadline)
        val btnDelete = view.findViewById<ImageButton>(R.id.btnDelete)
    }

    // 🔧 Format tanggal dari Long → "dd/MM/yyyy"
    private fun formatDate(millis: Long): String {
        if (millis == 0L) return ""
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.item_task, parent, false)
        )

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = items[position]

        holder.tvTitle.text = t.title
        holder.tvDesc.text = t.description ?: ""

        // 🔥 PERBAIKAN ERROR DI SINI
        holder.tvDeadline.text = formatDate(t.deadline)

        // Mencegah bug toggle berulang
        holder.chk.setOnCheckedChangeListener(null)
        holder.chk.isChecked = t.completed

        // UI strike-through
        holder.itemView.alpha = if (t.completed) 0.5f else 1f
        holder.tvTitle.paint.isStrikeThruText = t.completed
        holder.tvDesc.paint.isStrikeThruText = t.completed

        // Toggle checked
        holder.chk.setOnCheckedChangeListener { _, isChecked ->
            t.completed = isChecked
            onToggle(t)
        }

        // Edit task
        holder.itemView.setOnClickListener { onEdit(t) }

        // Delete task
        holder.btnDelete.setOnClickListener { onDelete(t) }
    }

    override fun getItemCount() = items.size

    // 🔥 Ketika database berubah → auto sort ulang
    fun setData(newList: List<Task>) {
        items = newList.sortedWith(
            compareBy<Task> { it.completed }       // completed → paling bawah
                .thenBy { it.deadline }           // deadline lebih awal → lebih atas
        ).toMutableList()

        notifyDataSetChanged()
    }
}
