package net.minecraft.entity.ai.pathing;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class WalkNodeEvaluator extends NodeEvaluator {
    private boolean canPassThroughDoors;
    private boolean canOpenDoors;
    private boolean canSwim;
    private boolean canFloat;
    private boolean savedCanSwim;

    @Override
    public void prepare(WorldView var1, Entity var2) {
        super.prepare(var1, var2);
        this.savedCanSwim = this.canSwim;
    }

    @Override
    public void done() {
        super.done();
        this.canSwim = this.savedCanSwim;
    }

    @Override
    public PathNode getStart(Entity var1) {
        int var2;
        if (this.canFloat && var1.isInWater()) {
            var2 = (int)var1.getShape().minY;
            BlockPos__Mutable var3 = new BlockPos__Mutable(MathHelper.floor(var1.x), var2, MathHelper.floor(var1.z));

            for (Block var4 = this.world.getBlockState(var3).getBlock();
                var4 == Blocks.FLOWING_WATER || var4 == Blocks.WATER;
                var4 = this.world.getBlockState(var3).getBlock()
            ) {
                var3.set(MathHelper.floor(var1.x), ++var2, MathHelper.floor(var1.z));
            }

            this.canSwim = false;
        } else {
            var2 = MathHelper.floor(var1.getShape().minY + 0.5);
        }

        return this.getNode(MathHelper.floor(var1.getShape().minX), var2, MathHelper.floor(var1.getShape().minZ));
    }

    @Override
    public PathNode getTarget(Entity var1, double var2, double var4, double var6) {
        return this.getNode(MathHelper.floor(var2 - var1.width / 2.0F), MathHelper.floor(var4), MathHelper.floor(var6 - var1.width / 2.0F));
    }

    @Override
    public int getNeighbors(PathNode[] var1, Entity var2, PathNode var3, PathNode var4, float var5) {
        int var6 = 0;
        byte var7 = 0;
        if (this.getBlockingType(var2, var3.x, var3.y + 1, var3.z) == 1) {
            var7 = 1;
        }

        PathNode var8 = this.getValidNode(var2, var3.x, var3.y, var3.z + 1, var7);
        PathNode var9 = this.getValidNode(var2, var3.x - 1, var3.y, var3.z, var7);
        PathNode var10 = this.getValidNode(var2, var3.x + 1, var3.y, var3.z, var7);
        PathNode var11 = this.getValidNode(var2, var3.x, var3.y, var3.z - 1, var7);
        if (var8 != null && !var8.visited && var8.distanceTo(var4) < var5) {
            var1[var6++] = var8;
        }

        if (var9 != null && !var9.visited && var9.distanceTo(var4) < var5) {
            var1[var6++] = var9;
        }

        if (var10 != null && !var10.visited && var10.distanceTo(var4) < var5) {
            var1[var6++] = var10;
        }

        if (var11 != null && !var11.visited && var11.distanceTo(var4) < var5) {
            var1[var6++] = var11;
        }

        return var6;
    }

    private PathNode getValidNode(Entity var1, int var2, int var3, int var4, int var5) {
        PathNode var6 = null;
        int var7 = this.getBlockingType(var1, var2, var3, var4);
        if (var7 == 2) {
            return this.getNode(var2, var3, var4);
        }

        if (var7 == 1) {
            var6 = this.getNode(var2, var3, var4);
        }

        if (var6 == null && var5 > 0 && var7 != -3 && var7 != -4 && this.getBlockingType(var1, var2, var3 + var5, var4) == 1) {
            var6 = this.getNode(var2, var3 + var5, var4);
            var3 += var5;
        }

        if (var6 != null) {
            int var8 = 0;
            int var9 = 0;

            while (var3 > 0) {
                var9 = this.getBlockingType(var1, var2, var3 - 1, var4);
                if (this.canSwim && var9 == -1) {
                    return null;
                }

                if (var9 != 1) {
                    break;
                }

                if (var8++ >= var1.getSafeFallDistance()) {
                    return null;
                }

                if (--var3 <= 0) {
                    return null;
                }

                var6 = this.getNode(var2, var3, var4);
            }

            if (var9 == -2) {
                return null;
            }
        }

        return var6;
    }

    private int getBlockingType(Entity var1, int var2, int var3, int var4) {
        return getBlockingType(
            this.world,
            var1,
            var2,
            var3,
            var4,
            this.entityWidth,
            this.entityHeight,
            this.entityDepth,
            this.canSwim,
            this.canOpenDoors,
            this.canPassThroughDoors
        );
    }

    public static int getBlockingType(
        WorldView var0, Entity var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, boolean var9, boolean var10
    ) {
        boolean var11 = false;
        BlockPos var12 = new BlockPos(var1);
        BlockPos__Mutable var13 = new BlockPos__Mutable();

        for (int var14 = var2; var14 < var2 + var5; var14++) {
            for (int var15 = var3; var15 < var3 + var6; var15++) {
                for (int var16 = var4; var16 < var4 + var7; var16++) {
                    var13.set(var14, var15, var16);
                    Block var17 = var0.getBlockState(var13).getBlock();
                    if (var17.getMaterial() != Material.AIR) {
                        if (var17 == Blocks.TRAPDOOR || var17 == Blocks.IRON_TRAPDOOR) {
                            var11 = true;
                        } else if (var17 != Blocks.FLOWING_WATER && var17 != Blocks.WATER) {
                            if (!var10 && var17 instanceof DoorBlock && var17.getMaterial() == Material.WOOD) {
                                return 0;
                            }
                        } else {
                            if (var8) {
                                return -1;
                            }

                            var11 = true;
                        }

                        if (var1.world.getBlockState(var13).getBlock() instanceof AbstractRailBlock) {
                            if (!(var1.world.getBlockState(var12).getBlock() instanceof AbstractRailBlock)
                                && !(var1.world.getBlockState(var12.down()).getBlock() instanceof AbstractRailBlock)) {
                                return -3;
                            }
                        } else if (!var17.canWalkThrough(var0, var13) && (!var9 || !(var17 instanceof DoorBlock) || var17.getMaterial() != Material.WOOD)) {
                            if (var17 instanceof FenceBlock || var17 instanceof FenceGateBlock || var17 instanceof WallBlock) {
                                return -3;
                            }

                            if (var17 == Blocks.TRAPDOOR || var17 == Blocks.IRON_TRAPDOOR) {
                                return -4;
                            }

                            Material var18 = var17.getMaterial();
                            if (var18 != Material.LAVA) {
                                return 0;
                            }

                            if (!var1.isInLava()) {
                                return -2;
                            }
                        }
                    }
                }
            }
        }

        return var11 ? 2 : 1;
    }

    public void setCanPassThroughDoors(boolean var1) {
        this.canPassThroughDoors = var1;
    }

    public void setCanOpenDoors(boolean var1) {
        this.canOpenDoors = var1;
    }

    public void setCanSwim(boolean var1) {
        this.canSwim = var1;
    }

    public void setCanFloat(boolean var1) {
        this.canFloat = var1;
    }

    public boolean canPassThroughDoors() {
        return this.canPassThroughDoors;
    }

    public boolean canFloat() {
        return this.canFloat;
    }

    public boolean canSwim() {
        return this.canSwim;
    }
}

