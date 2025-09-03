package com.example.galerie;

public class DataClass {
    private String fileURL;
    private String fileType;
    private String caption;

    public DataClass() {
    }

    public DataClass(String fileURL, String fileType, String caption) {
        this.fileURL = fileURL;
        this.fileType = fileType;
        this.caption = caption;
    }

    public String getFileURL() {
        return fileURL;
    }

    public void setFileURL(String fileURL) {
        this.fileURL = fileURL;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }
}
