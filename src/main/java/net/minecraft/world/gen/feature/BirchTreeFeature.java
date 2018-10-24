package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public class BirchTreeFeature extends AbstractTreeFeature<FlowerConfiguration> {
    private static final BlockState LOG = Blocks.BIRCH_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.BIRCH_LEAVES.defaultState();
    private final boolean tall;

    public BirchTreeFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, boolean bl, boolean bl2) {
        super(function, bl);
        this.tall = bl2;
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, WorldAccess worldAccess, Random random, BlockPos blockPos) {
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
                                if (blockState.isAir() || blockState.is(BlockTags.LEAVES)) {
                                    this.setBlockState(worldAccess, blockPos2, LEAVES);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockState blockState2 = worldAccess.getBlockState(blockPos.up(u));
                    if (blockState2.isAir() || blockState2.is(BlockTags.LEAVES)) {
                        this.setBlockState(set, worldAccess, blockPos.up(u), LOG);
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

