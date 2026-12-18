package com.galaxy.project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.galaxy.project.databinding.ActivityNotesBinding

class NotesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotesBinding
    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Catatan"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Catatan")

        setupRecyclerView()
        setupInput()
        refreshNotes()
    }

    private fun setupRecyclerView() {
        adapter = NotesAdapter(NotesStorage.getAll(this)) { note ->
            NotesStorage.delete(this, note.id)
            refreshNotes()
        }
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter
    }

    private fun setupInput() {
        binding.btnAddNote.setOnClickListener {
            val text = binding.etNoteInput.text.toString().trim()
            if (text.isNotEmpty()) {
                NotesStorage.add(this, text)
                binding.etNoteInput.text.clear()
                refreshNotes()
            }
        }
    }

    private fun refreshNotes() {
        val notes = NotesStorage.getAll(this)
        adapter.updateData(notes)
        binding.tvNotesEmpty.visibility = if (notes.isEmpty()) {
            android.view.View.VISIBLE
        } else {
            android.view.View.GONE
        }
    }
}
