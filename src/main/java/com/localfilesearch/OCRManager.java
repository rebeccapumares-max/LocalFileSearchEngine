package com.localfilesearch;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;

import java.io.File;
import java.nio.file.Path;

public class OCRManager {

    private final ITesseract tesseract;

    public OCRManager() {
        tesseract = new Tesseract();
        tesseract.setLanguage("eng");
    }

    public String extractText(Path filePath) {
        try {
            return tesseract.doOCR(new File(filePath.toString()));
        } catch (Exception e) {
            return "";
        }
    }
}