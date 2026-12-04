package edu.course.lab03;

public class ProjectTask {
    private final String title;
    private final int effortHours;
    private final TaskStatus status;

    public enum TaskStatus {
        TODO, IN_PROGRESS, BLOCKED, DONE
    }

    public ProjectTask(String title, int effortHours, TaskStatus status) {
        this.title = title;
        this.effortHours = effortHours;
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public int getEffortHours() {
        return effortHours;
    }

    public TaskStatus getStatus() {
        return status;
    }
}
