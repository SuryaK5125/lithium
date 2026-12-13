package collections;

import net.minecraft.util.SortedArraySet;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SortedArraySetRemoveIfTest {
    private static void assertClearedTail(SortedArraySet<?> set) throws ReflectiveOperationException {
        Field field = SortedArraySet.class.getDeclaredField("contents");
        field.setAccessible(true);
        Object[] contents = (Object[]) field.get(set);
        for (int i = set.size(); i < contents.length; i++) {
            assertNull(contents[i], "Unexpected reference at index " + i);
        }
    }

    @Test
    void clearsUnusedSlotsAfterBulkRemoval() throws ReflectiveOperationException {
        SortedArraySet<Integer> set = SortedArraySet.create();
        set.addAll(List.of(1, 2, 3, 4, 5));
        set.removeIf(value -> value % 2 == 1);
        assertEquals(List.of(2, 4), List.copyOf(set));
        assertClearedTail(set);
        set.removeIf(value -> true);
        assertEquals(0, set.size());
        assertClearedTail(set);
    }

    @Test
    void throwingPredicatePreservesTheUnprocessedSuffix() throws ReflectiveOperationException {
        SortedArraySet<Integer> set = SortedArraySet.create();
        set.addAll(List.of(1, 2, 3, 4));

        assertThrows(IllegalStateException.class, () -> set.removeIf(value -> {
            if (value == 3) {
                throw new IllegalStateException("Stop after one removal and one retained element");
            }
            return value == 1;
        }));

        assertEquals(List.of(2, 3, 4), List.copyOf(set));
        assertClearedTail(set);
    }

    @Test
    void bulkAndIndividualRemovalProduceEqualSets() {
        SortedArraySet<Integer> bulk = SortedArraySet.create();
        SortedArraySet<Integer> individual = SortedArraySet.create();
        bulk.addAll(List.of(1, 2, 3, 4));
        individual.addAll(bulk);

        bulk.removeIf(value -> value == 4);
        individual.remove(4);

        assertEquals(List.copyOf(individual), List.copyOf(bulk));
        assertEquals(individual, bulk);
    }
}
