package com.project.reimbursement.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OCRService {

    private final Tesseract tesseract;

    public OCRService() {
        this.tesseract = new Tesseract();
        // Set the path to tessdata folder if needed
        // this.tesseract.setDatapath("/path/to/tessdata");
    }

    // ── Extract text from receipt image using OCR ───────────────────────────
    public String extractTextFromReceipt(MultipartFile file) throws Exception {
        // Save file temporarily
        File tempFile = File.createTempFile("receipt_", ".jpg");
        file.transferTo(tempFile);

        try {
            String extractedText = tesseract.doOCR(tempFile);
            return extractedText;
        } catch (TesseractException e) {
            throw new RuntimeException("OCR processing failed: " + e.getMessage());
        } finally {
            // Clean up temp file
            tempFile.delete();
        }
    }

    // ── Parse receipt data (amount, date, vendor) from OCR text ──────────────
    public Map<String, String> parseReceiptData(String ocrText) {
        Map<String, String> data = new HashMap<>();

        // Extract amount (looks for currency symbols followed by numbers)
        String amountPattern = "[$₹€]?\\s*([0-9]+[.,][0-9]{2})";
        Pattern amountRegex = Pattern.compile(amountPattern);
        Matcher amountMatcher = amountRegex.matcher(ocrText);
        if (amountMatcher.find()) {
            data.put("amount", amountMatcher.group(1).replace(",", ""));
        }

        // Extract date (various formats)
        String datePattern = "(?:\\d{1,2}[-/]\\d{1,2}[-/]\\d{2,4})|(?:\\d{4}[-/]\\d{1,2}[-/]\\d{1,2})";
        Pattern dateRegex = Pattern.compile(datePattern);
        Matcher dateMatcher = dateRegex.matcher(ocrText);
        if (dateMatcher.find()) {
            data.put("date", dateMatcher.group(0));
        }

        // Extract vendor name (usually on first or second line, all caps)
        String[] lines = ocrText.split("\\n");
        if (lines.length > 0) {
            String vendor = lines[0].trim();
            // Clean up and limit vendor name
            vendor = vendor.replaceAll("[^a-zA-Z0-9\\s]", "").trim();
            if (vendor.length() > 50) {
                vendor = vendor.substring(0, 50);
            }
            if (!vendor.isEmpty()) {
                data.put("vendor", vendor);
            }
        }

        // Extract tax/total (looks for "Total" or "TOTAL")
        String totalPattern = "(?i)(total|sum|amount\\s*due)[:\\s]*[$₹€]?\\s*([0-9]+[.,][0-9]{2})";
        Pattern totalRegex = Pattern.compile(totalPattern);
        Matcher totalMatcher = totalRegex.matcher(ocrText);
        if (totalMatcher.find()) {
            data.put("total", totalMatcher.group(2).replace(",", ""));
        }

        // Store raw OCR text for reference
        data.put("rawText", ocrText);

        return data;
    }

    // ── Full workflow: upload, OCR, parse ───────────────────────────────────
    public Map<String, String> processReceipt(MultipartFile file) throws Exception {
        // Extract text
        String ocrText = extractTextFromReceipt(file);

        // Parse data
        return parseReceiptData(ocrText);
    }
}
