package edu.course.lab06;

import java.util.Objects;

public final class ProjectTask {
    private final String id;
    private final String title;
    private final TaskStatus status;
    private final String category;
    private final int effort;

    public ProjectTask(String id, String title, TaskStatus status, String category, int effort) {
        this.id = Objects.requireNonNull(id, "id не может быть null");
        this.title = Objects.requireNonNull(title, "title не может быть null");
        this.status = Objects.requireNonNull(status, "status не может быть null");
        this.category = Objects.requireNonNull(category, "category не может быть null");
        if (effort < 0) {
            throw new IllegalArgumentException("Трудоемкость не может быть отрицательной");
        }
        this.effort = effort;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public int getEffort() {
        return effort;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProjectTask that)) return false;
        return effort == that.effort
                && id.equals(that.id)
                && title.equals(that.title)
                && status == that.status
                && category.equals(that.category);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, status, category, effort);
    }
}
