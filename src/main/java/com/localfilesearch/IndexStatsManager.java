package com.localfilesearch;

import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.store.FSDirectory;

import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class IndexStatsManager {

    private final String indexDirectory;
    private final SmartCategoryClassifier classifier =
            new SmartCategoryClassifier();

    public IndexStatsManager(String indexDirectory) {
        this.indexDirectory = indexDirectory;
    }

    public String generateStatsReport() {
        try {
            FSDirectory directory =
                    FSDirectory.open(Paths.get(indexDirectory));

            DirectoryReader reader =
                    DirectoryReader.open(directory);

            int totalFiles =
                    reader.numDocs();

            Map<String, Integer> typeCounts =
                    new HashMap<>();

            Map<String, Integer> categoryCounts =
                    new HashMap<>();

            for (int i = 0; i < reader.maxDoc(); i++) {
                Document doc =
                        reader.document(i);

                String extension =
                        doc.get("extension");

                String filename =
                        doc.get("filename");

                String content =
                        doc.get("content");

                if (extension == null) {
                    extension = "unknown";
                }

                String category =
                        classifier.classify(
                                filename,
                                content
                        );

                typeCounts.put(
                        extension,
                        typeCounts.getOrDefault(extension, 0) + 1
                );

                categoryCounts.put(
                        category,
                        categoryCounts.getOrDefault(category, 0) + 1
                );
            }

            reader.close();

            StringBuilder report =
                    new StringBuilder();

            report.append("INDEX ANALYTICS DASHBOARD\n\n");

            report.append("Total indexed files: ")
                    .append(totalFiles)
                    .append("\n\n");

            report.append("FILE TYPES\n");

            for (String type : typeCounts.keySet()) {
                report.append("• ")
                        .append(type)
                        .append(": ")
                        .append(typeCounts.get(type))
                        .append("\n");
            }

            report.append("\nSMART CATEGORIES\n");

            for (String category : categoryCounts.keySet()) {
                report.append("• ")
                        .append(category)
                        .append(": ")
                        .append(categoryCounts.get(category))
                        .append("\n");
            }

            return report.toString();

        } catch (Exception e) {
            return "Stats error:\n" + e.getMessage();
        }
    }
}
