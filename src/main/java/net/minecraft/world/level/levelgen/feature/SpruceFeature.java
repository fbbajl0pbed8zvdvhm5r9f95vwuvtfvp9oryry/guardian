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

public class SpruceFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState TRUNK;
    private static final BlockState LEAF;

    public SpruceFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl) {
        super(function, bl);
    }

    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(4) + 6;
        int j = 1 + random.nextInt(2);
        int k = i - j;
        int l = 2 + random.nextInt(2);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            int r;
            int s;
            int p;
            int v;
            for(r = blockPos.getY(); r <= blockPos.getY() + 1 + i && bl; ++r) {
                if (r - blockPos.getY() < j) {
                    s = 0;
                } else {
                    s = l;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(p = blockPos.getX() - s; p <= blockPos.getX() + s && bl; ++p) {
                    for(v = blockPos.getZ() - s; v <= blockPos.getZ() + s && bl; ++v) {
                        if (r >= 0 && r < 256) {
                            mutableBlockPos.set(p, r, v);
                            if (!isAirOrLeaves(levelSimulatedRW, mutableBlockPos)) {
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
                r = random.nextInt(2);
                s = 1;
                int t = 0;

                for(p = 0; p <= k; ++p) {
                    v = blockPos.getY() + i - p;

                    for(int w = blockPos.getX() - r; w <= blockPos.getX() + r; ++w) {
                        int x = w - blockPos.getX();

                        for(int y = blockPos.getZ() - r; y <= blockPos.getZ() + r; ++y) {
                            int z = y - blockPos.getZ();
                            if (Math.abs(x) != r || Math.abs(z) != r || r <= 0) {
                                BlockPos blockPos2 = new BlockPos(w, v, y);
                                if (isAirOrLeaves(levelSimulatedRW, blockPos2) || isReplaceablePlant(levelSimulatedRW, blockPos2)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos2, LEAF, boundingBox);
                                }
                            }
                        }
                    }

                    if (r >= s) {
                        r = t;
                        t = 1;
                        ++s;
                        if (s > l) {
                            s = l;
                        }
                    } else {
                        ++r;
                    }
                }

                p = random.nextInt(3);

                for(v = 0; v < i - p; ++v) {
                    if (isAirOrLeaves(levelSimulatedRW, blockPos.above(v))) {
                        this.setBlock(set, levelSimulatedRW, blockPos.above(v), TRUNK, boundingBox);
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

