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

           PDFTextStripper stripper = new PDFTextStripper();

stripper.setSortByPosition(true);

String extractedText = stripper.getText(document);

System.out.println("===== PDF EXTRACTED TEXT =====");
System.out.println(extractedText);
System.out.println("===== END PDF TEXT =====");

return extractedText;

        } catch (IOException e) {

            e.printStackTrace();

            return null;
        }
    }
}