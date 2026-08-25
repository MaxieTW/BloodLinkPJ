package bloodlink.service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/**
 * File-based persistence for every matching decision the system makes.
 * Appends on write, so a full audit trail survives across runs.
 */
public class TransactionLogger {

    private final String filePath;
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public TransactionLogger(String filePath) {
        this.filePath = filePath;
        try {
            Path path = Paths.get(filePath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            System.err.println("Could not initialize log file: " + e.getMessage());
        }
    }

    public void log(String message) {
        String line = "[" + LocalDateTime.now().format(TIMESTAMP_FORMAT) + "] " + message;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        }
    }

    public List<String> readAll() {
        try {
            return Files.readAllLines(Paths.get(filePath));
        } catch (IOException e) {
            return Collections.singletonList("Could not read log file: " + e.getMessage());
        }
    }
}
