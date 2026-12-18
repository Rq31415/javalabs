package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileLoaderTest {

    @TempDir
    Path tempDir;

    private final TaskFileLoader loader = new TaskFileLoader();

    // Подготовительная часть из задания
    @Test
    void testPrepNumbersFile() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(3, lines.size());

        List<Integer> parsed = new ArrayList<>();
        for (String line : lines) {
            try {
                parsed.add(Integer.parseInt(line));
            } catch (NumberFormatException ignored) {
            }
        }
        assertEquals(List.of(10, 20), parsed);
        assertThrows(NumberFormatException.class, () -> Integer.parseInt("bad"));
    }

    @Test
    void testValidFileAndUnicode() throws IOException {
        Path file = tempDir.resolve("tasks.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Написать документацию;docs;4;IN_PROGRESS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getTasks().size());
        assertEquals("T-101", result.getTasks().get(0).getId());
        assertEquals("Написать документацию", result.getTasks().get(1).getTitle());
    }

    @Test
    void testEmptyField() throws IOException {
        Path file = tempDir.resolve("empty_field.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;;backend;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("title", result.getErrors().get(0).getField());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void testInvalidNumber() throws IOException {
        Path file = tempDir.resolve("bad_number.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;eight;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void testUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad_status.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;UNKNOWN"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void testWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("wrong_cols.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("line", result.getErrors().get(0).getField());
    }

    @Test
    void testMixedValidAndInvalidRows() throws IOException {
        Path file = tempDir.resolve("mixed.csv");
        Files.write(file, List.of(
                "id;title;category;estimatedHours;status",
                "T-101;Task 1;backend;5;READY",
                "T-102;Bad hours;backend;abc;READY",
                "T-103;Task 3;frontend;3;DONE"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void testMissingFileThrowsDataLoadingExceptionWithCause() {
        Path missing = tempDir.resolve("does_not_exist.csv");

        DataLoadingException ex = assertThrows(DataLoadingException.class, () -> loader.load(missing));
        assertNotNull(ex.getCause());
    }
}
