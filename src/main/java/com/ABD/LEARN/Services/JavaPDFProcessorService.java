package com.ABD.LEARN.Services;

import com.ABD.LEARN.Model.PDFOutline;
import com.ABD.LEARN.Model.HeadingItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.PDFTextStripperByArea;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.pdfbox.pdmodel.PDDocument;


import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class JavaPDFProcessorService {

    private static final Logger logger = LoggerFactory.getLogger(JavaPDFProcessorService.class);

    private final Map<String, String> batchJobs = new ConcurrentHashMap<>();
    private final Map<String, List<PDFOutline>> batchResults = new ConcurrentHashMap<>();

    // Statistics
    private long totalProcessed = 0;
    private long totalProcessingTime = 0;

    /**
     * Process a single PDF file - main processing method
     */
    public PDFOutline processPDF(MultipartFile file) throws Exception {
        long startTime = System.currentTimeMillis();

        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            logger.info("Processing PDF: {}", file.getOriginalFilename());

            // Extract text content
            PDFTextStripper textStripper = new PDFTextStripper();
            String fullText = textStripper.getText(document);

            // Extract title from first page
            String title = extractTitle(document);

            // Extract headings and outline
            List<HeadingItem> outline = extractOutline(document, fullText);

            long processingTime = System.currentTimeMillis() - startTime;

            // Update statistics
            totalProcessed++;
            totalProcessingTime += processingTime;

            logger.info("Successfully processed {} in {}ms",
                    file.getOriginalFilename(), processingTime);

            return new PDFOutline(file.getOriginalFilename(), title, outline);

        } catch (Exception e) {
            logger.error("Error processing PDF {}: {}", file.getOriginalFilename(), e.getMessage());
            throw new Exception("Failed to process PDF: " + e.getMessage());
        }
    }
    // Add to JavaPDFProcessorService.java
    private List<HeadingItem> extractHeadingsAdvanced(PDDocument document) throws IOException {
        List<HeadingItem> headings = new ArrayList<>();

        // Use PDFBox's advanced text extraction with position information
        for (int pageNum = 1; pageNum <= document.getNumberOfPages(); pageNum++) {
            PDFTextStripperByArea stripper = new PDFTextStripperByArea();
            // Extract text with formatting information
            // This is where we replicate your Python BeautifulSoup logic
        }

        return headings;
    }

    /**
     * Extract title from the first page using text analysis
     */
    private String extractTitle(PDDocument document) throws IOException {
        if (document.getNumberOfPages() == 0) {
            return "Untitled Document";
        }

        PDFTextStripper textStripper = new PDFTextStripper();
        textStripper.setStartPage(1);
        textStripper.setEndPage(1);
        String firstPageText = textStripper.getText(document);

        // Split into lines and find potential titles
        String[] lines = firstPageText.split("\n");
        List<String> candidateLines = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (line.length() > 3 && line.length() < 200) {
                // Skip lines that are likely not titles
                if (!isLikelyTitle(line)) {
                    continue;
                }
                candidateLines.add(line);
            }
        }

        // Return the first valid candidate or build from multiple lines
        if (!candidateLines.isEmpty()) {
            // If first line looks like a complete title, use it
            String firstCandidate = candidateLines.get(0);
            if (firstCandidate.length() > 10) {
                return firstCandidate;
            }

            // Otherwise, combine first few lines
            return candidateLines.stream()
                    .limit(3)
                    .collect(Collectors.joining(" "))
                    .trim();
        }

        return "Untitled Document";
    }

    /**
     * Check if a line is likely to be a title
     */
    private boolean isLikelyTitle(String line) {
        // Skip page numbers, dates, and common footer text
        if (line.matches("^\\d+$") ||
                line.matches(".*Page \\d+.*") ||
                line.matches(".*Copyright.*") ||
                line.matches(".*©.*") ||
                line.toLowerCase().contains("version")) {
            return false;
        }

        // Skip lines with mostly special characters
        if (line.matches("^[.\\-_\\s]+$")) {
            return false;
        }

        return true;
    }

    /**
     * Extract outline/headings from PDF
     */
    private List<HeadingItem> extractOutline(PDDocument document, String fullText) throws IOException {
        List<HeadingItem> headings = new ArrayList<>();
        int totalPages = document.getNumberOfPages();

        // Process each page to find headings
        for (int pageNum = 1; pageNum <= totalPages; pageNum++) {
            List<HeadingItem> pageHeadings = extractHeadingsFromPage(document, pageNum, totalPages);
            headings.addAll(pageHeadings);
        }

        // Filter and deduplicate headings
        headings = filterAndDeduplicateHeadings(headings, totalPages);

        return headings;
    }

    /**
     * Extract headings from a specific page
     */
    private List<HeadingItem> extractHeadingsFromPage(PDDocument document, int pageNum, int totalPages) throws IOException {
        List<HeadingItem> headings = new ArrayList<>();

        PDFTextStripper textStripper = new PDFTextStripper();
        textStripper.setStartPage(pageNum);
        textStripper.setEndPage(pageNum);
        String pageText = textStripper.getText(document);

        String[] lines = pageText.split("\n");

        for (String line : lines) {
            line = line.trim();

            if (isValidHeading(line)) {
                String level = determineHeadingLevel(line);

                // Adjust page number based on total pages
                int adjustedPage = adjustPageNumber(pageNum, totalPages);

                HeadingItem heading = new HeadingItem(adjustedPage, level, line);
                headings.add(heading);
            }
        }

        return headings;
    }

    /**
     * Check if a line is a valid heading
     */
    private boolean isValidHeading(String line) {
        // Skip empty or very short content
        if (line == null || line.length() < 3) {
            return false;
        }

        // Skip pure numbers and dots
        if (line.matches("^[0-9]+$") || line.matches("^[.\\-_\\s]+$")) {
            return false;
        }

        // Skip common footer/header patterns
        String[] skipPatterns = {
                "(?i)page \\d+ of \\d+",
                "(?i)version \\d+",
                "(?i)copyright",
                "(?i)©",
                "(?i)international software testing qualifications board",
                "(?i)istqb",
                "(?i)may \\d+, \\d+"
        };

        for (String pattern : skipPatterns) {
            if (line.matches(pattern)) {
                return false;
            }
        }

        // Must be longer than 4 characters and have no more than 2 digits
        if (line.length() <= 4) {
            return false;
        }

        long digitCount = line.chars().filter(Character::isDigit).count();
        if (digitCount > 2) {
            return false;
        }

        // Check for heading patterns
        return isHeadingPattern(line);
    }

    /**
     * Check if line matches heading patterns
     */
    private boolean isHeadingPattern(String line) {
        // Numbered headings: "1. Introduction", "A. Overview", "I. Chapter"
        if (line.matches("^(\\d+|[A-Z]|[IVXLCDM]+)[.)]\\s+.+")) {
            return true;
        }

        // Title case headings (most words capitalized)
        String[] words = line.split("\\s+");
        if (words.length >= 2) {
            long capitalizedWords = Arrays.stream(words)
                    .filter(word -> word.length() > 0 && Character.isUpperCase(word.charAt(0)))
                    .count();

            return (double) capitalizedWords / words.length >= 0.6;
        }

        // All caps short headings
        if (line.length() < 50 && line.equals(line.toUpperCase()) &&
                line.chars().anyMatch(Character::isLetter)) {
            return true;
        }

        return false;
    }

    /**
     * Determine heading level based on content analysis
     */
    private String determineHeadingLevel(String line) {
        // H1: Main chapters, numbered sections, or all caps
        if (line.matches("^(\\d+|[IVXLCDM]+)[.)]\\s+.+") ||
                (line.equals(line.toUpperCase()) && line.length() < 50)) {
            return "H1";
        }

        // H2: Subsections with letters or complex numbering
        if (line.matches("^[A-Z][.)]\\s+.+") ||
                line.matches("^\\d+\\.\\d+\\s+.+")) {
            return "H2";
        }

        // H3: Everything else
        return "H3";
    }

    /**
     * Adjust page numbers according to the logic in your Python script
     */
    private int adjustPageNumber(int pageNum, int totalPages) {
        if (totalPages == 1) {
            return 0;
        } else if (totalPages > 1 && pageNum > 1) {
            return pageNum - 1;
        }
        return pageNum;
    }

    /**
     * Filter and deduplicate headings similar to your Python logic
     */
    private List<HeadingItem> filterAndDeduplicateHeadings(List<HeadingItem> headings, int totalPages) {
        // Remove headings from page 1 if multi-page document
        if (totalPages > 1) {
            headings = headings.stream()
                    .filter(h -> h.getPage() == null || h.getPage() > 0)
                    .collect(Collectors.toList());
        }

        // Group by text and level to find duplicates
        Map<String, List<HeadingItem>> grouped = headings.stream()
                .collect(Collectors.groupingBy(h -> h.getText() + "_" + h.getLevel()));

        List<HeadingItem> deduplicated = new ArrayList<>();

        for (Map.Entry<String, List<HeadingItem>> entry : grouped.entrySet()) {
            List<HeadingItem> group = entry.getValue();

            // Skip if appears more than 2 times
            if (group.size() > 2) {
                continue;
            }

            if (group.size() == 1) {
                deduplicated.add(group.get(0));
            } else {
                // Merge page information for duplicates
                HeadingItem merged = group.get(0);
                List<Integer> pages = group.stream()
                        .map(HeadingItem::getPage)
                        .filter(Objects::nonNull)
                        .distinct()
                        .sorted()
                        .collect(Collectors.toList());

                if (pages.size() > 1) {
                    merged.setPages(pages);
                    merged.setPageRange(pages.get(0) + "-" + pages.get(pages.size() - 1));
                }

                deduplicated.add(merged);
            }
        }

        return deduplicated;
    }

    /**
     * Process multiple PDFs asynchronously
     */
    public String processBatchAsync(List<MultipartFile> files) {
        String jobId = UUID.randomUUID().toString();
        batchJobs.put(jobId, "PROCESSING");

        CompletableFuture.runAsync(() -> {
            try {
                List<PDFOutline> results = new ArrayList<>();

                for (MultipartFile file : files) {
                    try {
                        PDFOutline result = processPDF(file);
                        results.add(result);
                    } catch (Exception e) {
                        logger.error("Error processing file in batch: {}", e.getMessage());
                        PDFOutline errorResult = new PDFOutline();
                        errorResult.setFile(file.getOriginalFilename());
                        errorResult.setTitle("Error Processing Document");
                        errorResult.setOutline(new ArrayList<>());
                        results.add(errorResult);
                    }
                }

                batchResults.put(jobId, results);
                batchJobs.put(jobId, "COMPLETED");

                logger.info("Batch job {} completed successfully", jobId);

            } catch (Exception e) {
                logger.error("Batch job {} failed: {}", jobId, e.getMessage());
                batchJobs.put(jobId, "FAILED");
            }
        });

        return jobId;
    }

    /**
     * Get batch processing status
     */
    public Map<String, Object> getBatchStatus(String jobId) {
        String status = batchJobs.getOrDefault(jobId, "NOT_FOUND");
        Map<String, Object> response = new HashMap<>();
        response.put("jobId", jobId);
        response.put("status", status);
        response.put("timestamp", System.currentTimeMillis());

        if ("COMPLETED".equals(status)) {
            List<PDFOutline> results = batchResults.get(jobId);
            response.put("totalFiles", results != null ? results.size() : 0);
        }

        return response;
    }

    /**
     * Get batch processing results
     */
    public List<PDFOutline> getBatchResults(String jobId) {
        return batchResults.get(jobId);
    }

    /**
     * Get processing statistics
     */
    public Map<String, Object> getProcessingStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProcessed", totalProcessed);
        stats.put("averageProcessingTimeMs",
                totalProcessed > 0 ? totalProcessingTime / totalProcessed : 0);
        stats.put("activeJobs", batchJobs.size());
        stats.put("uptime", System.currentTimeMillis());
        stats.put("challenge", "Adobe 1a - Pure Java Implementation");
        return stats;
    }
}
