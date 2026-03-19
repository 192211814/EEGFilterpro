package com.simats.eegfilterpro;

public class Study {
    private int id;
    private String title;
    private String creationDate;

    public Study(int id, String title, String creationDate) {
        this.id = id;
        this.title = title;
        this.creationDate = creationDate;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCreationDate() {
        return creationDate;
    }
}