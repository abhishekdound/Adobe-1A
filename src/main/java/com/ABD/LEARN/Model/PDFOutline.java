package com.ABD.LEARN.Model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Main PDF outline structure - matches your Python output format exactly
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PDFOutline {

    @JsonProperty("file")
    private String file;

    @JsonProperty("title")
    private String title;

    @JsonProperty("outline")
    private List<HeadingItem> outline;

    // Constructors
    public PDFOutline() {}

    public PDFOutline(String file, String title, List<HeadingItem> outline) {
        this.file = file;
        this.title = title;
        this.outline = outline;
    }

    // Getters and setters
    public String getFile() { return file; }
    public void setFile(String file) { this.file = file; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<HeadingItem> getOutline() { return outline; }
    public void setOutline(List<HeadingItem> outline) { this.outline = outline; }

    @Override
    public String toString() {
        return "PDFOutline{" +
                "file='" + file + '\'' +
                ", title='" + title + '\'' +
                ", outline=" + outline +
                '}';
    }
}

