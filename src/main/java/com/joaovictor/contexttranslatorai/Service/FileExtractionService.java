package com.joaovictor.contexttranslatorai.Service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class FileExtractionService {

    public String extractText(String fileName, InputStream inputStream) {
        validateFile(fileName);

        try {
            byte[] fileBytes = inputStream.readAllBytes();

            if (fileName.toLowerCase().endsWith(".txt") || fileName.toLowerCase().endsWith(".md")) {
                return new String(fileBytes, StandardCharsets.UTF_8);
            }

            if (fileName.toLowerCase().endsWith(".pdf")) {
                return extractPdfText(fileName, fileBytes);
            }

            throw new IllegalArgumentException("Unsupported file type.");
        } catch (IOException exception) {
            throw new IllegalArgumentException("Could not read uploaded file.", exception);
        }
    }

    private String extractPdfText(String fileName, byte[] fileBytes) {
        ByteArrayResource resource = new ByteArrayResource(fileBytes) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };

        PagePdfDocumentReader reader = new PagePdfDocumentReader(resource);

        List<Document> documents = reader.read();

        return documents.stream()
                .map(Document::getText)
                .reduce("", (currentText, pageText) -> currentText + "\n" + pageText);
    }

    private void validateFile(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name is required.");
        }

        String lowerFileName = fileName.toLowerCase();

        boolean supported = lowerFileName.endsWith(".txt")
                || lowerFileName.endsWith(".md")
                || lowerFileName.endsWith(".pdf");

        if (!supported) {
            throw new IllegalArgumentException("Only .txt, .md and .pdf files are supported.");
        }
    }
}