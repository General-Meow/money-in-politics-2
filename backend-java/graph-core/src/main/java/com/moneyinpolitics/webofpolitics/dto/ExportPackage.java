package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * DTO: Publication export package for journalists (Epic 2)
 */
public class ExportPackage {
    private String format;
    private List<String> exportFiles;
    private Metadata metadata;
    
    // Getters and setters
    
    public ExportPackage() {}
}

class Metadata {
    private String exportTimestamp;
    private java.util.Map<String, Object> filterSettings;
    private boolean gdprSafe;
    
    // Getters and setters
}
