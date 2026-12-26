package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataAnalyticsTest {

    private final DataAnalytics analytics = new DataAnalytics();

    @Test
    void testPreparatoryPartDoesNotMutateInput() {
        List<String> input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> snapshot = List.copyOf(input);

        List<String> result = analytics.normalizeAndSortWords(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(snapshot, input);
    }

    @Test
    void testEmptyListCases() {
        List<ProjectTask> empty = List.of();

        assertTrue(analytics.filterByStatus(empty, TaskStatus.NEW).isEmpty());
        assertTrue(analytics.getNormalizedSortedCategories(empty).isEmpty());
        assertTrue(analytics.countByCategory(empty).isEmpty());
        assertTrue(analytics.findMaxEffortTask(empty).isEmpty());
        assertTrue(analytics.sortByEffortDescAndTitle(empty).isEmpty());
        assertTrue(analytics.averageEffortByCategory(empty).isEmpty());
    }

    @Test
    void testSingleElement() {
        ProjectTask task = new ProjectTask("Setup CI", "DevOps", TaskStatus.IN_PROGRESS, 5);
        List<ProjectTask> single = List.of(task);

        assertEquals(List.of(task), analytics.filterByStatus(single, TaskStatus.IN_PROGRESS));
        assertTrue(analytics.filterByStatus(single, TaskStatus.DONE).isEmpty());
        assertEquals(List.of("devops"), analytics.getNormalizedSortedCategories(single));
        assertEquals(Map.of("DevOps", 1L), analytics.countByCategory(single));
        assertEquals(Optional.of(task), analytics.findMaxEffortTask(single));
        assertEquals(List.of(task), analytics.sortByEffortDescAndTitle(single));
        assertEquals(Map.of("DevOps", 5.0), analytics.averageEffortByCategory(single));
    }

    @Test
    void testMultipleStatusesAndGroups() {
        ProjectTask t1 = new ProjectTask("Auth API", "Backend", TaskStatus.DONE, 8);
        ProjectTask t2 = new ProjectTask("Login UI", "Frontend", TaskStatus.IN_PROGRESS, 4);
        ProjectTask t3 = new ProjectTask("DB Schema", "Backend", TaskStatus.DONE, 6);
        List<ProjectTask> tasks = new ArrayList<>(List.of(t1, t2, t3));
        List<ProjectTask> snapshot = List.copyOf(tasks);

        assertEquals(List.of(t1, t3), analytics.filterByStatus(tasks, TaskStatus.DONE));
        assertEquals(List.of("backend", "frontend"), analytics.getNormalizedSortedCategories(tasks));
        assertEquals(Map.of("Backend", 2L, "Frontend", 1L), analytics.countByCategory(tasks));
        assertEquals(Optional.of(t1), analytics.findMaxEffortTask(tasks));
        assertEquals(Map.of("Backend", 7.0, "Frontend", 4.0), analytics.averageEffortByCategory(tasks));
        assertEquals(snapshot, tasks);
    }

    @Test
    void testSortingWithEqualPrimaryKeys() {
        ProjectTask t1 = new ProjectTask("Zebra task", "Core", TaskStatus.NEW, 5);
        ProjectTask t2 = new ProjectTask("Alpha task", "Core", TaskStatus.NEW, 5);
        ProjectTask t3 = new ProjectTask("Big task", "Core", TaskStatus.NEW, 10);
        List<ProjectTask> tasks = List.of(t1, t2, t3);

        List<ProjectTask> sorted = analytics.sortByEffortDescAndTitle(tasks);

        assertEquals(List.of(t3, t2, t1), sorted);
    }
}
