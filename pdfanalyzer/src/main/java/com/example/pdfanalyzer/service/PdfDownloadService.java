package com.example.pdfanalyzer.service;

import com.example.pdfanalyzer.exception.ExternalServiceException;
import com.example.pdfanalyzer.exception.InvalidInputException;
import com.example.pdfanalyzer.exception.PdfProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
@Slf4j
public class PdfDownloadService {

    private static final int MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public byte[] downloadPdf(String urlString) {

        try {

            // Google Drive Folder Check
            if (urlString.contains("drive.google.com/drive/folders/")) {
                throw new InvalidInputException(
                        "Google Drive folder links are not supported."
                );
            }

            // Convert Google Drive File URL
            if (urlString.contains("drive.google.com/file/d/")) {
                urlString = convertDriveUrl(urlString);
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlString))
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", "PDF Analyzer")
                    .GET()
                    .build();

            HttpResponse<byte[]> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofByteArray()
                    );

            if (response.statusCode() != 200) {
                throw new ExternalServiceException(
                        "Unable to access the PDF."
                );
            }

            // Content Type Validation
            String contentType = response.headers()
                    .firstValue("Content-Type")
                    .orElse("");

            if (!contentType.toLowerCase().contains("pdf")
                    && !contentType.toLowerCase().contains("octet-stream")) {

                throw new InvalidInputException(
                        "URL does not point to a PDF file."
                );
            }

            // Content Length Validation
            long contentLength = response.headers()
                    .firstValueAsLong("Content-Length")
                    .orElse(-1);

            if (contentLength > MAX_FILE_SIZE_BYTES) {
                throw new PdfProcessingException(
                        "PDF exceeds 10 MB limit."
                );
            }

            byte[] pdfBytes = response.body();

            if (pdfBytes == null || pdfBytes.length == 0) {
                throw new PdfProcessingException(
                        "PDF file is empty."
                );
            }

            if (pdfBytes.length > MAX_FILE_SIZE_BYTES) {
                throw new PdfProcessingException(
                        "PDF exceeds 10 MB limit."
                );
            }

            return pdfBytes;

        } catch (HttpConnectTimeoutException | ConnectException e) {

            throw new ExternalServiceException(
                    "Connection timed out.",
                    e
            );

        } catch (IOException e) {

            throw new ExternalServiceException(
                    "Failed to download PDF.",
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new ExternalServiceException(
                    "Download interrupted.",
                    e
            );
        }
    }

    private String convertDriveUrl(String url) {

        try {

            int startIndex =
                    url.indexOf("/file/d/") + "/file/d/".length();

            int endIndex =
                    url.indexOf("/", startIndex);

            String fileId =
                    url.substring(startIndex, endIndex);

            return "https://drive.google.com/uc?export=download&id="
                    + fileId;

        } catch (Exception e) {

            return url;
        }
    }
}