package com.sucy.mytodoapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.sucy.mytodoapp.R
import java.text.SimpleDateFormat
import java.util.*

class AddEditTaskDialog(
    private val task: Task?,                  // jika null = tambah
    private val onSave: (Task) -> Unit,       // callback simpan
    private val onCancel: () -> Unit          // callback batal
) : DialogFragment() {

    private lateinit var etTitle: EditText
    private lateinit var etDesc: EditText
    private lateinit var tvDeadline: TextView

    private var selectedDate: Long = 0L       // <-- pakai Long, default 0
    private val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        dialog?.window?.setBackgroundDrawableResource(R.drawable.rounded_dialog)
        val v = inflater.inflate(R.layout.dialog_add_edit, container, false)

        // Bind views
        etTitle = v.findViewById(R.id.etTitle)
        etDesc = v.findViewById(R.id.etDesc)
        tvDeadline = v.findViewById(R.id.tvDeadline)
        val btnCancel = v.findViewById<Button>(R.id.btnCancel)
        val btnSave = v.findViewById<Button>(R.id.btnSave)
        val titleTv = v.findViewById<TextView>(R.id.dialogTitle)

        // ---------------------
        // MODE EDIT
        // ---------------------
        if (task != null) {
            titleTv.text = "Edit Tugas"

            etTitle.setText(task.title)
            etDesc.setText(task.description)

            if (task.deadline != 0L) {
                selectedDate = task.deadline
                tvDeadline.text = sdf.format(Date(task.deadline))
            } else {
                tvDeadline.text = "Pilih deadline"
            }

        } else {
            // ---------------------
            // MODE TAMBAH
            // ---------------------
            titleTv.text = "Tambah Tugas Baru"
            tvDeadline.text = "Pilih deadline"
        }

        // ---------------------
        // PILIH TANGGAL
        // ---------------------
        tvDeadline.setOnClickListener {
            val c = Calendar.getInstance()

            val dialog = DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)

                    selectedDate = cal.timeInMillis
                    tvDeadline.text = sdf.format(cal.time)
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            )

            dialog.show()
        }

        // ---------------------
        // BATAL
        // ---------------------
        btnCancel.setOnClickListener {
            onCancel()
            dismiss()
        }

        // ---------------------
        // SIMPAN
        // ---------------------
        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()

            if (title.isEmpty()) {
                etTitle.error = "Judul wajib diisi"
                return@setOnClickListener
            }

            val newTask = task ?: Task()

            newTask.title = title
            newTask.description = etDesc.text.toString().trim()
            newTask.deadline = selectedDate

            onSave(newTask)
            dismiss()
        }

        return v
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }
}
