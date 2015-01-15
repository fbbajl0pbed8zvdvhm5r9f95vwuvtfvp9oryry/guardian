package net.minecraft.client.render.chunk;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.collection.IntegerStorage;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ChunkOcclusionDataBuilder {
    private static final int STEP_X = (int)Math.pow(16.0, 0.0);
    private static final int STEP_Z = (int)Math.pow(16.0, 1.0);
    private static final int STEP_Y = (int)Math.pow(16.0, 2.0);
    private final BitSet closed = new BitSet(4096);
    private static final int[] EDGE_POINTS = new int[1352];
    private int openCount = 4096;

    public void markClosed(BlockPos var1) {
        this.closed.set(pack(var1), true);
        this.openCount--;
    }

    private static int pack(BlockPos var0) {
        return pack(var0.getX() & 15, var0.getY() & 15, var0.getZ() & 15);
    }

    private static int pack(int var0, int var1, int var2) {
        return var0 << 0 | var1 << 8 | var2 << 4;
    }

    public ChunkOcclusionData build() {
        ChunkOcclusionData var1 = new ChunkOcclusionData();
        if (4096 - this.openCount < 256) {
            var1.fill(true);
        } else if (this.openCount == 0) {
            var1.fill(false);
        } else {
            for (int var5 : EDGE_POINTS) {
                if (!this.closed.get(var5)) {
                    var1.addOpenEdgeFaces(this.getOpenFaces(var5));
                }
            }
        }

        return var1;
    }

    public Set getOpenFaces(BlockPos var1) {
        return this.getOpenFaces(pack(var1));
    }

    private Set getOpenFaces(int var1) {
        EnumSet var2 = EnumSet.noneOf(Direction.class);
        LinkedList var3 = Lists.newLinkedList();
        var3.add(IntegerStorage.get(var1));
        this.closed.set(var1, true);

        while (!var3.isEmpty()) {
            int var4 = (Integer)var3.poll();
            this.addEdgeFaces(var4, var2);

            for (Direction var8 : Direction.values()) {
                int var9 = this.offset(var4, var8);
                if (var9 >= 0 && !this.closed.get(var9)) {
                    this.closed.set(var9, true);
                    var3.add(IntegerStorage.get(var9));
                }
            }
        }

        return var2;
    }

    private void addEdgeFaces(int var1, Set var2) {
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

                return var1 - STEP_Y;
            case UP:
                if ((var1 >> 8 & 15) == 15) {
                    return -1;
                }

                return var1 + STEP_Y;
            case NORTH:
                if ((var1 >> 4 & 15) == 0) {
                    return -1;
                }

                return var1 - STEP_Z;
            case SOUTH:
                if ((var1 >> 4 & 15) == 15) {
                    return -1;
                }

                return var1 + STEP_Z;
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
                        EDGE_POINTS[var2++] = pack(var3, var4, var5);
                    }
                }
            }
        }
    }
}

