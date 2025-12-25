package com.example.gestionnotes.activities;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.gestionnotes.R;
import com.example.gestionnotes.models.Note;
import com.example.gestionnotes.utils.NoteManager;

public class DetailsNoteActivity extends AppCompatActivity {
    private TextView tvNom, tvDescription, tvDate, tvPriorite;
    private ImageView ivPhoto, btnDelete;
    private View viewPriorityBar;
    private Button btnRetour, btnEdit;
    private NoteManager noteManager;
    private Note currentNote;
    private int notePosition;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details_note);

        noteManager = NoteManager.getInstance();
        initViews();
        getNoteData();
        displayNoteDetails();
        setupButtons();
    }

    private void initViews() {
        tvNom = findViewById(R.id.tvDetailNom);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvDate = findViewById(R.id.tvDetailDate);
        tvPriorite = findViewById(R.id.tvDetailPriorite);
        ivPhoto = findViewById(R.id.ivDetailPhoto);
        viewPriorityBar = findViewById(R.id.viewDetailPriorityBar);
        btnRetour = findViewById(R.id.btnRetour);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void getNoteData() {
        currentNote = (Note) getIntent().getSerializableExtra("note");
        notePosition = getIntent().getIntExtra("position", -1);
    }

    private void displayNoteDetails() {
        if (currentNote != null) {
            tvNom.setText(currentNote.getNom());
            tvDescription.setText(currentNote.getDescription());
            tvDate.setText("Date: " + currentNote.getDate());
            tvPriorite.setText("Priorité: " + currentNote.getPriorite());
            viewPriorityBar.setBackgroundColor(currentNote.getPriorityColor());

            // Afficher la photo si elle existe
            if (currentNote.getPhotoPath() != null) {
                ivPhoto.setImageBitmap(BitmapFactory.decodeFile(currentNote.getPhotoPath()));
                ivPhoto.setVisibility(View.VISIBLE);
            } else {
                ivPhoto.setVisibility(View.GONE);
            }
        }
    }

    private void setupButtons() {
        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editNote();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteNote();
            }
        });
    }

    private void editNote() {
        if (notePosition >= 0) {
            Intent intent = new Intent(DetailsNoteActivity.this, EditNoteActivity.class);
            intent.putExtra("note", currentNote);
            intent.putExtra("position", notePosition);
            startActivity(intent);
        }
    }

    private void deleteNote() {
        if (notePosition >= 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer la note")
                    .setMessage("Êtes-vous sûr de vouloir supprimer cette note ?")
                    .setPositiveButton("Supprimer", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            noteManager.deleteNote(notePosition);
                            Toast.makeText(DetailsNoteActivity.this, "Note supprimée", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        }
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (notePosition >= 0) {
            currentNote = noteManager.getNote(notePosition);
            displayNoteDetails();
        }
    }
}