package com.cvmatch.api.cv;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

@Service
public class TextExtractionService {

    public String extract(String contentType, byte[] bytes) {
        try {
            if (contentType == null) contentType = "";

            if (contentType.equalsIgnoreCase("application/pdf") || looksLikePdf(bytes)) {
                return extractPdf(bytes);
            }

            if (contentType.equalsIgnoreCase("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                    || looksLikeDocx(bytes)) {
                return extractDocx(bytes);
            }

            throw new IllegalArgumentException("Unsupported file type. Please upload PDF or DOCX.");
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Text extraction failed: " + e.getMessage());
        }
    }

    private String extractPdf(byte[] bytes) throws Exception {
        try (PDDocument document = PDDocument.load(bytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return safeClean(stripper.getText(document));
        }
    }

    private String extractDocx(byte[] bytes) throws Exception {
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes));
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            return safeClean(extractor.getText());
        }
    }

    private boolean looksLikePdf(byte[] bytes) {
        if (bytes == null || bytes.length < 4) return false;
        return bytes[0] == 0x25 && bytes[1] == 0x50 && bytes[2] == 0x44 && bytes[3] == 0x46; // %PDF
    }

    private boolean looksLikeDocx(byte[] bytes) {
        if (bytes == null || bytes.length < 2) return false;
        return bytes[0] == 0x50 && bytes[1] == 0x4B; // PK (zip)
    }

    private String safeClean(String s) {
        if (s == null) return "";
        return s.replace("\u0000", " ").trim();
    }
}
