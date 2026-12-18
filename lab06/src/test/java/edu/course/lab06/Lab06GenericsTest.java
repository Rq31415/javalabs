package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class Lab06GenericsTest {

    @Test
    void testBoxWithStringAndInteger() {
        Box<String> stringBox = new Box<>("Java");
        assertEquals("Java", stringBox.get());
        stringBox.set("Generics");
        assertEquals("Generics", stringBox.get());

        Box<Integer> intBox = new Box<>(42);
        assertEquals(42, intBox.get());
        intBox.set(100);
        assertEquals(100, intBox.get());
    }

    @Test
    void testStackWithStringsAndTasks() {
        Stack<String> stack = new Stack<>();
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);

        stack.push("first");
        stack.push("second");
        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals("second", stack.pop());
        assertEquals(1, stack.size());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());

        assertThrows(NullPointerException.class, () -> stack.push(null));

        Stack<ProjectTask> taskStack = new Stack<>();
        ProjectTask t1 = new ProjectTask("T-1", "Init", TaskStatus.NEW, "Backend", 3);
        ProjectTask t2 = new ProjectTask("T-2", "Fix", TaskStatus.DONE, "QA", 1);
        taskStack.push(t1);
        taskStack.push(t2);
        assertEquals(t2, taskStack.pop());
        assertEquals(t1, taskStack.peek());
    }

    @Test
    void testTaskAnalytics() {
        ProjectTask t1 = new ProjectTask("T-10", "API", TaskStatus.IN_PROGRESS, "Backend", 5);
        ProjectTask t2 = new ProjectTask("T-02", "UI", TaskStatus.NEW, "Frontend", 3);
        ProjectTask t3 = new ProjectTask("T-01", "DB", TaskStatus.IN_PROGRESS, "Backend", 3);
        ProjectTask t4 = new ProjectTask("T-05", "Tests", TaskStatus.DONE, "QA", 2);

        List<ProjectTask> original = List.of(t1, t2, t3, t4);
        TaskAnalytics analytics = new TaskAnalytics();

        Map<TaskStatus, Integer> byStatus = analytics.countByStatus(original);
        assertEquals(1, byStatus.get(TaskStatus.NEW));
        assertEquals(2, byStatus.get(TaskStatus.IN_PROGRESS));
        assertEquals(1, byStatus.get(TaskStatus.DONE));

        Set<String> categories = analytics.findUniqueCategories(original);
        assertEquals(List.of("Backend", "Frontend", "QA"), List.copyOf(categories));

        List<ProjectTask> sorted = analytics.sortByEffortAndId(original);
        assertEquals(List.of(t4, t3, t2, t1), sorted);
        assertEquals(List.of(t1, t2, t3, t4), original);
    }
}
