package com.AI.controller;

import com.AI.dto.PdfResponse;
import com.AI.service.PdfService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private final PdfService pdfService;

    public PdfController(
            PdfService pdfService) {

        this.pdfService = pdfService;
    }

    @PostMapping("/upload")
    public PdfResponse uploadPdf(
            @RequestParam("file")
            MultipartFile file)
            throws Exception {

        String text =
                pdfService.uploadPdf(file);

        return new PdfResponse(
                file.getOriginalFilename(),
                text);
    }
}