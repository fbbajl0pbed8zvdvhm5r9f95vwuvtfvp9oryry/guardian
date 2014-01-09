package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class PathFinder {
    private WorldView world;
    private BinaryHeap heap = new BinaryHeap();
    private Int2ObjectHashMap nodes = new Int2ObjectHashMap();
    private PathNode[] neighbors = new PathNode[32];
    private boolean canWalkThroughDoors;
    private boolean canOpenDoors;
    private boolean canFloat;
    private boolean canSwim;

    public PathFinder(WorldView var1, boolean var2, boolean var3, boolean var4, boolean var5) {
        this.world = var1;
        this.canWalkThroughDoors = var2;
        this.canOpenDoors = var3;
        this.canFloat = var4;
        this.canSwim = var5;
    }

    public Path findPath(Entity var1, Entity var2, float var3) {
        return this.findPath(var1, var2.x, var2.shape.minY, var2.z, var3);
    }

    public Path findPath(Entity var1, BlockPos var2, float var3) {
        return this.findPath(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var3);
    }

    private Path findPath(Entity var1, double var2, double var4, double var6, float var8) {
        this.heap.clear();
        this.nodes.clear();
        boolean var9 = this.canFloat;
        int var10 = MathHelper.floor(var1.shape.minY + 0.5);
        if (this.canSwim && var1.isInWater()) {
            var10 = (int)var1.shape.minY;
            Block var11 = this.world.getBlock(new BlockPos(MathHelper.floor(var1.x), var10, MathHelper.floor(var1.z)));

            while (var11 == Blocks.FLOWING_WATER || var11 == Blocks.WATER) {
                var11 = this.world.getBlock(new BlockPos(MathHelper.floor(var1.x), ++var10, MathHelper.floor(var1.z)));
            }

            var9 = this.canFloat;
            this.canFloat = false;
        } else {
            var10 = MathHelper.floor(var1.shape.minY + 0.5);
        }

        PathNode var16 = this.getOrAddNode(MathHelper.floor(var1.shape.minX), var10, MathHelper.floor(var1.shape.minZ));
        PathNode var12 = this.getOrAddNode(MathHelper.floor(var2 - var1.width / 2.0F), MathHelper.floor(var4), MathHelper.floor(var6 - var1.width / 2.0F));
        PathNode var13 = new PathNode(MathHelper.floor(var1.width + 1.0F), MathHelper.floor(var1.height + 1.0F), MathHelper.floor(var1.width + 1.0F));
        Path var14 = this.buildPath(var1, var16, var12, var13, var8);
        this.canFloat = var9;
        return var14;
    }

    private Path buildPath(Entity var1, PathNode var2, PathNode var3, PathNode var4, float var5) {
        var2.distanceFromStart = 0.0F;
        var2.distanceToTarget = var2.squaredDistanceTo(var3);
        var2.weight = var2.distanceToTarget;
        this.heap.clear();
        this.heap.insert(var2);
        PathNode var6 = var2;

        while (!this.heap.isEmpty()) {
            PathNode var7 = this.heap.pop();
            if (var7.equals(var3)) {
                return this.buildPath(var2, var3);
            }

            if (var7.squaredDistanceTo(var3) < var6.squaredDistanceTo(var3)) {
                var6 = var7;
            }

            var7.visited = true;
            int var8 = this.getNeighbors(var1, var7, var4, var3, var5);

            for (int var9 = 0; var9 < var8; var9++) {
                PathNode var10 = this.neighbors[var9];
                float var11 = var7.distanceFromStart + var7.squaredDistanceTo(var10);
                if (!var10.isInHeap() || var11 < var10.distanceFromStart) {
                    var10.prev = var7;
                    var10.distanceFromStart = var11;
                    var10.distanceToTarget = var10.squaredDistanceTo(var3);
                    if (var10.isInHeap()) {
                        this.heap.setWeight(var10, var10.distanceFromStart + var10.distanceToTarget);
                    } else {
                        var10.weight = var10.distanceFromStart + var10.distanceToTarget;
                        this.heap.insert(var10);
                    }
                }
            }
        }

        return var6 == var2 ? null : this.buildPath(var2, var6);
    }

    private int getNeighbors(Entity var1, PathNode var2, PathNode var3, PathNode var4, float var5) {
        int var6 = 0;
        byte var7 = 0;
        if (this.getBlockingType(var1, var2.x, var2.y + 1, var2.z, var3) == 1) {
            var7 = 1;
        }

        PathNode var8 = this.getValidNode(var1, var2.x, var2.y, var2.z + 1, var3, var7);
        PathNode var9 = this.getValidNode(var1, var2.x - 1, var2.y, var2.z, var3, var7);
        PathNode var10 = this.getValidNode(var1, var2.x + 1, var2.y, var2.z, var3, var7);
        PathNode var11 = this.getValidNode(var1, var2.x, var2.y, var2.z - 1, var3, var7);
        if (var8 != null && !var8.visited && var8.distanceTo(var4) < var5) {
            this.neighbors[var6++] = var8;
        }

        if (var9 != null && !var9.visited && var9.distanceTo(var4) < var5) {
            this.neighbors[var6++] = var9;
        }

        if (var10 != null && !var10.visited && var10.distanceTo(var4) < var5) {
            this.neighbors[var6++] = var10;
        }

        if (var11 != null && !var11.visited && var11.distanceTo(var4) < var5) {
            this.neighbors[var6++] = var11;
        }

        return var6;
    }

    private PathNode getValidNode(Entity var1, int var2, int var3, int var4, PathNode var5, int var6) {
        PathNode var7 = null;
        int var8 = this.getBlockingType(var1, var2, var3, var4, var5);
        if (var8 == 2) {
            return this.getOrAddNode(var2, var3, var4);
        }

        if (var8 == 1) {
            var7 = this.getOrAddNode(var2, var3, var4);
        }

        if (var7 == null && var6 > 0 && var8 != -3 && var8 != -4 && this.getBlockingType(var1, var2, var3 + var6, var4, var5) == 1) {
            var7 = this.getOrAddNode(var2, var3 + var6, var4);
            var3 += var6;
        }

        if (var7 != null) {
            int var9 = 0;
            int var10 = 0;

            while (var3 > 0) {
                var10 = this.getBlockingType(var1, var2, var3 - 1, var4, var5);
                if (this.canFloat && var10 == -1) {
                    return null;
                }

                if (var10 != 1) {
                    break;
                }

                if (var9++ >= var1.getSafeFallDistance()) {
                    return null;
                }

                if (--var3 > 0) {
                    var7 = this.getOrAddNode(var2, var3, var4);
                }
            }

            if (var10 == -2) {
                return null;
            }
        }

        return var7;
    }

    private final PathNode getOrAddNode(int var1, int var2, int var3) {
        int var4 = PathNode.hash(var1, var2, var3);
        PathNode var5 = (PathNode)this.nodes.get(var4);
        if (var5 == null) {
            var5 = new PathNode(var1, var2, var3);
            this.nodes.put(var4, var5);
        }

        return var5;
    }

    public int getBlockingType(Entity var1, int var2, int var3, int var4, PathNode var5) {
        return getBlockingType(var1, var2, var3, var4, var5, this.canFloat, this.canOpenDoors, this.canWalkThroughDoors);
    }

    public static int getBlockingType(Entity var0, int var1, int var2, int var3, PathNode var4, boolean var5, boolean var6, boolean var7) {
        boolean var8 = false;

        for (int var9 = var1; var9 < var1 + var4.x; var9++) {
            for (int var10 = var2; var10 < var2 + var4.y; var10++) {
                for (int var11 = var3; var11 < var3 + var4.z; var11++) {
                    Block var12 = var0.world.getBlock(new BlockPos(var9, var10, var11));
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

                        int var13 = var12.getRenderType();
                        if (var0.world.getBlock(new BlockPos(var9, var10, var11)).getRenderType() == 9) {
                            int var14 = MathHelper.floor(var0.x);
                            int var15 = MathHelper.floor(var0.y);
                            int var16 = MathHelper.floor(var0.z);
                            if (var0.world.getBlock(new BlockPos(var14, var15, var16)).getRenderType() != 9
                                && var0.world.getBlock(new BlockPos(var14, var15 - 1, var16)).getRenderType() != 9) {
                                return -3;
                            }
                        } else if (!var12.canWalkThrough(var0.world, new BlockPos(var9, var10, var11)) && (!var6 || var12 != Blocks.WOODEN_DOOR)) {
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

                            if (!var0.isInLava()) {
                                return -2;
                            }
                        }
                    }
                }
            }
        }

        return var8 ? 2 : 1;
    }

    private Path buildPath(PathNode var1, PathNode var2) {
        int var3 = 1;

        for (PathNode var4 = var2; var4.prev != null; var4 = var4.prev) {
            var3++;
        }

        PathNode[] var5 = new PathNode[var3];
        PathNode var7 = var2;

        for (var5[--var3] = var7; var7.prev != null; var5[--var3] = var7) {
            var7 = var7.prev;
        }

        return new Path(var5);
    }
}

