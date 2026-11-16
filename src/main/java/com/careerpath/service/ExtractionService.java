package com.careerpath.service;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class ExtractionService {

    public String extractText(String filePath) {

        File file =
                new File(filePath);

        if (!file.exists()) {

            System.out.println(
                    "Transcript file not found: "
                    + filePath
            );

            return null;
        }

        try (
            PDDocument document =
                    Loader.loadPDF(file)
        ) {

            PDFTextStripper stripper =
                    new PDFTextStripper();

            return stripper.getText(document);

        } catch (IOException e) {

            e.printStackTrace();

            return null;
        }
    }
}