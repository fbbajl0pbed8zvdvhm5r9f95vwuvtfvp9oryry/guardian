package net.minecraft.client.render.world;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import it.unimi.dsi.fastutil.ints.IntPriorityQueue;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ChunkOcclusionGraph {
    private static final int STEP_X = (int)Math.pow(16.0, 0.0);
    private static final int STEP_Y = (int)Math.pow(16.0, 1.0);
    private static final int STEP_Z = (int)Math.pow(16.0, 2.0);
    private static final Direction[] f_41862502 = Direction.values();
    private final BitSet closed = new BitSet(4096);
    private static final int[] EDGE_POINTS = Utils.make(new int[1352], is -> {
        int i = 0;
        int j = 15;
        int k = 0;

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                for (int n = 0; n < 16; n++) {
                    if (l == 0 || l == 15 || m == 0 || m == 15 || n == 0 || n == 15) {
                        is[k++] = index(l, m, n);
                    }
                }
            }
        }
    });
    private int empty = 4096;

    public void close(BlockPos blockPos) {
        this.closed.set(index(blockPos), true);
        this.empty--;
    }

    private static int index(BlockPos blockPos) {
        return index(blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15);
    }

    private static int index(int i, int j, int k) {
        return i << 0 | j << 8 | k << 4;
    }

    public OcclusionData resolve() {
        OcclusionData occlusionData = new OcclusionData();
        if (4096 - this.empty < 256) {
            occlusionData.fill(true);
        } else if (this.empty == 0) {
            occlusionData.fill(false);
        } else {
            for (int i : EDGE_POINTS) {
                if (!this.closed.get(i)) {
                    occlusionData.add(this.getFaces(i));
                }
            }
        }

        return occlusionData;
    }

    public Set<Direction> getFaces(BlockPos blockPos) {
        return this.getFaces(index(blockPos));
    }

    private Set<Direction> getFaces(int i) {
        Set<Direction> set = EnumSet.noneOf(Direction.class);
        IntPriorityQueue intPriorityQueue = new IntArrayFIFOQueue();
        intPriorityQueue.enqueue(i);
        this.closed.set(i, true);

        while (!intPriorityQueue.isEmpty()) {
            int j = intPriorityQueue.dequeueInt();
            this.addEdges(j, set);

            for (Direction direction : f_41862502) {
                int k = this.offset(j, direction);
                if (k >= 0 && !this.closed.get(k)) {
                    this.closed.set(k, true);
                    intPriorityQueue.enqueue(k);
                }
            }
        }

        return set;
    }

    private void addEdges(int i, Set<Direction> set) {
        int j = i >> 0 & 15;
        if (j == 0) {
            set.add(Direction.WEST);
        } else if (j == 15) {
            set.add(Direction.EAST);
        }

        int k = i >> 8 & 15;
        if (k == 0) {
            set.add(Direction.DOWN);
        } else if (k == 15) {
            set.add(Direction.UP);
        }

        int l = i >> 4 & 15;
        if (l == 0) {
            set.add(Direction.NORTH);
        } else if (l == 15) {
            set.add(Direction.SOUTH);
        }
    }

    private int offset(int i, Direction direction) {
        switch (direction) {
            case DOWN:
                if ((i >> 8 & 15) == 0) {
                    return -1;
                }

                return i - STEP_Z;
            case UP:
                if ((i >> 8 & 15) == 15) {
                    return -1;
                }

                return i + STEP_Z;
            case NORTH:
                if ((i >> 4 & 15) == 0) {
                    return -1;
                }

                return i - STEP_Y;
            case SOUTH:
                if ((i >> 4 & 15) == 15) {
                    return -1;
                }

                return i + STEP_Y;
            case WEST:
                if ((i >> 0 & 15) == 0) {
                    return -1;
                }

                return i - STEP_X;
            case EAST:
                if ((i >> 0 & 15) == 15) {
                    return -1;
                }

                return i + STEP_X;
            default:
                return -1;
        }
    }
}

