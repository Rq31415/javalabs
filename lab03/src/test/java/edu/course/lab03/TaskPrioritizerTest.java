package edu.course.lab03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TaskPrioritizerTest {

    @Test
    void effortPolicyShouldCalculateByHours() {
        PriorityPolicy policy = new EffortPriorityPolicy();
        ProjectTask task = new ProjectTask("API", 12, ProjectTask.TaskStatus.TODO);
        assertEquals(12, policy.calculatePriority(task));
    }

    @Test
    void effortPolicyShouldThrowOnNullTask() {
        PriorityPolicy policy = new EffortPriorityPolicy();
        assertThrows(IllegalArgumentException.class, () -> policy.calculatePriority(null));
    }

    @Test
    void statusPolicyShouldCalculateByStatus() {
        PriorityPolicy policy = new StatusPriorityPolicy();
        ProjectTask blocked = new ProjectTask("Fix bug", 2, ProjectTask.TaskStatus.BLOCKED);
        ProjectTask done = new ProjectTask("Docs", 10, ProjectTask.TaskStatus.DONE);

        assertEquals(100, policy.calculatePriority(blocked));
        assertEquals(0, policy.calculatePriority(done));
    }

    @Test
    void statusPolicyShouldThrowOnNullTask() {
        PriorityPolicy policy = new StatusPriorityPolicy();
        assertThrows(IllegalArgumentException.class, () -> policy.calculatePriority(null));
    }

    @Test
    void prioritizerShouldSwitchStrategiesWithoutChangingCode() {
        ProjectTask highEffortLowStatus = new ProjectTask("Refactor", 20, ProjectTask.TaskStatus.TODO);
        ProjectTask lowEffortBlocked = new ProjectTask("Hotfix", 2, ProjectTask.TaskStatus.BLOCKED);

        TaskPrioritizer byEffort = new TaskPrioritizer(new EffortPriorityPolicy());
        TaskPrioritizer byStatus = new TaskPrioritizer(new StatusPriorityPolicy());

        assertSame(highEffortLowStatus, byEffort.chooseHigherPriority(highEffortLowStatus, lowEffortBlocked));
        assertSame(lowEffortBlocked, byStatus.chooseHigherPriority(highEffortLowStatus, lowEffortBlocked));
    }
}
