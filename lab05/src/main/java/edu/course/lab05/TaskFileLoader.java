package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {
    private static final String EXPECTED_HEADER = "id;title;category;estimatedHours;status";

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        List<ProjectTask> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        if (lines.isEmpty()) {
            errors.add(new ValidationError(1, "header", "File is empty"));
            return new LoadResult(tasks, errors);
        }

        if (!EXPECTED_HEADER.equals(lines.get(0).trim())) {
            errors.add(new ValidationError(1, "header", "Invalid header: expected " + EXPECTED_HEADER));
            return new LoadResult(tasks, errors);
        }

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String rawLine = lines.get(i);

            if (rawLine.isBlank()) {
                continue;
            }

            String[] parts = rawLine.split(";", -1);
            if (parts.length != 5) {
                errors.add(new ValidationError(lineNumber, "line", "Expected 5 columns, got " + parts.length));
                continue;
            }

            String id = parts[0].trim();
            String title = parts[1].trim();
            String category = parts[2].trim();
            String hoursStr = parts[3].trim();
            String statusStr = parts[4].trim();

            if (id.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "id", "ID is empty"));
                continue;
            }
            if (title.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "title", "Title is empty"));
                continue;
            }
            if (category.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "category", "Category is empty"));
                continue;
            }

            int estimatedHours;
            try {
                estimatedHours = Integer.parseInt(hoursStr);
            } catch (NumberFormatException e) {
                errors.add(new ValidationError(lineNumber, "estimatedHours", "Invalid number: " + hoursStr));
                continue;
            }

            TaskStatus status;
            try {
                status = TaskStatus.valueOf(statusStr);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + statusStr));
                continue;
            }

            try {
                tasks.add(new ProjectTask(id, title, category, estimatedHours, status));
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(lineNumber, "domain", e.getMessage()));
            }
        }

        return new LoadResult(tasks, errors);
    }
}
