package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class BirchFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState LOG;
    private static final BlockState LEAF;
    private final boolean superBirch;

    public BirchFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl, boolean bl2) {
        super(function, bl);
        this.superBirch = bl2;
    }

    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(3) + 5;
        if (this.superBirch) {
            i += random.nextInt(7);
        }

        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            int n;
            int o;
            int q;
            int r;
            for(n = blockPos.getY(); n <= blockPos.getY() + 1 + i; ++n) {
                o = 1;
                if (n == blockPos.getY()) {
                    o = 0;
                }

                if (n >= blockPos.getY() + 1 + i - 2) {
                    o = 2;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(q = blockPos.getX() - o; q <= blockPos.getX() + o && bl; ++q) {
                    for(r = blockPos.getZ() - o; r <= blockPos.getZ() + o && bl; ++r) {
                        if (n >= 0 && n < 256) {
                            if (!isFree(levelSimulatedRW, mutableBlockPos.set(q, n, r))) {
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
            } else if (isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());

                for(n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; ++n) {
                    o = n - (blockPos.getY() + i);
                    int p = 1 - o / 2;

                    for(q = blockPos.getX() - p; q <= blockPos.getX() + p; ++q) {
                        r = q - blockPos.getX();

                        for(int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; ++s) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                if (isAirOrLeaves(levelSimulatedRW, blockPos2)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos2, LEAF, boundingBox);
                                }
                            }
                        }
                    }
                }

                for(n = 0; n < i; ++n) {
                    if (isAirOrLeaves(levelSimulatedRW, blockPos.above(n))) {
                        this.setBlock(set, levelSimulatedRW, blockPos.above(n), LOG, boundingBox);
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

    static {
        LOG = Blocks.BIRCH_LOG.defaultBlockState();
        LEAF = Blocks.BIRCH_LEAVES.defaultBlockState();
    }
}

