package com.localfilesearch;

import java.util.*;

public class SemanticSearchManager {

    private final Map<String, List<String>> semanticMap =
            new HashMap<>();

    private final FileSearcher searcher =
            new FileSearcher("index");

    public SemanticSearchManager() {
        semanticMap.put("diabetes", Arrays.asList(
                "glucose", "insulin", "blood sugar", "medical", "health"
        ));

        semanticMap.put("ai", Arrays.asList(
                "machine learning", "neural network", "deep learning",
                "artificial intelligence", "model"
        ));

        semanticMap.put("school", Arrays.asList(
                "class", "homework", "essay", "assignment", "lecture"
        ));

        semanticMap.put("research", Arrays.asList(
                "study", "paper", "analysis", "experiment", "findings"
        ));
    }

    public String semanticSearch(String query) {
        try {
            String expandedQuery = buildExpandedQuery(query);

            String results =
                    searcher.searchAndReturnResults(
                            expandedQuery,
                            "all"
                    );

            return "SEMANTIC SEARCH MODE\n\n" +
                    "Original query: " + query + "\n" +
                    "Expanded query: " + expandedQuery + "\n\n" +
                    results;

        } catch (Exception e) {
            return "Semantic search error:\n" + e.getMessage();
        }
    }

    private String buildExpandedQuery(String query) {
        String lowerQuery = query.toLowerCase();

        Set<String> terms = new LinkedHashSet<>();
        terms.add(query);

        for (String concept : semanticMap.keySet()) {
            if (lowerQuery.contains(concept)) {
                terms.addAll(semanticMap.get(concept));
            }
        }

        return String.join(" OR ", terms);
    }
}
