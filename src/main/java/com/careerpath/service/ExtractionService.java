
package com.careerpath.service;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

public class ExtractionService {

    public String extractText(String filePath) {

        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println(
                "Transcript file not found: " + filePath
            );
            return null;
        }

        try (PDDocument document = Loader.loadPDF(file)) {

            PDFTextStripper stripper = new PDFTextStripper() {

                @Override
                protected void processTextPosition(
                        TextPosition text) {

                    float direction = text.getDir();

                    // Retain horizontal text.
                    // Ignore diagonal watermark text.
                    boolean horizontal =
                            Math.abs(direction) <= 5
                            || Math.abs(direction - 180) <= 5
                            || Math.abs(direction - 360) <= 5;

                    if (horizontal) {
                        super.processTextPosition(text);
                    }
                }
            };

            stripper.setSortByPosition(true);
            stripper.setSuppressDuplicateOverlappingText(true);

            String extractedText =
                    stripper.getText(document);

            System.out.println(
                "===== PDF EXTRACTED TEXT ====="
            );

            System.out.println(extractedText);

            System.out.println(
                "===== END PDF TEXT ====="
            );

            return extractedText;

        } catch (IOException e) {

            System.err.println(
                "Error extracting transcript PDF."
            );

            e.printStackTrace();

            return null;
        }
    }
}
