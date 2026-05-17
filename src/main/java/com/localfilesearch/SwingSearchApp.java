package com.localfilesearch;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class SwingSearchApp extends JFrame {

    private final JTextField searchField;
    private final JComboBox<String> filterBox;
    private final JTextArea resultsArea;
    private final JTextField openField;

    private final FileIndexer indexer =
            new FileIndexer("index");

    private final FileSearcher searcher =
            new FileSearcher("index");

    private final SemanticSearchManager semanticSearchManager =
            new SemanticSearchManager();

    private final IndexStatsManager statsManager =
            new IndexStatsManager("index");

    public SwingSearchApp() {
        setTitle("Local File Search Engine");
        setSize(1100, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(new Color(25, 25, 25));

        JLabel title = new JLabel("Local File Search Engine");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        searchField = new JTextField();
        searchField.setBackground(new Color(45, 45, 45));
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setFont(new Font("Arial", Font.PLAIN, 18));

        filterBox = new JComboBox<>();
        filterBox.addItem("all");
        filterBox.addItem("pdf");
        filterBox.addItem("txt");
        filterBox.addItem("docx");
        filterBox.addItem("pages");

        JButton indexButton = new JButton("Index Folder");
        JButton searchButton = new JButton("Search");
        JButton semanticButton = new JButton("Semantic Search");
        JButton statsButton = new JButton("Stats");
        JButton openButton = new JButton("Open Result");

        indexButton.setFont(new Font("Arial", Font.BOLD, 16));
        searchButton.setFont(new Font("Arial", Font.BOLD, 16));
        semanticButton.setFont(new Font("Arial", Font.BOLD, 16));
        statsButton.setFont(new Font("Arial", Font.BOLD, 16));
        openButton.setFont(new Font("Arial", Font.BOLD, 16));

        openField = new JTextField();
        openField.setPreferredSize(new Dimension(70, 35));
        openField.setBackground(new Color(45, 45, 45));
        openField.setForeground(Color.WHITE);
        openField.setCaretColor(Color.WHITE);
        openField.setFont(new Font("Arial", Font.PLAIN, 16));

        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        resultsArea.setBackground(new Color(35, 35, 35));
        resultsArea.setForeground(Color.WHITE);
        resultsArea.setCaretColor(Color.WHITE);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 15));

        JScrollPane scrollPane = new JScrollPane(resultsArea);

        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(new Color(25, 25, 25));
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(filterBox, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(25, 25, 25));

        JLabel resultLabel = new JLabel("Result #");
        resultLabel.setForeground(Color.WHITE);

        buttonPanel.add(indexButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(semanticButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(resultLabel);
        buttonPanel.add(openField);
        buttonPanel.add(openButton);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BorderLayout(15, 15));
        topPanel.setBackground(new Color(25, 25, 25));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        indexButton.addActionListener(this::indexFolderFromGUI);
        searchButton.addActionListener(this::performSearch);
        semanticButton.addActionListener(this::performSemanticSearch);
        statsButton.addActionListener(this::showStats);
        openButton.addActionListener(this::openSelectedResult);
    }

    private void indexFolderFromGUI(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFolder = chooser.getSelectedFile();

            resultsArea.setText(
                    "Indexing folder:\n" +
                            selectedFolder.getAbsolutePath() +
                            "\n\nPlease wait..."
            );

            Thread indexingThread = new Thread(() -> {
                try {
                    indexer.indexFolder(selectedFolder.getAbsolutePath());

                    FolderWatcher watcher =
                            new FolderWatcher(
                                    selectedFolder.getAbsolutePath(),
                                    indexer
                            );

                    Thread watcherThread =
                            new Thread(watcher);

                    watcherThread.setDaemon(true);
                    watcherThread.start();

                    SwingUtilities.invokeLater(() ->
                            resultsArea.setText(
                                    "Indexing complete.\n\n" +
                                            "Live watcher started for:\n" +
                                            selectedFolder.getAbsolutePath()
                            )
                    );

                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() ->
                            resultsArea.setText(
                                    "Indexing error:\n" +
                                            ex.getMessage()
                            )
                    );
                }
            });

            indexingThread.start();
        }
    }

    private void performSearch(ActionEvent e) {
        String query = searchField.getText();
        String extension = (String) filterBox.getSelectedItem();

        if (query.isBlank()) {
            resultsArea.setText("Please enter a search term.");
            return;
        }

        try {
            String results =
                    searcher.searchAndReturnResults(
                            query,
                            extension
                    );

            resultsArea.setText(results);

        } catch (Exception ex) {
            resultsArea.setText(
                    "Error:\n" + ex.getMessage()
            );
        }
    }

    private void performSemanticSearch(ActionEvent e) {
        String query = searchField.getText();

        if (query.isBlank()) {
            resultsArea.setText("Please enter a semantic search query.");
            return;
        }

        String results =
                semanticSearchManager.semanticSearch(query);

        resultsArea.setText(results);
    }

    private void showStats(ActionEvent e) {
        String stats =
                statsManager.generateStatsReport();

        resultsArea.setText(stats);
    }

    private void openSelectedResult(ActionEvent e) {
        try {
            int resultNumber =
                    Integer.parseInt(openField.getText());

            searcher.openResult(resultNumber);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid result number."
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SwingSearchApp app =
                    new SwingSearchApp();

            app.setVisible(true);
        });
    }
}