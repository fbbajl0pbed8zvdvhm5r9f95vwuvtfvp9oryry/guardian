package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class GiantSpruceTreeFeature extends GiantTreeFeature<FeatureConfiguration> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false);
    private static final BlockState PODZOL = Blocks.PODZOL.defaultState();
    private final boolean sparseLeaves;

    public GiantSpruceTreeFeature(boolean bl, boolean bl2) {
        super(bl, 13, 15, LOG, LEAVES);
        this.sparseLeaves = bl2;
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = this.getRandomHeight(random);
        if (!this.canGrow(worldAccess, random, blockPos, i)) {
            return false;
        }

        this.placeLeaves(worldAccess, blockPos.getX(), blockPos.getZ(), blockPos.getY() + i, 0, random);

        for (int j = 0; j < i; j++) {
            BlockState blockState = worldAccess.getBlockState(blockPos.up(j));
            if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                this.setBlockState(worldAccess, blockPos.up(j), this.log);
            }

            if (j < i - 1) {
                blockState = worldAccess.getBlockState(blockPos.add(1, j, 0));
                if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                    this.setBlockState(worldAccess, blockPos.add(1, j, 0), this.log);
                }

                blockState = worldAccess.getBlockState(blockPos.add(1, j, 1));
                if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                    this.setBlockState(worldAccess, blockPos.add(1, j, 1), this.log);
                }

                blockState = worldAccess.getBlockState(blockPos.add(0, j, 1));
                if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                    this.setBlockState(worldAccess, blockPos.add(0, j, 1), this.log);
                }
            }
        }

        this.placeSoil(worldAccess, random, blockPos);
        return true;
    }

    private void placeLeaves(WorldAccess worldAccess, int i, int j, int k, int l, Random random) {
        int m = random.nextInt(5) + (this.sparseLeaves ? this.baseHeight : 3);
        int n = 0;

        for (int o = k - m; o <= k; o++) {
            int p = k - o;
            int q = l + MathHelper.floor((float)p / m * 3.5F);
            this.placeLeavesRingStrict(worldAccess, new BlockPos(i, o, j), q + (p > 0 && q == n && (o & 1) == 0 ? 1 : 0));
            n = q;
        }
    }

    @Override
    public void placeSoil(WorldAccess worldAccess, Random random, BlockPos blockPos) {
        this.placePodzolPatch(worldAccess, blockPos.west().north());
        this.placePodzolPatch(worldAccess, blockPos.east(2).north());
        this.placePodzolPatch(worldAccess, blockPos.west().south(2));
        this.placePodzolPatch(worldAccess, blockPos.east(2).south(2));

        for (int i = 0; i < 5; i++) {
            int j = random.nextInt(64);
            int k = j % 8;
            int l = j / 8;
            if (k == 0 || k == 7 || l == 0 || l == 7) {
                this.placePodzolPatch(worldAccess, blockPos.add(-3 + k, 0, -3 + l));
            }
        }
    }

    private void placePodzolPatch(WorldAccess worldAccess, BlockPos blockPos) {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (Math.abs(i) != 2 || Math.abs(j) != 2) {
                    this.placePodzol(worldAccess, blockPos.add(i, 0, j));
                }
            }
        }
    }

    private void placePodzol(WorldAccess worldAccess, BlockPos blockPos) {
        for (int i = 2; i >= -3; i--) {
            BlockPos blockPos2 = blockPos.up(i);
            BlockState blockState = worldAccess.getBlockState(blockPos2);
            Block block = blockState.getBlock();
            if (block == Blocks.GRASS_BLOCK || Block.isDirt(block)) {
                this.setBlockState(worldAccess, blockPos2, PODZOL);
                break;
            }

            if (!blockState.isAir() && i < 0) {
                break;
            }
        }
    }
}

