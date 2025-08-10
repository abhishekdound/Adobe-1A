package com.ABD.LEARN.Model;

import com.fasterxml.jackson.annotation.JsonInclude; /**
 * Processing result wrapper with metadata
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProcessingResult {

    private String status;
    private String message;
    private PDFOutline data;
    private Long processingTimeMs;
    private String timestamp;

    // Constructors
    public ProcessingResult() {}

    public ProcessingResult(String status, String message, PDFOutline data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = java.time.Instant.now().toString();
    }

    // Getters and setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public PDFOutline getData() { return data; }
    public void setData(PDFOutline data) { this.data = data; }

    public Long getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(Long processingTimeMs) { this.processingTimeMs = processingTimeMs; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
