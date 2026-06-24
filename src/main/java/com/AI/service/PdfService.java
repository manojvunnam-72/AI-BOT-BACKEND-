package com.AI.service;
import java.io.File;
import java.io.IOException;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.AI.entity.DocumentChunk;
import com.AI.repository.DocumentChunkRepository;


@Service
public class PdfService {
	private static final Logger log =
	        LoggerFactory.getLogger(PdfService.class);

    private final ChunkService chunkService;

    private final DocumentChunkRepository
            documentChunkRepository;
    public PdfService(
            ChunkService chunkService,
            DocumentChunkRepository documentChunkRepository) {

        this.chunkService = chunkService;
        this.documentChunkRepository =
                documentChunkRepository;
    }
    @Value("${file.upload-dir}")
    private String uploadDir;

    public String uploadPdf(
            MultipartFile file)
            throws IOException {
    	System.out.println("Upload Dir = " + uploadDir);

        File directory = new File(uploadDir);

        if (!directory.exists()) {
            directory.mkdirs();
        }

        File savedFile =
                new File(
                        directory,
                        file.getOriginalFilename());

        System.out.println("Upload Dir = " + uploadDir);
        System.out.println("File Name = " + file.getOriginalFilename());
        System.out.println("File Size = " + file.getSize());
        System.out.println("Saving To = " + savedFile.getAbsolutePath());

        file.transferTo(savedFile);

        System.out.println("File Exists = " + savedFile.exists());

        PDDocument document =
                Loader.loadPDF(savedFile);

        PDFTextStripper stripper =
                new PDFTextStripper();

        String extractedText =
                stripper.getText(document);
        List<String> chunks =
                chunkService.chunkText(
                        extractedText,
                        1000
                );

        int count = 1;

        for(String chunk : chunks) {

            DocumentChunk entity =
                    new DocumentChunk();

            entity.setFileName(
                    file.getOriginalFilename());

            entity.setChunkNumber(
                    count++);

            entity.setChunkText(
                    chunk);

            documentChunkRepository
                    .save(entity);
        }

        document.close();

        return extractedText;
    }}