package com.example.pdfanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PdfAnalysisResponse {

    private String documentType;
    private String title;
    private List<String> authors;
    private String summary;
    private String keyTakeaway;

}
