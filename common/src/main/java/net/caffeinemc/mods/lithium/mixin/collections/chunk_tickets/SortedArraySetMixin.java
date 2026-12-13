package net.caffeinemc.mods.lithium.mixin.collections.chunk_tickets;

import net.minecraft.util.SortedArraySet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;

@Mixin(SortedArraySet.class)
public abstract class SortedArraySetMixin<T> implements Collection<T> {
    @Shadow
    int size;

    @Shadow
    T[] contents;

    /**
     * Add an optimized implementation of {@link Collection#removeIf(Predicate)} which doesn't attempt to shift
     * the values in the array multiple times with each removal. This also eliminates a number of object allocations
     * and works on the direct backing array, speeding things up a fair chunk.
     */
    @Override
    public boolean removeIf(Predicate<? super T> filter) {
        T[] arr = this.contents;

        int writeLim = this.size;
        int writeIdx = 0;

        int readIdx = 0;
        try {
            for (; readIdx < writeLim; readIdx++) {
                T obj = arr[readIdx];
                if (!filter.test(obj)) {
                    if (writeIdx != readIdx) {
                        arr[writeIdx] = obj;
                    }
                    writeIdx++;
                }
            }
        } finally {
            if (writeIdx != readIdx) {
                // If the predicate threw, keep the current element and the untested suffix.
                if (readIdx < writeLim) {
                    System.arraycopy(arr, readIdx, arr, writeIdx, writeLim - readIdx);
                    writeIdx += writeLim - readIdx;
                }
                Arrays.fill(arr, writeIdx, writeLim, null);
                this.size = writeIdx;
            }
        }

        return writeLim != writeIdx;
    }
}
