package Swing.FileHandling;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Reads, safely writes (temp file then move) and backs up one file inside the data folder. */
public class FileManager {
    private final Path path;

    /** Points at a file inside the data folder. */
    public FileManager(String fileName) {
        path = Paths.get("data", fileName);
    }

    /** Returns all lines of the file (the stream is closed automatically), or none if it does not exist yet. */
    public List<String> readLines() {
        if (!Files.exists(path)) {
            return List.of();
        }
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new StorageException("Could not read " + path.toAbsolutePath() + ".", e);
        }
    }

    /** Writes to a temp file, then moves it over the real file so a crash cannot corrupt it. */
    public void writeLines(List<String> lines) {
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            Files.write(temp, lines, StandardCharsets.UTF_8);
            replace(temp);
        } catch (IOException e) {
            throw failedSave(temp, e);
        }
    }

    /** Copies the file to a .bak file. */
    public void backup() {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Could not back up " + path.toAbsolutePath() + ".", e);
        }
    }

    /** Moves the temp file over the real file, atomically when supported. */
    private void replace(Path temp) throws IOException {
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Builds the save error and removes the leftover temp file. */
    private StorageException failedSave(Path temp, IOException cause) {
        StorageException failure = new StorageException("Could not save your changes to " + path.toAbsolutePath()
                + ".\nMake sure the file is not open in another program.", cause);
        try {
            Files.deleteIfExists(temp);
        } catch (IOException cleanup) {
            failure.addSuppressed(cleanup);
        }
        return failure;
    }
}
