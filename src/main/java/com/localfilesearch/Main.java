package com.localfilesearch;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        String indexDirectory = "index";
        Scanner scanner = new Scanner(System.in);

        System.out.println("Do you want to index a folder? (yes/no)");
        String shouldIndex = scanner.nextLine();

        FileIndexer indexer = new FileIndexer(indexDirectory);

        if (shouldIndex.equalsIgnoreCase("yes") || shouldIndex.equalsIgnoreCase("y")) {
            System.out.println("Enter folder path to index:");
            String folderPath = scanner.nextLine();

            indexer.indexFolder(folderPath);

            FolderWatcher watcher =
                    new FolderWatcher(folderPath, indexer);

            Thread watcherThread =
                    new Thread(watcher);

            watcherThread.setDaemon(true);
            watcherThread.start();
        }

        FileSearcher searcher = new FileSearcher(indexDirectory);

        while (true) {
            System.out.println("\nSearch files:");
            String query = scanner.nextLine();

            if (query.trim().isEmpty()) {
                System.out.println("Please enter a search term.");
                continue;
            }

            if (query.equalsIgnoreCase("exit")) {
                break;
            }

            System.out.println("Filter by extension (pdf, txt, docx, all):");
            String extension = scanner.nextLine();

            if (extension.trim().isEmpty()) {
                extension = "all";
            }

            System.out.println(
                    searcher.searchAndReturnResults(query, extension)
            );

            System.out.println("\nEnter result number to open, or press Enter to skip:");
            String choice = scanner.nextLine();

            if (!choice.trim().isEmpty()) {
                try {
                    int resultNumber = Integer.parseInt(choice);
                    searcher.openResult(resultNumber);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                }
            }
        }
    }
}