package com.localfilesearch;

import java.io.IOException;
import java.nio.file.*;

import static java.nio.file.StandardWatchEventKinds.*;

public class FolderWatcher implements Runnable {

    private final Path folderPath;
    private final FileIndexer indexer;

    public FolderWatcher(String folderPath, FileIndexer indexer) {
        this.folderPath = Paths.get(folderPath);
        this.indexer = indexer;
    }

    @Override
    public void run() {
        try {
            WatchService watchService =
                    FileSystems.getDefault().newWatchService();

            folderPath.register(
                    watchService,
                    ENTRY_CREATE,
                    ENTRY_MODIFY,
                    ENTRY_DELETE
            );

            System.out.println("Live watcher started for: " + folderPath);

            while (true) {
                WatchKey key = watchService.take();

                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();

                    Path changedFile =
                            folderPath.resolve((Path) event.context());

                    System.out.println("Detected change: "
                            + kind.name() + " → " + changedFile);

                    if (kind == ENTRY_CREATE || kind == ENTRY_MODIFY) {
                        try {
                            indexer.indexSingleFile(changedFile);
                            System.out.println("Updated index: " + changedFile);
                        } catch (Exception e) {
                            System.out.println("Could not index: " + changedFile);
                        }
                    }

                    if (kind == ENTRY_DELETE) {
                        try {
                            indexer.deleteFromIndex(changedFile);
                            System.out.println("Removed from index: " + changedFile);
                        } catch (Exception e) {
                            System.out.println("Could not remove: " + changedFile);
                        }
                    }
                }

                boolean valid = key.reset();

                if (!valid) {
                    break;
                }
            }

        } catch (IOException | InterruptedException e) {
            System.out.println("Folder watcher stopped.");
        }
    }
}
