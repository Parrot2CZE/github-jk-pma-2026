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
import com.example.myapp009.data.NoteDao
import com.example.myapp009.data.NoteHubDatabaseInstance
import com.example.myapp009.databinding.ActivityEditNoteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditNoteBinding
    private lateinit var noteDao: NoteDao
    private var noteId: Int = -1

    // Původní poznámka z DB – při uložení z ní uděláme kopii,
    // aby se nepřepsalo datum vytvoření.
    private var originalNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityEditNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Categories.labels(this))
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = spinnerAdapter

        // Získáme ID poznámky z Intentu
        noteId = intent.getIntExtra("note_id", -1)

        // Načteme poznámku z DB a vyplníme formulář
        lifecycleScope.launch {
            val note = withContext(Dispatchers.IO) { noteDao.getNoteById(noteId) }
            if (note == null) {
                Toast.makeText(this@EditNoteActivity, R.string.note_not_found, Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            originalNote = note
            binding.etEditTitle.setText(note.title)
            binding.etEditContent.setText(note.content)
            val index = Categories.keys.indexOf(note.category)
            if (index >= 0) binding.spinnerCategory.setSelection(index)
            binding.editTextTag.setText(note.tag)
            val formatted = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                .format(Date(note.createdAt))
            binding.textCreatedAtInfo.text = getString(R.string.created_at, formatted)
        }

        // Kliknutí na Uložit změny
        binding.btnSaveChanges.setOnClickListener {
            val original = originalNote ?: return@setOnClickListener
            val updatedTitle = binding.etEditTitle.text.toString().trim()
            val updatedContent = binding.etEditContent.text.toString().trim()

            if (updatedTitle.isEmpty() || updatedContent.isEmpty()) {
                Toast.makeText(this, R.string.fill_title_and_content, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedNote = original.copy(
                title = updatedTitle,
                content = updatedContent,
                category = Categories.keys[binding.spinnerCategory.selectedItemPosition],
                tag = normalizeTag(binding.editTextTag.text.toString())
            )

            // U – aktualizace v DB
            lifecycleScope.launch(Dispatchers.IO) {
                noteDao.update(updatedNote)
                withContext(Dispatchers.Main) { finish() }
            }
        }
    }
}
