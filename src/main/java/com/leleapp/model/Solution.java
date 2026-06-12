package com.leleapp.model;

import java.io.Serializable;

public class Solution implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String diseaseId;
    private String title;
    private String handling;
    private String prevention;

    public Solution(String id, String diseaseId, String title, String handling, String prevention) {
        this.id = id;
        this.diseaseId = diseaseId;
        this.title = title;
        this.handling = handling;
        this.prevention = prevention;
    }

    public String getId() {
        return id;
    }

    public String getDiseaseId() {
        return diseaseId;
    }

    public void setDiseaseId(String diseaseId) {
        this.diseaseId = diseaseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getHandling() {
        return handling;
    }

    public void setHandling(String handling) {
        this.handling = handling;
    }

    public String getPrevention() {
        return prevention;
    }

    public void setPrevention(String prevention) {
        this.prevention = prevention;
    }
}
