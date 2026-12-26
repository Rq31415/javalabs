package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {

    public List<String> normalizeAndSortWords(List<String> words) {
        Objects.requireNonNull(words, "Список строк не может быть null");
        return words.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isBlank())
                .map(String::toUpperCase)
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
    }

    public List<ProjectTask> filterByStatus(List<ProjectTask> tasks, TaskStatus status) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        Objects.requireNonNull(status, "Статус не может быть null");
        return tasks.stream()
                .filter(Objects::nonNull)
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    public List<String> getNormalizedSortedCategories(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        return tasks.stream()
                .filter(Objects::nonNull)
                .map(task -> task.getCategory().trim().toLowerCase())
                .distinct()
                .sorted()
                .toList();
    }

    public Map<String, Long> countByCategory(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        return tasks.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(ProjectTask::getCategory, Collectors.counting()));
    }

    public Optional<ProjectTask> findMaxEffortTask(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        return tasks.stream()
                .filter(Objects::nonNull)
                .max(Comparator.comparingInt(ProjectTask::getEffort));
    }

    public List<ProjectTask> sortByEffortDescAndTitle(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        return tasks.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(ProjectTask::getEffort)
                        .reversed()
                        .thenComparing(ProjectTask::getTitle))
                .toList();
    }

    public Map<String, Double> averageEffortByCategory(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        return tasks.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        ProjectTask::getCategory,
                        Collectors.averagingInt(ProjectTask::getEffort)
                ));
    }
}
