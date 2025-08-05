package com.example.notesapp;

import android.content.Intent;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class NotesAdapter extends ArrayAdapter<Note> {

    private Context context;
    private List<Note> notesList;

    public NotesAdapter(Context context, List<Note> notesList) {
        super(context, 0, notesList);
        this.context = context;
        this.notesList = notesList;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // Inflate the custom layout for each note item
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item_note, parent, false);
        }

        // Get the current note
        final Note note = notesList.get(position);

        // Set the note text in the TextView
        TextView tvNoteText = convertView.findViewById(R.id.tvNoteText);
        tvNoteText.setText(note.getText());

        // Set the item click listener to open NoteEditorActivity
        convertView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, NoteEditorActivity.class);
                intent.putExtra("noteId", note.getId());  // Pass noteId
                intent.putExtra("noteText", note.getText());  // Pass noteText
                context.startActivity(intent);
            }
        });

        return convertView;
    }
}
