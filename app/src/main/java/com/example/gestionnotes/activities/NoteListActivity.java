package com.example.gestionnotes.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gestionnotes.R;
import com.example.gestionnotes.adapters.NoteAdapter;
import com.example.gestionnotes.models.Note;
import com.example.gestionnotes.utils.NoteManager;

import java.util.Map;

public class NoteListActivity extends AppCompatActivity {
    private ListView listView;
    private NoteAdapter adapter;
    private NoteManager noteManager;
    private Button btnAdd, btnGallery;
    private TextView tvTotal, tvHaute, tvMoyenne, tvBasse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_list);

        noteManager = NoteManager.getInstance();
        initViews();
        setupListView();
        setupButtons();
        updateStatistics();
    }

    private void initViews() {
        listView = findViewById(R.id.listViewNotes);
        btnAdd = findViewById(R.id.btnAdd);
        btnGallery = findViewById(R.id.btnGallery);
        tvTotal = findViewById(R.id.tvTotal);
        tvHaute = findViewById(R.id.tvHaute);
        tvMoyenne = findViewById(R.id.tvMoyenne);
        tvBasse = findViewById(R.id.tvBasse);
    }

    private void setupListView() {
        adapter = new NoteAdapter(this, noteManager.getNotes());
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Note selectedNote = noteManager.getNote(position);
                Intent intent = new Intent(NoteListActivity.this, DetailsNoteActivity.class);
                intent.putExtra("note", selectedNote);
                intent.putExtra("position", position); // Pass the position
                startActivity(intent);
            }
        });
    }

    private void setupButtons() {
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NoteListActivity.this, AddNoteActivity.class);
                startActivity(intent);
            }
        });

        btnGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(NoteListActivity.this, GalleryActivity.class);
                startActivity(intent);
            }
        });
    }

    private void updateStatistics() {
        Map<String, Integer> stats = noteManager.getStatistics();
        int total = noteManager.getTotalNotes();

        tvTotal.setText("Total: " + total);
        tvHaute.setText("Haute: " + stats.get("Haute"));
        tvMoyenne.setText("Moyenne: " + stats.get("Moyenne"));
        tvBasse.setText("Basse: " + stats.get("Basse"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.updateNotes(noteManager.getNotes());
        updateStatistics();
    }


}
