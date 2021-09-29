package net.minecraft;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.Arrays;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class class_4700$class_6598 {
    private final Int2ObjectArrayMap<int[]> field_34796 = new Int2ObjectArrayMap<>(16);
    private final ReentrantReadWriteLock field_34797 = new ReentrantReadWriteLock();
    private static final int field_34798 = MathHelper.square(16);

    public int[] method_38528(int i) {
        this.field_34797.readLock().lock();

        try {
            int[] is = this.field_34796.get(i);
            if (is != null) {
                return is;
            }
        } finally {
            this.field_34797.readLock().unlock();
        }

        this.field_34797.writeLock().lock();

        try {
            return this.field_34796.computeIfAbsent(i, ix -> this.method_38527());
        } finally {
            this.field_34797.writeLock().unlock();
        }
    }

    private int[] method_38527() {
        int[] is = new int[field_34798];
        Arrays.fill(is, -1);
        return is;
    }
}

