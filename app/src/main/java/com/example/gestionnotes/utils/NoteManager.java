package com.example.gestionnotes.utils;

import com.example.gestionnotes.models.Note;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NoteManager {
    private static NoteManager instance;
    private List<Note> notes;

    private NoteManager() {
        notes = new ArrayList<>();
        // Ajouter quelques notes par défaut
        notes.add(new Note("Réunion équipe", "Discuter des objectifs Q1", "25/12/2024", "Haute"));
        notes.add(new Note("Courses", "Lait, Pain, Fromage", "26/12/2024", "Basse"));
        notes.add(new Note("Projet Android", "Terminer TP2 MyNotes", "27/12/2024", "Haute"));
        notes.add(new Note("Rendez-vous médical", "Contrôle annuel", "28/12/2024", "Moyenne"));
    }

    public static synchronized NoteManager getInstance() {
        if (instance == null) {
            instance = new NoteManager();
        }
        return instance;
    }

    public void addNote(Note note) {
        notes.add(note);
    }

    public void updateNote(int position, Note updatedNote) {
        if (position >= 0 && position < notes.size()) {
            Note noteToUpdate = notes.get(position);
            noteToUpdate.setNom(updatedNote.getNom());
            noteToUpdate.setDescription(updatedNote.getDescription());
            noteToUpdate.setDate(updatedNote.getDate());
            noteToUpdate.setPriorite(updatedNote.getPriorite());
            noteToUpdate.setPhotoPath(updatedNote.getPhotoPath());
        }
    }

    public void deleteNote(int position) {
        if (position >= 0 && position < notes.size()) {
            notes.remove(position);
        }
    }

    public List<Note> getNotes() {
        return notes;
    }

    public Note getNote(int position) {
        return notes.get(position);
    }

    public int getTotalNotes() {
        return notes.size();
    }

    // Méthode pour obtenir les statistiques par priorité
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("Haute", 0);
        stats.put("Moyenne", 0);
        stats.put("Basse", 0);

        for (Note note : notes) {
            String priorite = note.getPriorite();
            stats.put(priorite, stats.get(priorite) + 1);
        }

        return stats;
    }
}