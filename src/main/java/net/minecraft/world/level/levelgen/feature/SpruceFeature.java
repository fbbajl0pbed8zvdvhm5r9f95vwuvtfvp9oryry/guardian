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
    private static final BlockState TRUNK = Blocks.SPRUCE_LOG.defaultBlockState();
    private static final BlockState LEAF = Blocks.SPRUCE_LEAVES.defaultBlockState();

    public SpruceFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function, boolean bl) {
        super(function, bl);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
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

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for (int p = blockPos.getX() - n; p <= blockPos.getX() + n && bl; p++) {
                    for (int q = blockPos.getZ() - n; q <= blockPos.getZ() + n && bl; q++) {
                        if (m >= 0 && m < 256) {
                            mutableBlockPos.set(p, m, q);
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
            }

            if (isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());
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
                                if (isAirOrLeaves(levelSimulatedRW, blockPos2) || isReplaceablePlant(levelSimulatedRW, blockPos2)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos2, LEAF, boundingBox);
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
                    if (isAirOrLeaves(levelSimulatedRW, blockPos.above(bb))) {
                        this.setBlock(set, levelSimulatedRW, blockPos.above(bb), TRUNK, boundingBox);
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

