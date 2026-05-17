package com.localfilesearch;

public class SmartCategoryClassifier {

    public String classify(String filename, String content) {
        String text = (filename + " " + content).toLowerCase();

        if (text.contains("diabetes") ||
                text.contains("medical") ||
                text.contains("doctor") ||
                text.contains("accommodation") ||
                text.contains("health") ||
                text.contains("glucose") ||
                text.contains("insulin")) {
            return "Medical / Accessibility";
        }

        if (text.contains("essay") ||
                text.contains("assignment") ||
                text.contains("homework") ||
                text.contains("lecture") ||
                text.contains("class") ||
                text.contains("nyu")) {
            return "School / Academic";
        }

        if (text.contains("research") ||
                text.contains("paper") ||
                text.contains("experiment") ||
                text.contains("analysis") ||
                text.contains("study")) {
            return "Research";
        }

        if (text.contains("resume") ||
                text.contains("internship") ||
                text.contains("cover letter") ||
                text.contains("job")) {
            return "Career";
        }

        if (text.contains("machine learning") ||
                text.contains("neural network") ||
                text.contains("ai") ||
                text.contains("artificial intelligence")) {
            return "AI / Computer Science";
        }

        return "General";
    }
}
