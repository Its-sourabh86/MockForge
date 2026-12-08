package com.interviewer.resume.service;

import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

/**
 * Validates resume uploads (<= 2 MB, PDF/DOCX/TXT) and extracts normalized plain text.
 */
@Component
public class ResumeTextExtractor {

    public static final long MAX_FILE_SIZE_BYTES = 2L * 1024 * 1024;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain",
            "application/octet-stream");

    public String extract(String originalFilename, String contentType, byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Resume file must not be empty");
        }
        if (bytes.length > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Resume file must be at most 2 MB");
        }

        FileType fileType = resolveFileType(originalFilename, contentType);
        String rawText = switch (fileType) {
            case PDF -> extractPdf(bytes);
            case DOCX -> extractDocx(bytes);
            case TXT -> new String(bytes, StandardCharsets.UTF_8);
        };

        String normalized = normalize(rawText);
        if (normalized.isBlank()) {
            throw new BadRequestException(
                    ErrorCode.VALIDATION_ERROR,
                    "Could not extract readable text from resume. Please upload a text-based PDF, DOCX, or TXT file.");
        }
        return normalized;
    }

    private FileType resolveFileType(String filename, String contentType) {
        String lowerName = filename == null ? "" : filename.toLowerCase(Locale.ROOT).trim();
        String lowerType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();

        if (!lowerType.isEmpty() && !ALLOWED_CONTENT_TYPES.contains(lowerType)) {
            throw new BadRequestException(
                    ErrorCode.VALIDATION_ERROR,
                    "Unsupported file type. Only PDF, DOCX, and TXT resumes are allowed.");
        }

        if (lowerName.endsWith(".pdf") || "application/pdf".equals(lowerType)) {
            return FileType.PDF;
        }
        if (lowerName.endsWith(".docx")
                || "application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(lowerType)) {
            return FileType.DOCX;
        }
        if (lowerName.endsWith(".txt") || "text/plain".equals(lowerType)) {
            return FileType.TXT;
        }

        throw new BadRequestException(
                ErrorCode.VALIDATION_ERROR,
                "Unsupported file type. Only PDF, DOCX, and TXT resumes are allowed.");
    }

    private String extractPdf(byte[] bytes) {
        try (PDDocument document = Loader.loadPDF(bytes)) {
            return new PDFTextStripper().getText(document);
        } catch (IOException ex) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Invalid or corrupted PDF file");
        }
    }

    private String extractDocx(byte[] bytes) {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(bytes));
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        } catch (IOException ex) {
            throw new BadRequestException(ErrorCode.VALIDATION_ERROR, "Invalid or corrupted DOCX file");
        }
    }

    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("\u0000", "")
                .replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "")
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private enum FileType {
        PDF,
        DOCX,
        TXT
    }
}
