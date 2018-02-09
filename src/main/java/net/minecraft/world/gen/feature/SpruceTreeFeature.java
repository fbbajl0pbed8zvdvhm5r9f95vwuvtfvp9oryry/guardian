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

public class SpruceTreeFeature extends AbstractTreeFeature<FeatureConfiguration> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false);

    public SpruceTreeFeature(boolean bl) {
        super(bl);
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = random.nextInt(4) + 6;
        int j = 1 + random.nextInt(2);
        int k = i - j;
        int l = 2 + random.nextInt(2);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int m = blockPos.getY(); m <= blockPos.getY() + 1 + i && bl; m++) {
                int n;
                if (m - blockPos.getY() < j) {
                    n = 0;
                } else {
                    n = l;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int p = blockPos.getX() - n; p <= blockPos.getX() + n && bl; p++) {
                    for (int q = blockPos.getZ() - n; q <= blockPos.getZ() + n && bl; q++) {
                        if (m >= 0 && m < 256) {
                            BlockState blockState = worldAccess.getBlockState(mutable.set(p, m, q));
                            if (!blockState.isAir() && blockState.getMaterial() != Material.LEAVES) {
                                bl = false;
                            }
                        } else {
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
                int r = random.nextInt(2);
                int s = 1;
                int t = 0;

                for (int u = 0; u <= k; u++) {
                    int v = blockPos.getY() + i - u;

                    for (int w = blockPos.getX() - r; w <= blockPos.getX() + r; w++) {
                        int x = w - blockPos.getX();

                        for (int y = blockPos.getZ() - r; y <= blockPos.getZ() + r; y++) {
                            int z = y - blockPos.getZ();
                            if (Math.abs(x) != r || Math.abs(z) != r || r <= 0) {
                                BlockPos blockPos2 = new BlockPos(w, v, y);
                                if (!worldAccess.getBlockState(blockPos2).isSolidRender(worldAccess, blockPos2)) {
                                    this.setBlockState(worldAccess, blockPos2, LEAVES);
                                }
                            }
                        }
                    }

                    if (r >= s) {
                        r = t;
                        t = 1;
                        if (++s > l) {
                            s = l;
                        }
                    } else {
                        r++;
                    }
                }

                int ab = random.nextInt(3);

                for (int bb = 0; bb < i - ab; bb++) {
                    BlockState blockState2 = worldAccess.getBlockState(blockPos.up(bb));
                    if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES) {
                        this.setBlockState(worldAccess, blockPos.up(bb), LOG);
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

