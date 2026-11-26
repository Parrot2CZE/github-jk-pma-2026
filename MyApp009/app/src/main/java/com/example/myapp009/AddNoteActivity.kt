package com.example.myapp009

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.myapp009.data.Categories
import com.example.myapp009.data.Note
import com.example.myapp009.data.NoteHubDatabaseInstance
import com.example.myapp009.databinding.ActivityAddNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNoteBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        // Naplnění spinneru kategoriemi (009i) – přeložené texty, pořadí odpovídá Categories.keys
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Categories.labels(this))
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = spinnerAdapter

        // Informace o datu vytvoření
        val now = System.currentTimeMillis()
        val formatted = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(now))
        binding.textCreatedAtInfo.text = getString(R.string.created_at, formatted)

        binding.btnSaveNote.setOnClickListener {
            val title = binding.editTextTitle.text.toString().trim()
            val content = binding.editTextContent.text.toString().trim()
            val category = Categories.keys[binding.spinnerCategory.selectedItemPosition]
            val tag = normalizeTag(binding.editTextTag.text.toString())

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, R.string.fill_title_and_content, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(
                title = title,
                content = content,
                createdAt = now,
                category = category,
                tag = tag
            )

            // C – vložení do DB na IO vlákně, pak zpět na hlavní obrazovku
            lifecycleScope.launch(Dispatchers.IO) {
                noteDao.insert(note)
                withContext(Dispatchers.Main) { finish() }
            }
        }
    }
}
