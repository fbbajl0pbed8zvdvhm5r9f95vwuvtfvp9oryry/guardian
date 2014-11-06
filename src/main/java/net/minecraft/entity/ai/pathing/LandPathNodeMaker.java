package net.minecraft.entity.ai.pathing;

import net.minecraft.class_2553;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class LandPathNodeMaker extends PathNodeMaker {
    private boolean canEnterOpenDoors;
    private boolean canOpenDoors;
    private boolean field_10243;
    private boolean canSwim;
    private boolean field_10245;

    @Override
    public void init(BlockView var1, Entity var2) {
        super.init(var1, var2);
        this.field_10245 = this.field_10243;
    }

    @Override
    public void clear() {
        super.clear();
        this.field_10243 = this.field_10245;
    }

    @Override
    public PathNode getStart(Entity var1) {
        int var2;
        if (this.canSwim && var1.isTouchingWater()) {
            var2 = (int)var1.getBoundingBox().minY;
            class_2553 var3 = new class_2553(MathHelper.floor(var1.x), var2, MathHelper.floor(var1.z));

            for (Block var4 = this.blockView.getBlockState(var3).getBlock();
                var4 == Blocks.FLOWING_WATER || var4 == Blocks.WATER;
                var4 = this.blockView.getBlockState(var3).getBlock()
            ) {
                var3.method_10512(MathHelper.floor(var1.x), ++var2, MathHelper.floor(var1.z));
            }

            this.field_10243 = false;
        } else {
            var2 = MathHelper.floor(var1.getBoundingBox().minY + 0.5);
        }

        return this.getNode(MathHelper.floor(var1.getBoundingBox().minX), var2, MathHelper.floor(var1.getBoundingBox().minZ));
    }

    @Override
    public PathNode getNode(Entity var1, double var2, double var4, double var6) {
        return this.getNode(MathHelper.floor(var2 - var1.width / 2.0F), MathHelper.floor(var4), MathHelper.floor(var6 - var1.width / 2.0F));
    }

    @Override
    public int getSuccessors(PathNode[] var1, Entity var2, PathNode var3, PathNode var4, float var5) {
        int var6 = 0;
        byte var7 = 0;
        if (this.getNodeType(var2, var3.posX, var3.posY + 1, var3.posZ) == 1) {
            var7 = 1;
        }

        PathNode var8 = this.getPathNode(var2, var3.posX, var3.posY, var3.posZ + 1, var7);
        PathNode var9 = this.getPathNode(var2, var3.posX - 1, var3.posY, var3.posZ, var7);
        PathNode var10 = this.getPathNode(var2, var3.posX + 1, var3.posY, var3.posZ, var7);
        PathNode var11 = this.getPathNode(var2, var3.posX, var3.posY, var3.posZ - 1, var7);
        if (var8 != null && !var8.visited && var8.getDistance(var4) < var5) {
            var1[var6++] = var8;
        }

        if (var9 != null && !var9.visited && var9.getDistance(var4) < var5) {
            var1[var6++] = var9;
        }

        if (var10 != null && !var10.visited && var10.getDistance(var4) < var5) {
            var1[var6++] = var10;
        }

        if (var11 != null && !var11.visited && var11.getDistance(var4) < var5) {
            var1[var6++] = var11;
        }

        return var6;
    }

    private PathNode getPathNode(Entity var1, int var2, int var3, int var4, int var5) {
        PathNode var6 = null;
        int var7 = this.getNodeType(var1, var2, var3, var4);
        if (var7 == 2) {
            return this.getNode(var2, var3, var4);
        }

        if (var7 == 1) {
            var6 = this.getNode(var2, var3, var4);
        }

        if (var6 == null && var5 > 0 && var7 != -3 && var7 != -4 && this.getNodeType(var1, var2, var3 + var5, var4) == 1) {
            var6 = this.getNode(var2, var3 + var5, var4);
            var3 += var5;
        }

        if (var6 != null) {
            int var8 = 0;
            int var9 = 0;

            while (var3 > 0) {
                var9 = this.getNodeType(var1, var2, var3 - 1, var4);
                if (this.field_10243 && var9 == -1) {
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

    private int getNodeType(Entity var1, int var2, int var3, int var4) {
        return getNodeType(
            this.blockView,
            var1,
            var2,
            var3,
            var4,
            this.entityBlockXSize,
            this.entityBlockYSize,
            this.entityBlockZSize,
            this.field_10243,
            this.canOpenDoors,
            this.canEnterOpenDoors
        );
    }

    public static int getNodeType(
        BlockView var0, Entity var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, boolean var9, boolean var10
    ) {
        boolean var11 = false;
        BlockPos var12 = new BlockPos(var1);
        class_2553 var13 = new class_2553();

        for (int var14 = var2; var14 < var2 + var5; var14++) {
            for (int var15 = var3; var15 < var3 + var6; var15++) {
                for (int var16 = var4; var16 < var4 + var7; var16++) {
                    var13.method_10512(var14, var15, var16);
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
                        } else if (!var17.blocksMovement(var0, var13) && (!var9 || !(var17 instanceof DoorBlock) || var17.getMaterial() != Material.WOOD)) {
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

                            if (!var1.isTouchingLava()) {
                                return -2;
                            }
                        }
                    }
                }
            }
        }

        return var11 ? 2 : 1;
    }

    public void setCanEnterOpenDoors(boolean var1) {
        this.canEnterOpenDoors = var1;
    }

    public void setCanOpenDoors(boolean var1) {
        this.canOpenDoors = var1;
    }

    public void method_9300(boolean var1) {
        this.field_10243 = var1;
    }

    public void setCanSwim(boolean var1) {
        this.canSwim = var1;
    }

    public boolean canEnterOpenDoors() {
        return this.canEnterOpenDoors;
    }

    public boolean canSwim() {
        return this.canSwim;
    }

    public boolean method_9303() {
        return this.field_10243;
    }
}

