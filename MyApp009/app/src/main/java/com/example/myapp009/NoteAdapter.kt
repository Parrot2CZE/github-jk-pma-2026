package com.example.myapp009

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp009.data.Categories
import com.example.myapp009.data.Note
import com.example.myapp009.databinding.ItemNoteBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adaptér pro RecyclerView – zobrazí seznam poznámek.
 * Sám nic nemaže ani needituje, jen předá kliknutou poznámku výš (do MainActivity).
 */
class NoteAdapter(
    private val onEditClick: (Note) -> Unit,
    private val onDeleteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    private var notes: List<Note> = emptyList()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    class NoteViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.binding.tvNoteTitle.text = note.title
        holder.binding.tvNoteContent.text = note.content
        // řádek s kategorií, štítkem a datem, např. „Škola • #android • 19.11.2026 11:40“
        val context = holder.binding.root.context
        val parts = mutableListOf(Categories.label(context, note.category))
        if (note.tag.isNotEmpty()) parts.add("#${note.tag}")
        parts.add(dateFormat.format(Date(note.createdAt)))
        holder.binding.tvNoteMeta.text = parts.joinToString(" • ")

        holder.binding.ivEdit.setOnClickListener { onEditClick(note) }
        holder.binding.root.setOnClickListener { onEditClick(note) }
        holder.binding.ivDelete.setOnClickListener { onDeleteClick(note) }
    }

    override fun getItemCount(): Int = notes.size

    fun submitList(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}
