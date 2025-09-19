package com.splitwise.service;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for OCR (Optical Character Recognition) functionality
 * Extracts text from bill images and parses expense information
 */
public class OCRService {
    
    private static final Logger logger = LoggerFactory.getLogger(OCRService.class);
    private final ITesseract tesseract;
    
    // Regex patterns for extracting amounts and information
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("\\$?([0-9]+(?:\\.[0-9]{2})?)");
    private static final Pattern TOTAL_PATTERN = Pattern.compile("(?i)(total|amount|sum|due):?\\s*\\$?([0-9]+(?:\\.[0-9]{2})?)");
    
    public OCRService() {
        this.tesseract = new Tesseract();
        // Set the path to tessdata directory (adjust as needed)
        tesseract.setDatapath("tessdata");
        tesseract.setLanguage("eng");
    }
    
    /**
     * Extract text from an image file
     */
    public String extractText(File imageFile) throws TesseractException {
        logger.info("Extracting text from image: {}", imageFile.getName());
        return tesseract.doOCR(imageFile);
    }
    
    /**
     * Extract text from a BufferedImage
     */
    public String extractText(BufferedImage image) throws TesseractException {
        logger.info("Extracting text from BufferedImage");
        return tesseract.doOCR(image);
    }
    
    /**
     * Parse expense information from extracted text
     */
    public ExpenseInfo parseExpenseInfo(String extractedText) {
        logger.info("Parsing expense information from extracted text");
        
        ExpenseInfo info = new ExpenseInfo();
        info.setRawText(extractedText);
        
        // Extract total amount
        BigDecimal totalAmount = extractTotalAmount(extractedText);
        info.setAmount(totalAmount);
        
        // Extract description (first line or common patterns)
        String description = extractDescription(extractedText);
        info.setDescription(description);
        
        // Extract currency
        String currency = extractCurrency(extractedText);
        info.setCurrency(currency);
        
        logger.info("Parsed expense info: amount={}, currency={}, description={}", 
                   totalAmount, currency, description);
        
        return info;
    }
    
    /**
     * Process a bill image and return parsed expense information
     */
    public ExpenseInfo processBillImage(File imageFile) throws IOException, TesseractException {
        logger.info("Processing bill image: {}", imageFile.getName());
        
        // Extract text using OCR
        String extractedText = extractText(imageFile);
        
        // Parse the extracted text
        return parseExpenseInfo(extractedText);
    }
    
    /**
     * Extract total amount from text
     */
    private BigDecimal extractTotalAmount(String text) {
        // First try to find "total" or similar keywords
        Matcher totalMatcher = TOTAL_PATTERN.matcher(text);
        if (totalMatcher.find()) {
            try {
                return new BigDecimal(totalMatcher.group(2));
            } catch (NumberFormatException e) {
                logger.warn("Failed to parse total amount: {}", totalMatcher.group(2));
            }
        }
        
        // If no total found, look for the largest amount
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(text);
        BigDecimal maxAmount = BigDecimal.ZERO;
        
        while (amountMatcher.find()) {
            try {
                BigDecimal amount = new BigDecimal(amountMatcher.group(1));
                if (amount.compareTo(maxAmount) > 0) {
                    maxAmount = amount;
                }
            } catch (NumberFormatException e) {
                logger.warn("Failed to parse amount: {}", amountMatcher.group(1));
            }
        }
        
        return maxAmount;
    }
    
    /**
     * Extract description from text
     */
    private String extractDescription(String text) {
        String[] lines = text.split("\\n");
        
        // Look for common bill patterns
        for (String line : lines) {
            line = line.trim();
            if (line.length() > 5 && 
                !line.matches(".*\\$?[0-9]+(?:\\.[0-9]{2})?.*") && // Not just numbers
                !line.toLowerCase().contains("total") &&
                !line.toLowerCase().contains("amount") &&
                !line.toLowerCase().contains("date")) {
                return line;
            }
        }
        
        // Fallback to first non-empty line
        for (String line : lines) {
            if (line.trim().length() > 0) {
                return line.trim();
            }
        }
        
        return "Bill Expense";
    }
    
    /**
     * Extract currency from text
     */
    private String extractCurrency(String text) {
        if (text.contains("$")) {
            return "USD";
        } else if (text.contains("€")) {
            return "EUR";
        } else if (text.contains("£")) {
            return "GBP";
        } else if (text.contains("₹")) {
            return "INR";
        } else if (text.contains("¥")) {
            return "JPY";
        }
        
        return "USD"; // Default currency
    }
    
    /**
     * Data class for parsed expense information
     */
    public static class ExpenseInfo {
        private String rawText;
        private BigDecimal amount;
        private String currency;
        private String description;
        
        // Getters and Setters
        public String getRawText() {
            return rawText;
        }
        
        public void setRawText(String rawText) {
            this.rawText = rawText;
        }
        
        public BigDecimal getAmount() {
            return amount;
        }
        
        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
        
        public String getCurrency() {
            return currency;
        }
        
        public void setCurrency(String currency) {
            this.currency = currency;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        @Override
        public String toString() {
            return "ExpenseInfo{" +
                    "amount=" + amount +
                    ", currency='" + currency + '\'' +
                    ", description='" + description + '\'' +
                    '}';
        }
    }
}
