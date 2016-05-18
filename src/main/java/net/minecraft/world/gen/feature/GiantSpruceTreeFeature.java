package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class GiantSpruceTreeFeature extends GiantTreeFeature {
    private static final BlockState LOG = Blocks.LOG.defaultState().set(LogBlock.VARIANT, PlanksBlock.Variant.SPRUCE);
    private static final BlockState LEAVES = Blocks.LEAVES
        .defaultState()
        .set(LeavesBlock.VARIANT, PlanksBlock.Variant.SPRUCE)
        .set(AbstractLeavesBlock.CHECK_DECAY, false);
    private static final BlockState PODZOL = Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.PODZOL);
    private final boolean sparseLeaves;

    public GiantSpruceTreeFeature(boolean bl, boolean bl2) {
        super(bl, 13, 15, LOG, LEAVES);
        this.sparseLeaves = bl2;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = this.getRandomHeight(random);
        if (!this.canGrow(world, random, blockPos, i)) {
            return false;
        }

        this.placeLeaves(world, blockPos.getX(), blockPos.getZ(), blockPos.getY() + i, 0, random);

        for (int j = 0; j < i; j++) {
            BlockState blockState = world.getBlockState(blockPos.up(j));
            if (blockState.getMaterial() == Material.AIR || blockState.getMaterial() == Material.LEAVES) {
                this.setBlockState(world, blockPos.up(j), this.log);
            }

            if (j < i - 1) {
                blockState = world.getBlockState(blockPos.add(1, j, 0));
                if (blockState.getMaterial() == Material.AIR || blockState.getMaterial() == Material.LEAVES) {
                    this.setBlockState(world, blockPos.add(1, j, 0), this.log);
                }

                blockState = world.getBlockState(blockPos.add(1, j, 1));
                if (blockState.getMaterial() == Material.AIR || blockState.getMaterial() == Material.LEAVES) {
                    this.setBlockState(world, blockPos.add(1, j, 1), this.log);
                }

                blockState = world.getBlockState(blockPos.add(0, j, 1));
                if (blockState.getMaterial() == Material.AIR || blockState.getMaterial() == Material.LEAVES) {
                    this.setBlockState(world, blockPos.add(0, j, 1), this.log);
                }
            }
        }

        return true;
    }

    private void placeLeaves(World world, int i, int j, int k, int l, Random random) {
        int m = random.nextInt(5) + (this.sparseLeaves ? this.baseHeight : 3);
        int n = 0;

        for (int o = k - m; o <= k; o++) {
            int p = k - o;
            int q = l + MathHelper.floor((float)p / m * 3.5F);
            this.placeLeavesRingStrict(world, new BlockPos(i, o, j), q + (p > 0 && q == n && (o & 1) == 0 ? 1 : 0));
            n = q;
        }
    }

    @Override
    public void placeSoil(World world, Random random, BlockPos blockPos) {
        this.placePodzolPatch(world, blockPos.west().north());
        this.placePodzolPatch(world, blockPos.east(2).north());
        this.placePodzolPatch(world, blockPos.west().south(2));
        this.placePodzolPatch(world, blockPos.east(2).south(2));

        for (int i = 0; i < 5; i++) {
            int j = random.nextInt(64);
            int k = j % 8;
            int l = j / 8;
            if (k == 0 || k == 7 || l == 0 || l == 7) {
                this.placePodzolPatch(world, blockPos.add(-3 + k, 0, -3 + l));
            }
        }
    }

    private void placePodzolPatch(World world, BlockPos blockPos) {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (Math.abs(i) != 2 || Math.abs(j) != 2) {
                    this.placePodzol(world, blockPos.add(i, 0, j));
                }
            }
        }
    }

    private void placePodzol(World world, BlockPos blockPos) {
        for (int i = 2; i >= -3; i--) {
            BlockPos blockPos2 = blockPos.up(i);
            BlockState blockState = world.getBlockState(blockPos2);
            Block block = blockState.getBlock();
            if (block == Blocks.GRASS || block == Blocks.DIRT) {
                this.setBlockState(world, blockPos2, PODZOL);
                break;
            }

            if (blockState.getMaterial() != Material.AIR && i < 0) {
                break;
            }
        }
    }
}

