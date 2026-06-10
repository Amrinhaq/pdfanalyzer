package com.example.pdfanalyzer.service;

import com.example.pdfanalyzer.dto.PdfAnalysisResponse;
import com.example.pdfanalyzer.exception.ExternalServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
@Slf4j
public class GeminiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    public GeminiService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    public PdfAnalysisResponse analyzeText(String text) {

        if (apiKey == null || apiKey.isBlank()) {
            throw new ExternalServiceException(
                    "Gemini API key is not configured."
            );
        }

        try {

            String prompt = """
                    You are a professional PDF Analyzer and research assistant. "
                                        + "Analyze the following text extracted from a PDF document and extract the requested metadata. "
                                        + "Provide the document title, authors, document type, a concise summary, and the key takeaway. "
                                        + "Document Text:\\n\\n""" + text;

            Map<String, Object> requestBody = Map.of(
                    "contents",
                    new Object[]{
                            Map.of(
                                    "parts",
                                    new Object[]{

                                            "documentType", Map.of("type", "STRING", "description", "Category of document: Research Paper, Business Report, Invoice, Resume, User Manual, etc."),
                                            "title", Map.of("type", "STRING", "description", "The official title of the document"),
                                            "authors", Map.of("type", "ARRAY", "items", Map.of("type", "STRING"), "description", "List of authors or contributors"),
                                            "summary", Map.of("type", "STRING", "description", "Concise executive summary"),
                                            "keyTakeaway", Map.of("type", "STRING", "description", "The main point or takeaway")
                                    }
                            )
                    }
            );

            String response = restClient.post()
                    .uri(apiUrl + "?key=" + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);

            String resultText = root
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            return objectMapper.readValue(
                    resultText,
                    PdfAnalysisResponse.class
            );

        } catch (Exception e) {

            log.error("Gemini API error", e);

            throw new ExternalServiceException(
                    "Failed to analyze document using Gemini.",
                    e
            );
        }
    }
}