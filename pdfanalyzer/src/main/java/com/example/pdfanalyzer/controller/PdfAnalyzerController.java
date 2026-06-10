package com.example.pdfanalyzer.controller;

import com.example.pdfanalyzer.dto.PdfAnalysisRequest;
import com.example.pdfanalyzer.dto.PdfAnalysisResponse;
import com.example.pdfanalyzer.exception.PdfAnalysisException;
import com.example.pdfanalyzer.service.GeminiService;
import com.example.pdfanalyzer.service.PdfDownloadService;
import com.example.pdfanalyzer.service.PdfExtractionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.net.URI;

@Controller
@RequiredArgsConstructor
@Slf4j
public class PdfAnalyzerController {

    private final PdfDownloadService downloadService;
    private final PdfExtractionService extractionService;
    private final GeminiService geminiService;

    @GetMapping("/")
    public String showHomepage(Model model) {
        model.addAttribute("analysisRequest", new PdfAnalysisRequest());
        return "index";
    }

    @PostMapping("/analyze")
    public String analyzePdf(
            @ModelAttribute("analysisRequest") PdfAnalysisRequest analysisRequest,
            Model model) {

        String urlString = analysisRequest.getUrl();

        log.info("Received PDF analysis request: {}", urlString);

        // Basic validation
        if (urlString == null || urlString.trim().isEmpty()) {
            model.addAttribute("error", "Please enter a PDF URL.");
            return "index";
        }

        try {
            URI.create(urlString).toURL();
        } catch (Exception e) {
            model.addAttribute("error", "Please enter a valid URL.");
            return "index";
        }

        try {

            // Step 1: Download PDF
            byte[] pdfBytes = downloadService.downloadPdf(urlString);

            // Step 2: Extract text
            String extractedText = extractionService.extractText(pdfBytes);

            // Step 3: Analyze using Gemini
            PdfAnalysisResponse result =
                    geminiService.analyzeText(extractedText);

            // Step 4: Send result to UI
            model.addAttribute("result", result);

            log.info("PDF analysis completed successfully");

        } catch (PdfAnalysisException e) {

            log.error("PDF analysis failed: {}", e.getMessage(), e);

            model.addAttribute("error", e.getMessage());

        } catch (Exception e) {

            log.error("Unexpected error occurred", e);

            model.addAttribute(
                    "error",
                    "Something went wrong. Please try again later."
            );
        }

        return "index";
    }
}