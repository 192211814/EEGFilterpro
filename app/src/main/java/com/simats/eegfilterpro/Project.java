package com.simats.eegfilterpro;

public class Project {
    private int id;
    private String title;
    private String metadata;

    public Project(int id, String title, String metadata) {
        this.id = id;
        this.title = title;
        this.metadata = metadata;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMetadata() {
        return metadata;
    }
}