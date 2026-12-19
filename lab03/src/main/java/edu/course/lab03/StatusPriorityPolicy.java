package edu.course.lab03;

public class StatusPriorityPolicy implements PriorityPolicy {
    @Override
    public int calculatePriority(ProjectTask task) {
        if (task == null) {
            throw new IllegalArgumentException("Задача не может быть null");
        }
        return switch (task.getStatus()) {
            case BLOCKED -> 100;
            case IN_PROGRESS -> 75;
            case TODO -> 50;
            case DONE -> 0;
        };
    }
}
