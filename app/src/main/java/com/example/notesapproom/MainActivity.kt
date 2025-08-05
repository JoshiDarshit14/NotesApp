package com.example.notesapproom

import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapproom.databinding.ActivityMainBinding
import com.example.notesapproom.data.Note
import com.example.notesapproom.ui.NoteAdapter
import com.example.notesapproom.ui.NoteViewModel
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ✅ Correct use of viewModels() delegate
    private val viewModel: NoteViewModel by viewModels()

    private lateinit var noteAdapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeNotes()
        setupSearch()
        setupAddButton()
        setupSwipeToDelete()
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter { note ->
            showNoteDialog(note)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = noteAdapter
        }
    }

    private fun observeNotes() {
        viewModel.allNotes.observe(this) { notes ->
            noteAdapter.updateList(notes)
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.search(newText.orEmpty()).observe(this@MainActivity) {
                    noteAdapter.updateList(it)
                }
                return true
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAdd.setOnClickListener {
            showNoteDialog()
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val note = noteAdapter.getNoteAt(viewHolder.adapterPosition)
                viewModel.delete(note)
                Snackbar.make(binding.root, "Note deleted", Snackbar.LENGTH_SHORT).show()
            }
        })

        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun showNoteDialog(note: Note? = null) {
        val titleInput = EditText(this).apply {
            hint = "Title"
            inputType = InputType.TYPE_CLASS_TEXT
            setText(note?.title ?: "")
        }

        val contentInput = EditText(this).apply {
            hint = "Content"
            inputType = InputType.TYPE_CLASS_TEXT
            setText(note?.content ?: "")
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 10)
            addView(titleInput)
            addView(contentInput)
        }

        AlertDialog.Builder(this)
            .setTitle(if (note == null) "Add Note" else "Edit Note")
            .setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val title = titleInput.text.toString().trim()
                val content = contentInput.text.toString().trim()
                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val newNote = Note(id = note?.id ?: 0, title = title, content = content)
                    if (note == null) viewModel.insert(newNote) else viewModel.update(newNote)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
