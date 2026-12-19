package atm.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private final String dataDirectory;

    public FileManager(String dataDirectory) {
        this.dataDirectory = dataDirectory;
        try { Files.createDirectories(Paths.get(dataDirectory)); }
        catch (IOException e) { System.err.println("Cannot create data dir: " + e.getMessage()); }
    }

    private Path path(String fileName) { return Paths.get(dataDirectory, fileName); }

    /** Missing file -> created empty, returns empty list. */
    public List<String> readLines(String fileName) {
        Path p = path(fileName);
        try {
            if (!Files.exists(p)) { Files.createFile(p); return new ArrayList<>(); }
            return new ArrayList<>(Files.readAllLines(p, StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Read error (" + fileName + "): " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean writeLines(String fileName, List<String> lines) {
        try {
            Files.write(path(fileName), lines, StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            System.err.println("Write error (" + fileName + "): " + e.getMessage());
            return false;
        }
    }

    public boolean appendLine(String fileName, String line) {
        try {
            Files.write(path(fileName), (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            System.err.println("Append error (" + fileName + "): " + e.getMessage());
            return false;
        }
    }
}
