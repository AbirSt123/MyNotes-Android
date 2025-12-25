package com.example.gestionnotes.models;

import android.graphics.Color;
import java.io.Serializable;

public class Note implements Serializable {
    private static int idCounter = 1;
    private static final long serialVersionUID = 1L;

    private int id;
    private String nom;
    private String description;
    private String date;
    private String priorite;
    private String photoPath;

    public Note(String nom, String description, String date, String priorite) {
        this.id = idCounter++;
        this.nom = nom;
        this.description = description;
        this.date = date;
        this.priorite = priorite;
        this.photoPath = null;
    }

    // Rest of the class remains the same...
    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getPriorite() {
        return priorite;
    }

    public void setPriorite(String priorite) {
        this.priorite = priorite;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public int getPriorityColor() {
        switch (priorite) {
            case "Haute":
                return Color.parseColor("#E53935");
            case "Moyenne":
                return Color.parseColor("#FB8C00");
            case "Basse":
                return Color.parseColor("#43A047");
            default:
                return Color.parseColor("#2C3E50");
        }
    }
}