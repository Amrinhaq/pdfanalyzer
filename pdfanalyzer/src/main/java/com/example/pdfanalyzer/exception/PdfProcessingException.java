package com.example.pdfanalyzer.exception;

public class PdfProcessingException extends PdfAnalysisException {

    public PdfProcessingException(String message) {
        super(message);
    }

    public PdfProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}