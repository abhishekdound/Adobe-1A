package com.ABD.LEARN.Model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List; /**
 * Individual heading item in the outline - matches your Python structure
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class HeadingItem {

    @JsonProperty("page")
    private Integer page;

    @JsonProperty("level")
    private String level; // H1, H2, H3

    @JsonProperty("text")
    private String text;

    @JsonProperty("pages")
    private List<Integer> pages; // For multi-page headings

    @JsonProperty("page_range")
    private String pageRange; // e.g., "2-5"

    // Constructors
    public HeadingItem() {}

    public HeadingItem(Integer page, String level, String text) {
        this.page = page;
        this.level = level;
        this.text = text;
    }

    // Getters and setters
    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public List<Integer> getPages() { return pages; }
    public void setPages(List<Integer> pages) { this.pages = pages; }

    public String getPageRange() { return pageRange; }
    public void setPageRange(String pageRange) { this.pageRange = pageRange; }

    @Override
    public String toString() {
        return "HeadingItem{" +
                "page=" + page +
                ", level='" + level + '\'' +
                ", text='" + text + '\'' +
                ", pages=" + pages +
                ", pageRange='" + pageRange + '\'' +
                '}';
    }
}
