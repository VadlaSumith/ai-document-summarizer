package com.sumith.ai.controller;

import com.sumith.ai.model.SummaryResponse;
import com.sumith.ai.service.SummarizerService;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;
import org.springframework.web.bind.annotation.CrossOrigin;


@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api")
public class DocumentController {

    @Autowired
    private SummarizerService summarizerService;

    @PostMapping(value = "/summarize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SummaryResponse summarizeFile(@RequestPart("file") MultipartFile file) throws IOException {
        PDDocument document = PDDocument.load(file.getInputStream(), MemoryUsageSetting.setupTempFileOnly());
        String text = new PDFTextStripper().getText(document);
        document.close();
        String response = summarizerService.callOllama(text);
        return new SummaryResponse(response, "auto-generated");
    }

    @PostMapping(value = "/summarize-text", consumes = MediaType.APPLICATION_JSON_VALUE)
    public SummaryResponse summarizeText(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        //System.out.println("text in DocumentController:"   +  text);
        String response = summarizerService.callOllama(text);
        return new SummaryResponse(response, "auto-generated");
    }
}
