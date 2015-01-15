package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.IntegerBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ChunkOcclusionGraph {
    private static final int STEP_X = (int)Math.pow(16.0, 0.0);
    private static final int STEP_Y = (int)Math.pow(16.0, 1.0);
    private static final int STEP_Z = (int)Math.pow(16.0, 2.0);
    private final BitSet closed = new BitSet(4096);
    private static final int[] EDGE_POINTS = new int[1352];
    private int empty = 4096;

    public void close(BlockPos var1) {
        this.closed.set(index(var1), true);
        this.empty--;
    }

    private static int index(BlockPos var0) {
        return index(var0.getX() & 15, var0.getY() & 15, var0.getZ() & 15);
    }

    private static int index(int var0, int var1, int var2) {
        return var0 << 0 | var1 << 8 | var2 << 4;
    }

    public OcclusionData resolve() {
        OcclusionData var1 = new OcclusionData();
        if (4096 - this.empty < 256) {
            var1.fill(true);
        } else if (this.empty == 0) {
            var1.fill(false);
        } else {
            for (int var5 : EDGE_POINTS) {
                if (!this.closed.get(var5)) {
                    var1.add(this.getFaces(var5));
                }
            }
        }

        return var1;
    }

    public Set getFaces(BlockPos var1) {
        return this.getFaces(index(var1));
    }

    private Set getFaces(int var1) {
        EnumSet var2 = EnumSet.noneOf(Direction.class);
        LinkedList var3 = Lists.newLinkedList();
        var3.add(IntegerBuffer.get(var1));
        this.closed.set(var1, true);

        while (!var3.isEmpty()) {
            int var4 = (Integer)var3.poll();
            this.addEdges(var4, var2);

            for (Direction var8 : Direction.values()) {
                int var9 = this.offset(var4, var8);
                if (var9 >= 0 && !this.closed.get(var9)) {
                    this.closed.set(var9, true);
                    var3.add(IntegerBuffer.get(var9));
                }
            }
        }

        return var2;
    }

    private void addEdges(int var1, Set var2) {
        int var3 = var1 >> 0 & 15;
        if (var3 == 0) {
            var2.add(Direction.WEST);
        } else if (var3 == 15) {
            var2.add(Direction.EAST);
        }

        int var4 = var1 >> 8 & 15;
        if (var4 == 0) {
            var2.add(Direction.DOWN);
        } else if (var4 == 15) {
            var2.add(Direction.UP);
        }

        int var5 = var1 >> 4 & 15;
        if (var5 == 0) {
            var2.add(Direction.NORTH);
        } else if (var5 == 15) {
            var2.add(Direction.SOUTH);
        }
    }

    private int offset(int var1, Direction var2) {
        switch (var2) {
            case DOWN:
                if ((var1 >> 8 & 15) == 0) {
                    return -1;
                }

                return var1 - STEP_Z;
            case UP:
                if ((var1 >> 8 & 15) == 15) {
                    return -1;
                }

                return var1 + STEP_Z;
            case NORTH:
                if ((var1 >> 4 & 15) == 0) {
                    return -1;
                }

                return var1 - STEP_Y;
            case SOUTH:
                if ((var1 >> 4 & 15) == 15) {
                    return -1;
                }

                return var1 + STEP_Y;
            case WEST:
                if ((var1 >> 0 & 15) == 0) {
                    return -1;
                }

                return var1 - STEP_X;
            case EAST:
                if ((var1 >> 0 & 15) == 15) {
                    return -1;
                }

                return var1 + STEP_X;
            default:
                return -1;
        }
    }

    static {
        boolean var0 = false;
        byte var1 = 15;
        int var2 = 0;

        for (int var3 = 0; var3 < 16; var3++) {
            for (int var4 = 0; var4 < 16; var4++) {
                for (int var5 = 0; var5 < 16; var5++) {
                    if (var3 == 0 || var3 == 15 || var4 == 0 || var4 == 15 || var5 == 0 || var5 == 15) {
                        EDGE_POINTS[var2++] = index(var3, var4, var5);
                    }
                }
            }
        }
    }
}

