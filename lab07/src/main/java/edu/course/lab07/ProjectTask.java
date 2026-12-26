package edu.course.lab07;

import java.util.Objects;

public final class ProjectTask {
    private final String title;
    private final String category;
    private final TaskStatus status;
    private final int effort;

    public ProjectTask(String title, String category, TaskStatus status, int effort) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название задачи не может быть пустым");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
        this.title = title.trim();
        this.category = category.trim();
        this.status = Objects.requireNonNull(status, "Статус не может быть null");
        if (effort < 0) {
            throw new IllegalArgumentException("Трудоемкость не может быть отрицательной");
        }
        this.effort = effort;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public int getEffort() {
        return effort;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectTask that)) return false;
        return effort == that.effort
                && Objects.equals(title, that.title)
                && Objects.equals(category, that.category)
                && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, category, status, effort);
    }
}
