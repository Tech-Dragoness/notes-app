package com.example.notesapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;

import com.google.android.material.floatingactionbutton.FloatingActionButton; // Add this import for FloatingActionButton

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView lvNotes;

    private NotesAdapter adapter;
    private List<Note> notesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lvNotes = findViewById(R.id.lvNotes);
        FloatingActionButton fabAddNote = findViewById(R.id.fabAddNote); // Ensure this is correctly initialized

        dbHelper = new DatabaseHelper(this);
        notesList = new ArrayList<>();

        loadNotes();

        // Add note button click
        fabAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the NoteEditorActivity for creating a new note
                Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
                startActivity(intent);
            }
        });

        // Handle note item clicks to edit
        lvNotes.setOnItemClickListener((parent, view, position, id) -> {
            Note note = notesList.get(position);
            // Start the NoteEditorActivity to edit the selected note
            Intent intent = new Intent(MainActivity.this, NoteEditorActivity.class);
            intent.putExtra("noteId", note.getId());
            intent.putExtra("noteText", note.getText());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes(); // Refresh the list when returning from NoteEditorActivity
    }

    // Loads the list of notes into the ListView
    public void loadNotes() {
        notesList.clear();
        notesList.addAll(dbHelper.getAllNotes());

        // Use the custom adapter for ListView
        adapter = new NotesAdapter(this, notesList);
        lvNotes.setAdapter(adapter);
    }
}
