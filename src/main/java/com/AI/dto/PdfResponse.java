package com.AI.dto;



public class PdfResponse {

    private String fileName;
    private String extractedText;

    

    public PdfResponse(
            String fileName,
            String extractedText) {

        this.fileName = fileName;
        this.extractedText = extractedText;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}