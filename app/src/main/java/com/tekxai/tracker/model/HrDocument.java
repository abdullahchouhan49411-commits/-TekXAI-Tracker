package com.tekxai.tracker.model;

public class HrDocument {
    public int id;
    public String title;
    public String category;
    public String content;

    public HrDocument() {}
    public HrDocument(int id, String title, String category, String content) {
        this.id=id; this.title=title; this.category=category; this.content=content;
    }
    public int getId() { return id; } public void setId(int v) { id=v; }
    public String getTitle() { return title; } public void setTitle(String v) { title=v; }
    public String getCategory() { return category; } public void setCategory(String v) { category=v; }
    public String getContent() { return content; } public void setContent(String v) { content=v; }
}
