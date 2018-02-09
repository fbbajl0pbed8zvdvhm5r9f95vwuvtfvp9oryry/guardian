package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class BirchTreeFeature extends AbstractTreeFeature<FeatureConfiguration> {
    private static final BlockState LOG = Blocks.BIRCH_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.BIRCH_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false);
    private final boolean tall;

    public BirchTreeFeature(boolean bl, boolean bl2) {
        super(bl);
        this.tall = bl2;
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = random.nextInt(3) + 5;
        if (this.tall) {
            i += random.nextInt(7);
        }

        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!this.canReplace(worldAccess.getBlockState(mutable.set(l, j, m)).getBlock())) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
            if ((block == Blocks.GRASS_BLOCK || Block.isDirt(block) || block == Blocks.FARMLAND) && blockPos.getY() < 256 - i - 1) {
                this.placeDirt(worldAccess, blockPos.down());

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 1 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                BlockState blockState = worldAccess.getBlockState(blockPos2);
                                if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                                    this.setBlockState(worldAccess, blockPos2, LEAVES);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockState blockState2 = worldAccess.getBlockState(blockPos.up(u));
                    if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES) {
                        this.setBlockState(worldAccess, blockPos.up(u), LOG);
                    }
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

