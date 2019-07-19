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

public class PineFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState TRUNK;
    private static final BlockState LEAF;

    public PineFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function, false);
    }

    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(5) + 7;
        int j = i - random.nextInt(2) - 3;
        int k = i - j;
        int l = 1 + random.nextInt(k + 1);
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            boolean bl = true;

            int q;
            int t;
            int u;
            int r;
            for(q = blockPos.getY(); q <= blockPos.getY() + 1 + i && bl; ++q) {
                int n = true;
                if (q - blockPos.getY() < j) {
                    r = 0;
                } else {
                    r = l;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(t = blockPos.getX() - r; t <= blockPos.getX() + r && bl; ++t) {
                    for(u = blockPos.getZ() - r; u <= blockPos.getZ() + r && bl; ++u) {
                        if (q >= 0 && q < 256) {
                            if (!isFree(levelSimulatedRW, mutableBlockPos.set(t, q, u))) {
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
            } else if (isGrassOrDirt(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());
                q = 0;

                for(r = blockPos.getY() + i; r >= blockPos.getY() + j; --r) {
                    for(int s = blockPos.getX() - q; s <= blockPos.getX() + q; ++s) {
                        t = s - blockPos.getX();

                        for(u = blockPos.getZ() - q; u <= blockPos.getZ() + q; ++u) {
                            int v = u - blockPos.getZ();
                            if (Math.abs(t) != q || Math.abs(v) != q || q <= 0) {
                                BlockPos blockPos2 = new BlockPos(s, r, u);
                                if (isAirOrLeaves(levelSimulatedRW, blockPos2)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos2, LEAF, boundingBox);
                                }
                            }
                        }
                    }

                    if (q >= 1 && r == blockPos.getY() + j + 1) {
                        --q;
                    } else if (q < l) {
                        ++q;
                    }
                }

                for(r = 0; r < i - 1; ++r) {
                    if (isAirOrLeaves(levelSimulatedRW, blockPos.above(r))) {
                        this.setBlock(set, levelSimulatedRW, blockPos.above(r), TRUNK, boundingBox);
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
        TRUNK = Blocks.SPRUCE_LOG.defaultBlockState();
        LEAF = Blocks.SPRUCE_LEAVES.defaultBlockState();
    }
}

