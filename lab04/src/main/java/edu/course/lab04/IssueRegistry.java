package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;

public class IssueRegistry {
    private final Map<IssueId, ProjectTask> storage = new HashMap<>();

    public void put(IssueId id, ProjectTask task) {
        if (id == null || task == null) {
            throw new IllegalArgumentException("Id and task must not be null");
        }
        storage.put(id, task);
    }

    public ProjectTask get(IssueId id) {
        return storage.get(id);
    }

    public ProjectTask remove(IssueId id) {
        return storage.remove(id);
    }

    public boolean containsKey(IssueId id) {
        return storage.containsKey(id);
    }

    public int size() {
        return storage.size();
    }
}
