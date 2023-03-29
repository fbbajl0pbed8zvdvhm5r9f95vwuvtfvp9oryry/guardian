package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.function.LongPredicate;
import net.minecraft.util.Mth;

public abstract class DynamicGraphMinFixedPoint {
    public static final long SOURCE = Long.MAX_VALUE;
    private static final int NO_COMPUTED_LEVEL = 255;
    protected final int levelCount;
    private final LeveledPriorityQueue priorityQueue;
    private final Long2ByteMap computedLevels;
    private volatile boolean hasWork;

    protected DynamicGraphMinFixedPoint(int i, int j, final int k) {
        if (i >= 254) {
            throw new IllegalArgumentException("Level count must be < 254.");
        } else {
            this.levelCount = i;
            this.priorityQueue = new LeveledPriorityQueue(i, j);
            this.computedLevels = new Long2ByteOpenHashMap(k, 0.5F) {
                protected void rehash(int i) {
                    if (i > k) {
                        super.rehash(i);
                    }

                }
            };
            this.computedLevels.defaultReturnValue((byte)-1);
        }
    }

    protected void removeFromQueue(long l) {
        int i = this.computedLevels.remove(l) & 255;
        if (i != 255) {
            int j = this.getLevel(l);
            int k = this.calculatePriority(j, i);
            this.priorityQueue.dequeue(l, k, this.levelCount);
            this.hasWork = !this.priorityQueue.isEmpty();
        }
    }

    public void removeIf(LongPredicate longPredicate) {
        LongList longList = new LongArrayList();
        this.computedLevels.keySet().forEach((l) -> {
            if (longPredicate.test(l)) {
                longList.add(l);
            }

        });
        longList.forEach(this::removeFromQueue);
    }

    private int calculatePriority(int i, int j) {
        return Math.min(Math.min(i, j), this.levelCount - 1);
    }

    protected void checkNode(long l) {
        this.checkEdge(l, l, this.levelCount - 1, false);
    }

    protected void checkEdge(long l, long m, int i, boolean bl) {
        this.checkEdge(l, m, i, this.getLevel(m), this.computedLevels.get(m) & 255, bl);
        this.hasWork = !this.priorityQueue.isEmpty();
    }

    private void checkEdge(long l, long m, int i, int j, int k, boolean bl) {
        if (!this.isSource(m)) {
            i = Mth.clamp(i, 0, this.levelCount - 1);
            j = Mth.clamp(j, 0, this.levelCount - 1);
            boolean bl2 = k == 255;
            if (bl2) {
                k = j;
            }

            int o;
            if (bl) {
                o = Math.min(k, i);
            } else {
                o = Mth.clamp(this.getComputedLevel(m, l, i), 0, this.levelCount - 1);
            }

            int p = this.calculatePriority(j, k);
            if (j != o) {
                int q = this.calculatePriority(j, o);
                if (p != q && !bl2) {
                    this.priorityQueue.dequeue(m, p, q);
                }

                this.priorityQueue.enqueue(m, q);
                this.computedLevels.put(m, (byte)o);
            } else if (!bl2) {
                this.priorityQueue.dequeue(m, p, this.levelCount);
                this.computedLevels.remove(m);
            }

        }
    }

    protected final void checkNeighbor(long l, long m, int i, boolean bl) {
        int j = this.computedLevels.get(m) & 255;
        int k = Mth.clamp(this.computeLevelFromNeighbor(l, m, i), 0, this.levelCount - 1);
        if (bl) {
            this.checkEdge(l, m, k, this.getLevel(m), j, bl);
        } else {
            boolean bl2 = j == 255;
            int o;
            if (bl2) {
                o = Mth.clamp(this.getLevel(m), 0, this.levelCount - 1);
            } else {
                o = j;
            }

            if (k == o) {
                this.checkEdge(l, m, this.levelCount - 1, bl2 ? o : this.getLevel(m), j, bl);
            }
        }

    }

    protected final boolean hasWork() {
        return this.hasWork;
    }

    protected final int runUpdates(int i) {
        if (this.priorityQueue.isEmpty()) {
            return i;
        } else {
            while(!this.priorityQueue.isEmpty() && i > 0) {
                --i;
                long l = this.priorityQueue.removeFirstLong();
                int j = Mth.clamp(this.getLevel(l), 0, this.levelCount - 1);
                int k = this.computedLevels.remove(l) & 255;
                if (k < j) {
                    this.setLevel(l, k);
                    this.checkNeighborsAfterUpdate(l, k, true);
                } else if (k > j) {
                    this.setLevel(l, this.levelCount - 1);
                    if (k != this.levelCount - 1) {
                        this.priorityQueue.enqueue(l, this.calculatePriority(this.levelCount - 1, k));
                        this.computedLevels.put(l, (byte)k);
                    }

                    this.checkNeighborsAfterUpdate(l, j, false);
                }
            }

            this.hasWork = !this.priorityQueue.isEmpty();
            return i;
        }
    }

    public int getQueueSize() {
        return this.computedLevels.size();
    }

    protected boolean isSource(long l) {
        return l == Long.MAX_VALUE;
    }

    protected abstract int getComputedLevel(long var1, long var3, int var5);

    protected abstract void checkNeighborsAfterUpdate(long var1, int var3, boolean var4);

    protected abstract int getLevel(long var1);

    protected abstract void setLevel(long var1, int var3);

    protected abstract int computeLevelFromNeighbor(long var1, long var3, int var5);
}

