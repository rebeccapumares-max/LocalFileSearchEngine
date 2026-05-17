package com.localfilesearch;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.FSDirectory;
import org.apache.tika.Tika;

import java.io.IOException;
import java.nio.file.*;

public class FileIndexer {

    private final Path indexPath;
    private final Tika tika = new Tika();
    private final OCRManager ocrManager = new OCRManager();

    public FileIndexer(String indexDirectory) {
        this.indexPath = Paths.get(indexDirectory);
    }

    public void indexFolder(String folderPath) throws IOException {
        FSDirectory directory = FSDirectory.open(indexPath);
        StandardAnalyzer analyzer = new StandardAnalyzer();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);

        try (IndexWriter writer = new IndexWriter(directory, config)) {
            Files.walk(Paths.get(folderPath))
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            indexFile(writer, path);
                            System.out.println("Indexed: " + path);
                        } catch (Exception e) {
                            System.out.println("Skipped: " + path);
                        }
                    });
        }
    }

    public void indexSingleFile(Path filePath) throws Exception {
        if (!Files.isRegularFile(filePath)) {
            return;
        }

        FSDirectory directory = FSDirectory.open(indexPath);
        StandardAnalyzer analyzer = new StandardAnalyzer();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);

        try (IndexWriter writer = new IndexWriter(directory, config)) {
            indexFile(writer, filePath);
        }
    }

    public void deleteFromIndex(Path filePath) throws Exception {
        FSDirectory directory = FSDirectory.open(indexPath);
        StandardAnalyzer analyzer = new StandardAnalyzer();
        IndexWriterConfig config = new IndexWriterConfig(analyzer);

        try (IndexWriter writer = new IndexWriter(directory, config)) {
            writer.deleteDocuments(
                    new org.apache.lucene.index.Term(
                            "path",
                            filePath.toString()
                    )
            );
        }
    }

    private void indexFile(IndexWriter writer, Path filePath) throws Exception {
        String filename = filePath.getFileName().toString();
        String extension = getFileExtension(filename);

        String content;

        if (isImageFile(extension)) {
            long fileSize = Files.size(filePath);

            if (fileSize > 5_000_000) {
                content = "";
                System.out.println("Skipped OCR for large image: " + filePath);
            } else {
                System.out.println("Running OCR on: " + filePath);
                content = ocrManager.extractText(filePath);
            }
        } else {
            content = tika.parseToString(filePath);
        }

        Document doc = new Document();

        doc.add(new StringField("path", filePath.toString(), Field.Store.YES));
        doc.add(new TextField("content", content, Field.Store.YES));
        doc.add(new TextField("filename", filename, Field.Store.YES));
        doc.add(new StringField("extension", extension, Field.Store.YES));

        writer.updateDocument(
                new org.apache.lucene.index.Term("path", filePath.toString()),
                doc
        );
    }

    private boolean isImageFile(String extension) {
        return extension.equals("png") ||
                extension.equals("jpg") ||
                extension.equals("jpeg") ||
                extension.equals("bmp") ||
                extension.equals("tiff");
    }

    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf(".");

        if (lastDot == -1 || lastDot == filename.length() - 1) {
            return "unknown";
        }

        return filename.substring(lastDot + 1).toLowerCase();
    }
}