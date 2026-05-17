package com.localfilesearch;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.FSDirectory;

import java.awt.Desktop;
import java.io.File;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileSearcher {

    private final String indexDirectory;

    private final List<String> lastResultPaths =
            new ArrayList<>();

    private final SmartCategoryClassifier classifier =
            new SmartCategoryClassifier();

    public FileSearcher(String indexDirectory) {
        this.indexDirectory = indexDirectory;
    }

    public String searchAndReturnResults(
            String queryText,
            String extensionFilter
    ) throws Exception {

        StringBuilder output =
                new StringBuilder();

        lastResultPaths.clear();

        FSDirectory directory =
                FSDirectory.open(Paths.get(indexDirectory));

        DirectoryReader reader =
                DirectoryReader.open(directory);

        IndexSearcher searcher =
                new IndexSearcher(reader);

        String[] fields = {
                "filename",
                "content"
        };

        MultiFieldQueryParser parser =
                new MultiFieldQueryParser(
                        fields,
                        new StandardAnalyzer()
                );

        Query textQuery =
                parser.parse(queryText);

        BooleanQuery.Builder builder =
                new BooleanQuery.Builder();

        builder.add(
                textQuery,
                BooleanClause.Occur.MUST
        );

        if (!extensionFilter.equalsIgnoreCase("all")) {

            Query extensionQuery =
                    new TermQuery(
                            new org.apache.lucene.index.Term(
                                    "extension",
                                    extensionFilter.toLowerCase()
                            )
                    );

            builder.add(
                    extensionQuery,
                    BooleanClause.Occur.MUST
            );
        }

        TopDocs results =
                searcher.search(
                        builder.build(),
                        10
                );

        output.append(
                "RESULTS FOUND: "
        ).append(
                results.totalHits.value
        ).append(
                "\n\n"
        );

        int resultNumber = 1;

        for (ScoreDoc scoreDoc : results.scoreDocs) {

            Document doc =
                    searcher.doc(scoreDoc.doc);

            String filename =
                    doc.get("filename");

            String path =
                    doc.get("path");

            String content =
                    doc.get("content");

            String extension =
                    doc.get("extension");

            String category =
                    classifier.classify(
                            filename,
                            content
                    );

            lastResultPaths.add(path);

            output.append(
                    "══════════════════════════════\n"
            );

            output.append(
                    "RESULT #"
            ).append(
                    resultNumber
            ).append(
                    "\n\n"
            );

            output.append(
                    "FILE: "
            ).append(
                    filename
            ).append(
                    "\n"
            );

            output.append(
                    "TYPE: "
            ).append(
                    extension
            ).append(
                    "\n"
            );

            output.append(
                    "CATEGORY: "
            ).append(
                    category
            ).append(
                    "\n"
            );

            output.append(
                    "PATH:\n"
            ).append(
                    path
            ).append(
                    "\n\n"
            );

            output.append(
                    "RELEVANCE SCORE: "
            ).append(
                    scoreDoc.score
            ).append(
                    "\n\n"
            );

            output.append(
                    "PREVIEW:\n"
            ).append(
                    makePreview(
                            content,
                            queryText
                    )
            ).append(
                    "\n\n"
            );

            resultNumber++;
        }

        reader.close();

        return output.toString();
    }

    public void openResult(
            int number
    ) throws Exception {

        if (number < 1 ||
                number > lastResultPaths.size()) {

            return;
        }

        String path =
                lastResultPaths.get(number - 1);

        File file =
                new File(path);

        if (file.exists()) {
            Desktop.getDesktop().open(file);
        }
    }

    private String makePreview(
            String content,
            String queryText
    ) {

        if (content == null ||
                content.isBlank()) {

            return "No preview available.";
        }

        String lowerContent =
                content.toLowerCase();

        String lowerQuery =
                queryText.toLowerCase();

        int index =
                lowerContent.indexOf(lowerQuery);

        if (index == -1) {

            return content.substring(
                    0,
                    Math.min(
                            200,
                            content.length()
                    )
            ).replaceAll(
                    "\\s+",
                    " "
            ).trim() + "...";
        }

        int start =
                Math.max(
                        0,
                        index - 80
                );

        int end =
                Math.min(
                        content.length(),
                        index + queryText.length() + 120
                );

        return content.substring(
                start,
                end
        ).replaceAll(
                "\\s+",
                " "
        ).trim() + "...";
    }
}