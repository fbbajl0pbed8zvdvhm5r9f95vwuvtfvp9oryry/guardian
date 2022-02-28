package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.function.LongPredicate;
import net.minecraft.util.Mth;

public abstract class DynamicGraphMinFixedPoint {
    private static final int NO_COMPUTED_LEVEL = 255;
    private final int levelCount;
    private final LongLinkedOpenHashSet[] queues;
    private final Long2ByteMap computedLevels;
    private int firstQueuedLevel;
    private volatile boolean hasWork;

    protected DynamicGraphMinFixedPoint(int firstQueuedLevel, final int width, final int height) {
        if (firstQueuedLevel >= 254) {
            throw new IllegalArgumentException("Level count must be < 254.");
        }

        this.levelCount = firstQueuedLevel;
        this.queues = new LongLinkedOpenHashSet[firstQueuedLevel];

        for (int i = 0; i < firstQueuedLevel; i++) {
            this.queues[i] = new LongLinkedOpenHashSet(width, 0.5F) {
                @Override
                protected void rehash(int newSize) {
                    if (newSize > width) {
                        super.rehash(newSize);
                    }
                }
            };
        }

        this.computedLevels = new Long2ByteOpenHashMap(height, 0.5F) {
            @Override
            protected void rehash(int newSize) {
                if (newSize > height) {
                    super.rehash(newSize);
                }
            }
        };
        this.computedLevels.defaultReturnValue((byte)-1);
        this.firstQueuedLevel = firstQueuedLevel;
    }

    private int getKey(int level1, int level2) {
        int i = level1;
        if (i > level2) {
            i = level2;
        }

        if (i > this.levelCount - 1) {
            i = this.levelCount - 1;
        }

        return i;
    }

    private void checkFirstQueuedLevel(int maxLevel) {
        int i = this.firstQueuedLevel;
        this.firstQueuedLevel = maxLevel;

        for (int j = i + 1; j < maxLevel; j++) {
            if (!this.queues[j].isEmpty()) {
                this.firstQueuedLevel = j;
                break;
            }
        }
    }

    protected void removeFromQueue(long position) {
        int i = this.computedLevels.get(position) & 255;
        if (i != 255) {
            int j = this.getLevel(position);
            int k = this.getKey(j, i);
            this.dequeue(position, k, this.levelCount, true);
            this.hasWork = this.firstQueuedLevel < this.levelCount;
        }
    }

    public void removeIf(LongPredicate predicate) {
        LongList longList = new LongArrayList();
        this.computedLevels.keySet().forEach(value -> {
            if (predicate.test(value)) {
                longList.add(value);
            }
        });
        longList.forEach(this::removeFromQueue);
    }

    private void dequeue(long pos, int level, int maxLevel, boolean removeAll) {
        if (removeAll) {
            this.computedLevels.remove(pos);
        }

        this.queues[level].remove(pos);
        if (this.queues[level].isEmpty() && this.firstQueuedLevel == level) {
            this.checkFirstQueuedLevel(maxLevel);
        }
    }

    private void enqueue(long pos, int levelToSet, int updateLevel) {
        this.computedLevels.put(pos, (byte)levelToSet);
        this.queues[updateLevel].add(pos);
        if (this.firstQueuedLevel > updateLevel) {
            this.firstQueuedLevel = updateLevel;
        }
    }

    protected void checkNode(long levelPos) {
        this.checkEdge(levelPos, levelPos, this.levelCount - 1, false);
    }

    protected void checkEdge(long fromPos, long toPos, int newLevel, boolean isDecreasing) {
        this.checkEdge(fromPos, toPos, newLevel, this.getLevel(toPos), this.computedLevels.get(toPos) & 255, isDecreasing);
        this.hasWork = this.firstQueuedLevel < this.levelCount;
    }

    private void checkEdge(long fromPos, long toPos, int newLevel, int previousLevel, int propagationLevel, boolean isDecreasing) {
        if (!this.isSource(toPos)) {
            newLevel = Mth.clamp(newLevel, 0, this.levelCount - 1);
            previousLevel = Mth.clamp(previousLevel, 0, this.levelCount - 1);
            boolean bl;
            if (propagationLevel == 255) {
                bl = true;
                propagationLevel = previousLevel;
            } else {
                bl = false;
            }

            int i;
            if (isDecreasing) {
                i = Math.min(propagationLevel, newLevel);
            } else {
                i = Mth.clamp(this.getComputedLevel(toPos, fromPos, newLevel), 0, this.levelCount - 1);
            }

            int k = this.getKey(previousLevel, propagationLevel);
            if (previousLevel != i) {
                int l = this.getKey(previousLevel, i);
                if (k != l && !bl) {
                    this.dequeue(toPos, k, l, false);
                }

                this.enqueue(toPos, i, l);
            } else if (!bl) {
                this.dequeue(toPos, k, this.levelCount, true);
            }
        }
    }

    protected final void checkNeighbor(long fromPos, long toPos, int sourceLevel, boolean isDecreasing) {
        int i = this.computedLevels.get(toPos) & 255;
        int j = Mth.clamp(this.computeLevelFromNeighbor(fromPos, toPos, sourceLevel), 0, this.levelCount - 1);
        if (isDecreasing) {
            this.checkEdge(fromPos, toPos, j, this.getLevel(toPos), i, true);
        } else {
            int k;
            boolean bl;
            if (i == 255) {
                bl = true;
                k = Mth.clamp(this.getLevel(toPos), 0, this.levelCount - 1);
            } else {
                k = i;
                bl = false;
            }

            if (j == k) {
                this.checkEdge(fromPos, toPos, this.levelCount - 1, bl ? k : this.getLevel(toPos), i, false);
            }
        }
    }

    protected final boolean hasWork() {
        return this.hasWork;
    }

    protected final int runUpdates(int toUpdateCount) {
        if (this.firstQueuedLevel >= this.levelCount) {
            return toUpdateCount;
        }

        while (this.firstQueuedLevel < this.levelCount && toUpdateCount > 0) {
            toUpdateCount--;
            LongLinkedOpenHashSet longLinkedOpenHashSet = this.queues[this.firstQueuedLevel];
            long l = longLinkedOpenHashSet.removeFirstLong();
            int i = Mth.clamp(this.getLevel(l), 0, this.levelCount - 1);
            if (longLinkedOpenHashSet.isEmpty()) {
                this.checkFirstQueuedLevel(this.levelCount);
            }

            int j = this.computedLevels.remove(l) & 255;
            if (j < i) {
                this.setLevel(l, j);
                this.checkNeighborsAfterUpdate(l, j, true);
            } else if (j > i) {
                this.enqueue(l, j, this.getKey(this.levelCount - 1, j));
                this.setLevel(l, this.levelCount - 1);
                this.checkNeighborsAfterUpdate(l, i, false);
            }
        }

        this.hasWork = this.firstQueuedLevel < this.levelCount;
        return toUpdateCount;
    }

    public int getQueueSize() {
        return this.computedLevels.size();
    }

    protected abstract boolean isSource(long pos);

    /**
     * Computes level propagated from neighbors of specified position with given existing level, excluding the given source position.
     */
    protected abstract int getComputedLevel(long pos, long excludedSourcePos, int level);

    protected abstract void checkNeighborsAfterUpdate(long pos, int level, boolean isDecreasing);

    protected abstract int getLevel(long chunkPos);

    protected abstract void setLevel(long chunkPos, int level);

    /**
     * Returns level propagated from start position with specified level to the neighboring end position.
     */
    protected abstract int computeLevelFromNeighbor(long startPos, long endPos, int startLevel);
}

