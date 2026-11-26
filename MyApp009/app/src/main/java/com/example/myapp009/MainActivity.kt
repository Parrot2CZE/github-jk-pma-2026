package com.example.myapp009

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp009.data.Categories
import com.example.myapp009.data.Note
import com.example.myapp009.data.NoteDao
import com.example.myapp009.data.NoteHubDatabaseInstance
import com.example.myapp009.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Aktuální stav filtrů na hlavní obrazovce.
 * Prázdný řetězec = „nefiltrovat“.
 */
data class NoteFilter(
    val search: String = "",
    val category: String = "",
    val tag: String = ""
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var noteDao: NoteDao
    private lateinit var adapter: NoteAdapter

    // Hledaný text + vybraná kategorie + vybraný štítek
    private val filter = MutableStateFlow(NoteFilter())

    // Štítky, které jsou teď ve spinneru (bez položky „Všechny štítky“)
    private var currentTags: List<String> = emptyList()
    private lateinit var tagSpinnerAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // FAB → obrazovka pro přidání poznámky
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }

        noteDao = NoteHubDatabaseInstance.getDatabase(applicationContext).noteDao()

        adapter = NoteAdapter(
            onEditClick = { note ->
                val intent = Intent(this, EditNoteActivity::class.java)
                intent.putExtra("note_id", note.id)
                startActivity(intent)
            },
            onDeleteClick = { note ->
                deleteNote(note)
            }
        )

        binding.recyclerViewNotes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewNotes.adapter = adapter

        setupSearch()
        setupCategoryFilter()
        setupTagFilter()

        // Kdykoli se změní filtr, spustí se nový dotaz do DB.
        // collectLatest zruší sledování předchozího dotazu.
        lifecycleScope.launch {
            filter.collectLatest { f ->
                noteDao.filterNotes(f.search, f.category, f.tag).collect { notes ->
                    adapter.submitList(notes)
                    binding.tvEmpty.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    // --- Vyhledávání (009i) ---
    private fun setupSearch() {
        binding.searchViewNotes.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchViewNotes.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filter.update { it.copy(search = newText.orEmpty().trim()) }
                return true
            }
        })
    }

    // --- Filtr podle kategorie ---
    private fun setupCategoryFilter() {
        val labels = listOf(getString(R.string.filter_all_categories)) + Categories.labels(this)
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilterCategory.adapter = categoryAdapter

        binding.spinnerFilterCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // pozice 0 = „Všechny kategorie“
                val category = if (position == 0) "" else Categories.keys[position - 1]
                filter.update { it.copy(category = category) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // --- Filtr podle štítku (seznam štítků se bere živě z DB) ---
    private fun setupTagFilter() {
        tagSpinnerAdapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item,
            mutableListOf(getString(R.string.filter_all_tags))
        )
        tagSpinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilterTag.adapter = tagSpinnerAdapter

        binding.spinnerFilterTag.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val tag = if (position == 0) "" else currentTags.getOrElse(position - 1) { "" }
                filter.update { it.copy(tag = tag) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        lifecycleScope.launch {
            noteDao.getAllTags().collect { tags ->
                currentTags = tags
                tagSpinnerAdapter.clear()
                tagSpinnerAdapter.add(getString(R.string.filter_all_tags))
                tagSpinnerAdapter.addAll(tags.map { "#$it" })
                tagSpinnerAdapter.notifyDataSetChanged()

                // Zachováme vybraný štítek; pokud zmizel (smazaná poznámka), vrátíme „Všechny štítky“
                val selected = filter.value.tag
                val index = tags.indexOf(selected)
                if (index >= 0) {
                    binding.spinnerFilterTag.setSelection(index + 1, false)
                } else {
                    binding.spinnerFilterTag.setSelection(0, false)
                    if (selected.isNotEmpty()) filter.update { it.copy(tag = "") }
                }
            }
        }
    }

    // D – mazání na vlákně pro práci s DB
    private fun deleteNote(note: Note) {
        lifecycleScope.launch(Dispatchers.IO) {
            noteDao.delete(note)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, R.string.note_deleted, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
