package edu.course.lab08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class TaskFileCounter {

    public int countValidRecords(Path file) throws IOException {
        Objects.requireNonNull(file, "file must not be null");
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        int validCount = 0;
        for (String line : lines) {
            if (isValidRecord(line)) {
                validCount++;
            }
        }
        return validCount;
    }

    private boolean isValidRecord(String line) {
        if (line == null || line.isBlank()) {
            return false;
        }
        String[] parts = line.split(";");
        if (parts.length != 3) {
            return false;
        }
        for (String part : parts) {
            if (part.isBlank()) {
                return false;
            }
        }
        return true;
    }
}
