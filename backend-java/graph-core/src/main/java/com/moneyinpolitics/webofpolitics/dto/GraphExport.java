package com.moneyinpolitics.webofpolitics.dto;

/**
 * GraphExport - export metadata and file content for graph snapshots (Story 2.3)
 */
public class GraphExport {
    private String format;
    private String filename;
    private String content;

    public GraphExport() {}

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
