package com.example.pdfanalyzer.exception;

public class ExternalServiceException extends PdfAnalysisException {

    public ExternalServiceException(String message) {
        super(message);
    }

    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}