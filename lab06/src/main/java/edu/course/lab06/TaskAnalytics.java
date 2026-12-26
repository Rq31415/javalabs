package edu.course.lab06;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class TaskAnalytics {

    public Map<TaskStatus, Integer> countByStatus(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        Map<TaskStatus, Integer> counts = new EnumMap<>(TaskStatus.class);
        for (ProjectTask task : tasks) {
            Objects.requireNonNull(task, "Задача не может быть null");
            TaskStatus status = task.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return counts;
    }

    public Set<String> findUniqueCategories(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        Set<String> categories = new LinkedHashSet<>();
        for (ProjectTask task : tasks) {
            Objects.requireNonNull(task, "Задача не может быть null");
            categories.add(task.getCategory());
        }
        return categories;
    }

    public List<ProjectTask> sortByEffortAndId(List<ProjectTask> tasks) {
        Objects.requireNonNull(tasks, "Список задач не может быть null");
        List<ProjectTask> sorted = new ArrayList<>();
        for (ProjectTask task : tasks) {
            Objects.requireNonNull(task, "Задача не может быть null");
            sorted.add(task);
        }
        sorted.sort(Comparator.comparingInt(ProjectTask::getEffort)
                .thenComparing(ProjectTask::getId));
        return sorted;
    }
}
