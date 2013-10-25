package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class PathNodeNavigator {
    private BlockView field_193;
    private PathMinHeap minHeap = new PathMinHeap();
    private IntObjectStorage field_195 = new IntObjectStorage();
    private PathNode[] nodes = new PathNode[32];
    private boolean field_197;
    private boolean field_198;
    private boolean field_199;
    private boolean field_200;

    public PathNodeNavigator(BlockView var1, boolean var2, boolean var3, boolean var4, boolean var5) {
        this.field_193 = var1;
        this.field_197 = var2;
        this.field_198 = var3;
        this.field_199 = var4;
        this.field_200 = var5;
    }

    public Path method_180(Entity var1, Entity var2, float var3) {
        return this.method_175(var1, var2.x, var2.boundingBox.minY, var2.z, var3);
    }

    public Path method_176(Entity var1, int var2, int var3, int var4, float var5) {
        return this.method_175(var1, var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, var5);
    }

    private Path method_175(Entity var1, double var2, double var4, double var6, float var8) {
        this.minHeap.clear();
        this.field_195.clear();
        boolean var9 = this.field_199;
        int var10 = MathHelper.floor(var1.boundingBox.minY + 0.5);
        if (this.field_200 && var1.isTouchingWater()) {
            var10 = (int)var1.boundingBox.minY;
            Block var11 = this.field_193.getBlock(MathHelper.floor(var1.x), var10, MathHelper.floor(var1.z));

            while (var11 == Blocks.FLOWING_WATER || var11 == Blocks.WATER) {
                var11 = this.field_193.getBlock(MathHelper.floor(var1.x), ++var10, MathHelper.floor(var1.z));
            }

            var9 = this.field_199;
            this.field_199 = false;
        } else {
            var10 = MathHelper.floor(var1.boundingBox.minY + 0.5);
        }

        PathNode var16 = this.method_173(MathHelper.floor(var1.boundingBox.minX), var10, MathHelper.floor(var1.boundingBox.minZ));
        PathNode var12 = this.method_173(MathHelper.floor(var2 - var1.width / 2.0F), MathHelper.floor(var4), MathHelper.floor(var6 - var1.width / 2.0F));
        PathNode var13 = new PathNode(MathHelper.floor(var1.width + 1.0F), MathHelper.floor(var1.height + 1.0F), MathHelper.floor(var1.width + 1.0F));
        Path var14 = this.method_179(var1, var16, var12, var13, var8);
        this.field_199 = var9;
        return var14;
    }

    private Path method_179(Entity var1, PathNode var2, PathNode var3, PathNode var4, float var5) {
        var2.penalizedPathLength = 0.0F;
        var2.distanceToNearestTarget = var2.getSquaredDistance(var3);
        var2.heapWeight = var2.distanceToNearestTarget;
        this.minHeap.clear();
        this.minHeap.push(var2);
        PathNode var6 = var2;

        while (!this.minHeap.isEmpty()) {
            PathNode var7 = this.minHeap.pop();
            if (var7.equals(var3)) {
                return this.createPath(var2, var3);
            }

            if (var7.getSquaredDistance(var3) < var6.getSquaredDistance(var3)) {
                var6 = var7;
            }

            var7.visited = true;
            int var8 = this.method_181(var1, var7, var4, var3, var5);

            for (int var9 = 0; var9 < var8; var9++) {
                PathNode var10 = this.nodes[var9];
                float var11 = var7.penalizedPathLength + var7.getSquaredDistance(var10);
                if (!var10.isInHeap() || var11 < var10.penalizedPathLength) {
                    var10.previous = var7;
                    var10.penalizedPathLength = var11;
                    var10.distanceToNearestTarget = var10.getSquaredDistance(var3);
                    if (var10.isInHeap()) {
                        this.minHeap.setNodeWeight(var10, var10.penalizedPathLength + var10.distanceToNearestTarget);
                    } else {
                        var10.heapWeight = var10.penalizedPathLength + var10.distanceToNearestTarget;
                        this.minHeap.push(var10);
                    }
                }
            }
        }

        return var6 == var2 ? null : this.createPath(var2, var6);
    }

    private int method_181(Entity var1, PathNode var2, PathNode var3, PathNode var4, float var5) {
        int var6 = 0;
        byte var7 = 0;
        if (this.method_177(var1, var2.posX, var2.posY + 1, var2.posZ, var3) == 1) {
            var7 = 1;
        }

        PathNode var8 = this.method_178(var1, var2.posX, var2.posY, var2.posZ + 1, var3, var7);
        PathNode var9 = this.method_178(var1, var2.posX - 1, var2.posY, var2.posZ, var3, var7);
        PathNode var10 = this.method_178(var1, var2.posX + 1, var2.posY, var2.posZ, var3, var7);
        PathNode var11 = this.method_178(var1, var2.posX, var2.posY, var2.posZ - 1, var3, var7);
        if (var8 != null && !var8.visited && var8.getDistance(var4) < var5) {
            this.nodes[var6++] = var8;
        }

        if (var9 != null && !var9.visited && var9.getDistance(var4) < var5) {
            this.nodes[var6++] = var9;
        }

        if (var10 != null && !var10.visited && var10.getDistance(var4) < var5) {
            this.nodes[var6++] = var10;
        }

        if (var11 != null && !var11.visited && var11.getDistance(var4) < var5) {
            this.nodes[var6++] = var11;
        }

        return var6;
    }

    private PathNode method_178(Entity var1, int var2, int var3, int var4, PathNode var5, int var6) {
        PathNode var7 = null;
        int var8 = this.method_177(var1, var2, var3, var4, var5);
        if (var8 == 2) {
            return this.method_173(var2, var3, var4);
        }

        if (var8 == 1) {
            var7 = this.method_173(var2, var3, var4);
        }

        if (var7 == null && var6 > 0 && var8 != -3 && var8 != -4 && this.method_177(var1, var2, var3 + var6, var4, var5) == 1) {
            var7 = this.method_173(var2, var3 + var6, var4);
            var3 += var6;
        }

        if (var7 != null) {
            int var9 = 0;
            int var10 = 0;

            while (var3 > 0) {
                var10 = this.method_177(var1, var2, var3 - 1, var4, var5);
                if (this.field_199 && var10 == -1) {
                    return null;
                }

                if (var10 != 1) {
                    break;
                }

                if (var9++ >= var1.getSafeFallDistance()) {
                    return null;
                }

                if (--var3 > 0) {
                    var7 = this.method_173(var2, var3, var4);
                }
            }

            if (var10 == -2) {
                return null;
            }
        }

        return var7;
    }

    private final PathNode method_173(int var1, int var2, int var3) {
        int var4 = PathNode.hash(var1, var2, var3);
        PathNode var5 = (PathNode)this.field_195.get(var4);
        if (var5 == null) {
            var5 = new PathNode(var1, var2, var3);
            this.field_195.set(var4, var5);
        }

        return var5;
    }

    public int method_177(Entity var1, int var2, int var3, int var4, PathNode var5) {
        return method_4125(var1, var2, var3, var4, var5, this.field_199, this.field_198, this.field_197);
    }

    public static int method_4125(Entity var0, int var1, int var2, int var3, PathNode var4, boolean var5, boolean var6, boolean var7) {
        boolean var8 = false;

        for (int var9 = var1; var9 < var1 + var4.posX; var9++) {
            for (int var10 = var2; var10 < var2 + var4.posY; var10++) {
                for (int var11 = var3; var11 < var3 + var4.posZ; var11++) {
                    Block var12 = var0.world.getBlock(var9, var10, var11);
                    if (var12.getMaterial() != Material.AIR) {
                        if (var12 == Blocks.TRAPDOOR) {
                            var8 = true;
                        } else if (var12 != Blocks.FLOWING_WATER && var12 != Blocks.WATER) {
                            if (!var7 && var12 == Blocks.WOODEN_DOOR) {
                                return 0;
                            }
                        } else {
                            if (var5) {
                                return -1;
                            }

                            var8 = true;
                        }

                        int var13 = var12.getBlockType();
                        if (var0.world.getBlock(var9, var10, var11).getBlockType() == 9) {
                            int var14 = MathHelper.floor(var0.x);
                            int var15 = MathHelper.floor(var0.y);
                            int var16 = MathHelper.floor(var0.z);
                            if (var0.world.getBlock(var14, var15, var16).getBlockType() != 9
                                && var0.world.getBlock(var14, var15 - 1, var16).getBlockType() != 9) {
                                return -3;
                            }
                        } else if (!var12.method_446(var0.world, var9, var10, var11) && (!var6 || var12 != Blocks.WOODEN_DOOR)) {
                            if (var13 == 11 || var12 == Blocks.FENCE_GATE || var13 == 32) {
                                return -3;
                            }

                            if (var12 == Blocks.TRAPDOOR) {
                                return -4;
                            }

                            Material var17 = var12.getMaterial();
                            if (var17 != Material.LAVA) {
                                return 0;
                            }

                            if (!var0.method_2469()) {
                                return -2;
                            }
                        }
                    }
                }
            }
        }

        return var8 ? 2 : 1;
    }

    private Path createPath(PathNode var1, PathNode var2) {
        int var3 = 1;

        for (PathNode var4 = var2; var4.previous != null; var4 = var4.previous) {
            var3++;
        }

        PathNode[] var5 = new PathNode[var3];
        PathNode var7 = var2;

        for (var5[--var3] = var7; var7.previous != null; var5[--var3] = var7) {
            var7 = var7.previous;
        }

        return new Path(var5);
    }
}

