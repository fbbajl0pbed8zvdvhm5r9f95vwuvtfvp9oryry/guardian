package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.class_2197;
import net.minecraft.class_2257;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LogBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BigTreeFeature extends FoliageFeature {
    private Random random;
    private World world;
    private BlockPos origin = BlockPos.ORIGIN;
    int maxHeight;
    int height;
    double heightModifier = 0.618;
    double branchAngle = 0.381;
    double leafSizeModifier = 1.0;
    double leafHeightModifier = 1.0;
    int trunkSize = 1;
    int heightLimit = 12;
    int leafRadius = 4;
    List blockCoords;

    public BigTreeFeature(boolean var1) {
        super(var1);
    }

    void addBlockCoords() {
        this.height = (int)(this.maxHeight * this.heightModifier);
        if (this.height >= this.maxHeight) {
            this.height = this.maxHeight - 1;
        }

        int var1 = (int)(1.382 + Math.pow(this.leafHeightModifier * this.maxHeight / 13.0, 2.0));
        if (var1 < 1) {
            var1 = 1;
        }

        int var2 = this.origin.getY() + this.height;
        int var3 = this.maxHeight - this.leafRadius;
        this.blockCoords = Lists.newArrayList();
        this.blockCoords.add(new class_2257(this.origin.up(var3), var2));

        for (; var3 >= 0; var3--) {
            float var4 = this.getLeafSizeAtHeight(var3);
            if (!(var4 < 0.0F)) {
                for (int var5 = 0; var5 < var1; var5++) {
                    double var6 = this.leafSizeModifier * var4 * (this.random.nextFloat() + 0.328);
                    double var8 = this.random.nextFloat() * 2.0F * Math.PI;
                    double var10 = var6 * Math.sin(var8) + 0.5;
                    double var12 = var6 * Math.cos(var8) + 0.5;
                    BlockPos var14 = this.origin.add(var10, var3 - 1, var12);
                    BlockPos var15 = var14.up(this.leafRadius);
                    if (this.getGenerateConflictRadius(var14, var15) == -1) {
                        int var16 = this.origin.getX() - var14.getX();
                        int var17 = this.origin.getZ() - var14.getZ();
                        double var18 = var14.getY() - Math.sqrt(var16 * var16 + var17 * var17) * this.branchAngle;
                        int var20 = var18 > var2 ? var2 : (int)var18;
                        BlockPos var21 = new BlockPos(this.origin.getX(), var20, this.origin.getZ());
                        if (this.getGenerateConflictRadius(var21, var14) == -1) {
                            this.blockCoords.add(new class_2257(var14, var21.getY()));
                        }
                    }
                }
            }
        }
    }

    void generateLeaves(BlockPos var1, float var2, BlockState var3) {
        int var4 = (int)(var2 + 0.618);

        for (int var5 = -var4; var5 <= var4; var5++) {
            for (int var6 = -var4; var6 <= var4; var6++) {
                if (Math.pow(Math.abs(var5) + 0.5, 2.0) + Math.pow(Math.abs(var6) + 0.5, 2.0) <= var2 * var2) {
                    BlockPos var7 = var1.add(var5, 0, var6);
                    Material var8 = this.world.getBlockState(var7).getBlock().getMaterial();
                    if (var8 == Material.AIR || var8 == Material.FOLIAGE) {
                        this.setBlockStateWithoutUpdatingNeighbors(this.world, var7, var3);
                    }
                }
            }
        }
    }

    float getLeafSizeAtHeight(int var1) {
        if (var1 < this.maxHeight * 0.3F) {
            return -1.0F;
        }

        float var2 = this.maxHeight / 2.0F;
        float var3 = var2 - var1;
        float var4 = MathHelper.sqrt(var2 * var2 - var3 * var3);
        if (var3 == 0.0F) {
            var4 = var2;
        } else if (Math.abs(var3) >= var2) {
            return 0.0F;
        }

        return var4 * 0.5F;
    }

    float getLeafRadius(int var1) {
        if (var1 < 0 || var1 >= this.leafRadius) {
            return -1.0F;
        } else {
            return var1 != 0 && var1 != this.leafRadius - 1 ? 3.0F : 2.0F;
        }
    }

    void generateLeaves(BlockPos var1) {
        for (int var2 = 0; var2 < this.leafRadius; var2++) {
            this.generateLeaves(var1.up(var2), this.getLeafRadius(var2), Blocks.LEAVES.getDefaultState());
        }
    }

    void setLogsAt(BlockPos var1, BlockPos var2, Block var3) {
        BlockPos var4 = var2.add(-var1.getX(), -var1.getY(), -var1.getZ());
        int var5 = this.getLargestPosComponent(var4);
        float var6 = (float)var4.getX() / var5;
        float var7 = (float)var4.getY() / var5;
        float var8 = (float)var4.getZ() / var5;

        for (int var9 = 0; var9 <= var5; var9++) {
            BlockPos var10 = var1.add(0.5F + var9 * var6, 0.5F + var9 * var7, 0.5F + var9 * var8);
            class_2197 var11 = this.method_9204(var1, var10);
            this.setBlockStateWithoutUpdatingNeighbors(this.world, var10, var3.getDefaultState().with(LogBlock.LOG_AXIS, var11));
        }
    }

    private int getLargestPosComponent(BlockPos var1) {
        int var2 = MathHelper.abs(var1.getX());
        int var3 = MathHelper.abs(var1.getY());
        int var4 = MathHelper.abs(var1.getZ());
        if (var4 > var2 && var4 > var3) {
            return var4;
        } else {
            return var3 > var2 ? var3 : var2;
        }
    }

    private class_2197 method_9204(BlockPos var1, BlockPos var2) {
        class_2197 var3 = class_2197.Y;
        int var4 = Math.abs(var2.getX() - var1.getX());
        int var5 = Math.abs(var2.getZ() - var1.getZ());
        int var6 = Math.max(var4, var5);
        if (var6 > 0) {
            if (var4 == var6) {
                var3 = class_2197.X;
            } else if (var5 == var6) {
                var3 = class_2197.Z;
            }
        }

        return var3;
    }

    void generateLeaves() {
        for (class_2257 var2 : this.blockCoords) {
            this.generateLeaves(var2);
        }
    }

    boolean moreLogsRequired(int var1) {
        return var1 >= this.maxHeight * 0.2;
    }

    void generateTrunk() {
        BlockPos var1 = this.origin;
        BlockPos var2 = this.origin.up(this.height);
        Block var3 = Blocks.LOG;
        this.setLogsAt(var1, var2, var3);
        if (this.trunkSize == 2) {
            this.setLogsAt(var1.east(), var2.east(), var3);
            this.setLogsAt(var1.east().south(), var2.east().south(), var3);
            this.setLogsAt(var1.south(), var2.south(), var3);
        }
    }

    void generateBranches() {
        for (class_2257 var2 : this.blockCoords) {
            int var3 = var2.method_9206();
            BlockPos var4 = new BlockPos(this.origin.getX(), var3, this.origin.getZ());
            if (!var4.equals(var2) && this.moreLogsRequired(var3 - this.origin.getY())) {
                this.setLogsAt(var4, var2, Blocks.LOG);
            }
        }
    }

    int getGenerateConflictRadius(BlockPos var1, BlockPos var2) {
        BlockPos var3 = var2.add(-var1.getX(), -var1.getY(), -var1.getZ());
        int var4 = this.getLargestPosComponent(var3);
        float var5 = (float)var3.getX() / var4;
        float var6 = (float)var3.getY() / var4;
        float var7 = (float)var3.getZ() / var4;
        if (var4 == 0) {
            return -1;
        }

        for (int var8 = 0; var8 <= var4; var8++) {
            BlockPos var9 = var1.add(0.5F + var8 * var5, 0.5F + var8 * var6, 0.5F + var8 * var7);
            if (!this.isBlockReplaceable(this.world.getBlockState(var9).getBlock())) {
                return var8;
            }
        }

        return -1;
    }

    @Override
    public void setLeafRadius() {
        this.leafRadius = 5;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        this.world = var1;
        this.origin = var3;
        this.random = new Random(var2.nextLong());
        if (this.maxHeight == 0) {
            this.maxHeight = 5 + this.random.nextInt(this.heightLimit);
        }

        if (!this.canGenerate()) {
            return false;
        }

        this.addBlockCoords();
        this.generateLeaves();
        this.generateTrunk();
        this.generateBranches();
        return true;
    }

    private boolean canGenerate() {
        Block var1 = this.world.getBlockState(this.origin.down()).getBlock();
        if (var1 != Blocks.DIRT && var1 != Blocks.GRASS && var1 != Blocks.FARMLAND) {
            return false;
        }

        int var2 = this.getGenerateConflictRadius(this.origin, this.origin.up(this.maxHeight - 1));
        if (var2 == -1) {
            return true;
        }

        if (var2 < 6) {
            return false;
        }

        this.maxHeight = var2;
        return true;
    }
}

