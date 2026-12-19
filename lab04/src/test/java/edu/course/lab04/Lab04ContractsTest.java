package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class Lab04ContractsTest {

    static final class CollidingKey {
        private final String id;

        CollidingKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CollidingKey that = (CollidingKey) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return 42; // Намеренная коллизия
        }
    }

    static class MutableKey {
        private String code;

        MutableKey(String code) {
            this.code = code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            MutableKey that = (MutableKey) o;
            return Objects.equals(code, that.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }
    }

    @Test
    void testBookEqualsAndHashMapLookup() {
        Book book1 = new Book("978-5-4461-0923-4", "Effective Java");
        Book book2 = new Book("978-5-4461-0923-4", "Эффективная Java (перевод)");
        Book differentBook = new Book("978-0-13-468599-1", "Effective Java");

        assertEquals(book1, book2);
        assertNotEquals(book1, differentBook);

        Map<Book, String> library = new HashMap<>();
        library.put(book1, "Полка А1");

        assertEquals("Полка А1", library.get(book2));
    }

    @Test
    void testIssueRegistryBasicOperations() {
        IssueRegistry registry = new IssueRegistry();
        IssueId id1 = new IssueId("PRJ", 101);
        IssueId id1Duplicate = new IssueId("PRJ", 101);
        ProjectTask task1 = new ProjectTask("Сверстать экран", "OPEN");
        ProjectTask taskUpdated = new ProjectTask("Сверстать экран", "DONE");

        registry.put(id1, task1);
        assertEquals(1, registry.size());
        assertTrue(registry.containsKey(id1Duplicate));

        assertEquals(task1, registry.get(id1Duplicate));

        registry.put(id1Duplicate, taskUpdated);
        assertEquals(1, registry.size());
        assertEquals(taskUpdated, registry.get(id1));

        registry.remove(id1);
        assertEquals(0, registry.size());
        assertFalse(registry.containsKey(id1));
    }

    @Test
    void testEqualsWithNullAndDifferentType() {
        IssueId id = new IssueId("PRJ", 1);
        assertFalse(id.equals(null));
        assertFalse(id.equals("PRJ-1"));
    }

    @Test
    void testHashCollisionKeepsBothValues() {
        Map<CollidingKey, String> map = new HashMap<>();
        CollidingKey key1 = new CollidingKey("A");
        CollidingKey key2 = new CollidingKey("B");

        assertEquals(key1.hashCode(), key2.hashCode());
        assertNotEquals(key1, key2);

        map.put(key1, "Value A");
        map.put(key2, "Value B");

        assertEquals(2, map.size());
        assertEquals("Value A", map.get(key1));
        assertEquals("Value B", map.get(key2));
    }

    @Test
    void testMutableKeyBreaksHashMapLookup() {
        Map<MutableKey, String> map = new HashMap<>();
        MutableKey key = new MutableKey("TASK-1");
        map.put(key, "Secret Data");

        assertEquals("Secret Data", map.get(key));

        key.setCode("TASK-2");

        assertNull(map.get(key));
        assertNull(map.get(new MutableKey("TASK-1")));
    }
}
