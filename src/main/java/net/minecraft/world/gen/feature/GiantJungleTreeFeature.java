package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class GiantJungleTreeFeature extends GiantTreeFeature<FeatureConfiguration> {
    public GiantJungleTreeFeature(boolean bl, int i, int j, BlockState blockState, BlockState blockState2) {
        super(bl, i, j, blockState, blockState2);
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

        this.placeLeaves(worldAccess, blockPos.up(i), 2);

        for (int j = blockPos.getY() + i - 2 - random.nextInt(4); j > blockPos.getY() + i / 2; j -= 2 + random.nextInt(4)) {
            float f = random.nextFloat() * (float) (Math.PI * 2);
            int k = blockPos.getX() + (int)(0.5F + MathHelper.cos(f) * 4.0F);
            int l = blockPos.getZ() + (int)(0.5F + MathHelper.sin(f) * 4.0F);

            for (int m = 0; m < 5; m++) {
                k = blockPos.getX() + (int)(1.5F + MathHelper.cos(f) * m);
                l = blockPos.getZ() + (int)(1.5F + MathHelper.sin(f) * m);
                this.setBlockState(worldAccess, new BlockPos(k, j - 3 + m / 2, l), this.log);
            }

            int n = 1 + random.nextInt(2);
            int o = j;

            for (int p = o - n; p <= o; p++) {
                int q = p - o;
                this.placeLeavesRing(worldAccess, new BlockPos(k, p, l), 1 - q);
            }
        }

        for (int r = 0; r < i; r++) {
            BlockPos blockPos2 = blockPos.up(r);
            if (this.canReplace(worldAccess.getBlockState(blockPos2).getBlock())) {
                this.setBlockState(worldAccess, blockPos2, this.log);
                if (r > 0) {
                    this.placeVine(worldAccess, random, blockPos2.west(), VineBlock.EAST);
                    this.placeVine(worldAccess, random, blockPos2.north(), VineBlock.SOUTH);
                }
            }

            if (r < i - 1) {
                BlockPos blockPos3 = blockPos2.east();
                if (this.canReplace(worldAccess.getBlockState(blockPos3).getBlock())) {
                    this.setBlockState(worldAccess, blockPos3, this.log);
                    if (r > 0) {
                        this.placeVine(worldAccess, random, blockPos3.east(), VineBlock.WEST);
                        this.placeVine(worldAccess, random, blockPos3.north(), VineBlock.SOUTH);
                    }
                }

                BlockPos blockPos4 = blockPos2.south().east();
                if (this.canReplace(worldAccess.getBlockState(blockPos4).getBlock())) {
                    this.setBlockState(worldAccess, blockPos4, this.log);
                    if (r > 0) {
                        this.placeVine(worldAccess, random, blockPos4.east(), VineBlock.WEST);
                        this.placeVine(worldAccess, random, blockPos4.south(), VineBlock.NORTH);
                    }
                }

                BlockPos blockPos5 = blockPos2.south();
                if (this.canReplace(worldAccess.getBlockState(blockPos5).getBlock())) {
                    this.setBlockState(worldAccess, blockPos5, this.log);
                    if (r > 0) {
                        this.placeVine(worldAccess, random, blockPos5.west(), VineBlock.EAST);
                        this.placeVine(worldAccess, random, blockPos5.south(), VineBlock.NORTH);
                    }
                }
            }
        }

        return true;
    }

    private void placeVine(WorldAccess worldAccess, Random random, BlockPos blockPos, BooleanProperty booleanProperty) {
        if (random.nextInt(3) > 0 && worldAccess.isAir(blockPos)) {
            this.setBlockState(worldAccess, blockPos, Blocks.VINE.defaultState().set(booleanProperty, true));
        }
    }

    private void placeLeaves(WorldAccess worldAccess, BlockPos blockPos, int i) {
        int j = 2;

        for (int k = -2; k <= 0; k++) {
            this.placeLeavesRingStrict(worldAccess, blockPos.up(k), i + 1 - k);
        }
    }
}

