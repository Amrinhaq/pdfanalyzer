package com.example.pdfanalyzer.service;

import com.example.pdfanalyzer.exception.PdfProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PdfExtractionService {

    private static final int MAX_PAGES = 30;
    private static final int MAX_CHARACTERS = 50000;

    public String extractText(byte[] pdfBytes) {

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            if (document.getNumberOfPages() == 0) {
                throw new PdfProcessingException(
                        "The PDF document is empty."
                );
            }

            PDFTextStripper stripper = new PDFTextStripper();

            stripper.setStartPage(1);
            stripper.setEndPage(
                    Math.min(document.getNumberOfPages(), MAX_PAGES)
            );

            String text = stripper.getText(document);

            if (text == null || text.trim().isEmpty()) {
                throw new PdfProcessingException(
                        "No readable text found. This may be an Empty PDF."
                );
            }

            text = text.replaceAll("\\s+", " ").trim();

            if (text.length() > MAX_CHARACTERS) {
                text = text.substring(0, MAX_CHARACTERS);
            }

            return text;

        } catch (PdfProcessingException e) {
            throw e;

        } catch (Exception e) {

            log.error("Failed to extract PDF text", e);

            throw new PdfProcessingException(
                    "Failed to process PDF document.",
                    e
            );
        }
    }
}