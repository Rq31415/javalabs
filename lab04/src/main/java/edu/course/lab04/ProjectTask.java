package edu.course.lab04;

public final class ProjectTask {
    private final String title;
    private final String status;

    public ProjectTask(String title, String status) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        this.title = title;
        this.status = status == null ? "NEW" : status;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "ProjectTask{title='" + title + "', status='" + status + "'}";
    }
}
