package com.ABD.LEARN.Controller;

import com.ABD.LEARN.Model.PDFOutline;
import com.ABD.LEARN.Services.JavaPDFProcessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;


@RestController
@RequestMapping("/api/pdf")
//@CrossOrigin(origins = "*")
public class PDFProcessingController {

    private static final Logger logger = LoggerFactory.getLogger(PDFProcessingController.class);

    @Autowired
    private JavaPDFProcessorService pdfProcessorService;

    @PostMapping(value = "/process", consumes = "multipart/form-data")
    public ResponseEntity<?> processPDF(@RequestParam("file") MultipartFile file) {

        long startTime = System.currentTimeMillis();

        try {
            // Validate input
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "No file uploaded"));
            }

            // Validate PDF file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.equals("application/pdf")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "File must be a PDF"));
            }

            logger.info("Processing PDF: {} ({}KB)",
                    file.getOriginalFilename(),
                    file.getSize() / 1024);

            // Process the PDF
            PDFOutline result = pdfProcessorService.processPDF(file);

            long processingTime = System.currentTimeMillis() - startTime;
            logger.info("Successfully processed {} in {}ms",
                    file.getOriginalFilename(), processingTime);

            // Return exact format matching your Python output
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            logger.error("Error processing PDF {}: {}", file.getOriginalFilename(), e.getMessage());

            // Return error in same format as Python script
            PDFOutline errorResult = new PDFOutline();
            errorResult.setFile(file.getOriginalFilename());
            errorResult.setTitle("Error Processing Document");
            errorResult.setOutline(new ArrayList<>());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResult);
        }
    }


    @PostMapping("/batch")
    public ResponseEntity<?> processBatch(@RequestParam("files") List<MultipartFile> files) {

        try {
            if (files.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "No files uploaded"));
            }

            String jobId = pdfProcessorService.processBatchAsync(files);

            return ResponseEntity.ok(Map.of(
                    "jobId", jobId,
                    "status", "PROCESSING",
                    "totalFiles", files.size(),
                    "message", "Batch processing started"
            ));

        } catch (Exception e) {
            logger.error("Error starting batch processing: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/batch/{jobId}/status")
    public ResponseEntity<Map<String, Object>> getBatchStatus(@PathVariable String jobId) {
        Map<String, Object> status = pdfProcessorService.getBatchStatus(jobId);
        return ResponseEntity.ok(status);
    }


    @GetMapping("/batch/{jobId}/results")
    public ResponseEntity<?> getBatchResults(@PathVariable String jobId) {
        List<PDFOutline> results = pdfProcessorService.getBatchResults(jobId);
        if (results != null) {
            return ResponseEntity.ok(results);
        }
        return ResponseEntity.notFound()
                .build();
    }

    /**
     * Health check endpoint for Adobe Challenge monitoring
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Adobe PDF Processing API - Pure Java");
        health.put("challenge", "1a");
        health.put("technology", "Spring Boot + Apache PDFBox");
        health.put("capabilities", Arrays.asList(
                "PDF title extraction",
                "Heading outline generation",
                "Batch processing",
                "Performance optimized"
        ));
        health.put("performance", Map.of(
                "target", "≤10s for 50-page PDF",
                "memory", "≤16GB RAM",
                "cpu", "8 cores optimized"
        ));
        health.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(health);
    }


    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = pdfProcessorService.getProcessingStats();
        return ResponseEntity.ok(stats);
    }


    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> test() {
        Map<String, Object> testResponse = new HashMap<>();
        testResponse.put("message", "Adobe Challenge 1a - PDF Processing API");
        testResponse.put("status", "Ready for PDF processing");
        testResponse.put("endpoints", Arrays.asList(
                "POST /api/pdf/process - Upload and process single PDF",
                "POST /api/pdf/batch - Process multiple PDFs",
                "GET /api/pdf/health - Service health check",
                "GET /api/pdf/stats - Processing statistics"
        ));
        testResponse.put("usage", Map.of(
                "upload", "Send PDF as multipart/form-data with key 'file'",
                "response", "Returns JSON with file, title, and outline fields"
        ));

        return ResponseEntity.ok(testResponse);
    }


    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleMaxUploadSizeExceeded(
            org.springframework.web.multipart.MaxUploadSizeExceededException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", "File size too large. Maximum allowed: 100MB"));
    }
}
