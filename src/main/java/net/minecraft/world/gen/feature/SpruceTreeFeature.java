package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ModifiableTestableWorld;

public class SpruceTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.getDefaultState();

    public SpruceTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory, boolean emitNeighborBlockUpdates) {
        super(configFactory, emitNeighborBlockUpdates);
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = random.nextInt(4) + 6;
        int j = 1 + random.nextInt(2);
        int k = i - j;
        int l = 2 + random.nextInt(2);
        boolean bl = true;
        if (pos.getY() >= 1 && pos.getY() + i + 1 <= 256) {
            for (int m = pos.getY(); m <= pos.getY() + 1 + i && bl; m++) {
                int n;
                if (m - pos.getY() < j) {
                    n = 0;
                } else {
                    n = l;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int p = pos.getX() - n; p <= pos.getX() + n && bl; p++) {
                    for (int q = pos.getZ() - n; q <= pos.getZ() + n && bl; q++) {
                        if (m >= 0 && m < 256) {
                            mutable.set(p, m, q);
                            if (!isAirOrLeaves(world, mutable)) {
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

            if (isDirtOrGrass(world, pos.down()) && pos.getY() < 256 - i - 1) {
                this.setToDirt(world, pos.down());
                int r = random.nextInt(2);
                int s = 1;
                int t = 0;

                for (int u = 0; u <= k; u++) {
                    int v = pos.getY() + i - u;

                    for (int w = pos.getX() - r; w <= pos.getX() + r; w++) {
                        int x = w - pos.getX();

                        for (int y = pos.getZ() - r; y <= pos.getZ() + r; y++) {
                            int z = y - pos.getZ();
                            if (Math.abs(x) != r || Math.abs(z) != r || r <= 0) {
                                BlockPos blockPos = new BlockPos(w, v, y);
                                if (isAirOrLeaves(world, blockPos) || isReplaceablePlant(world, blockPos)) {
                                    this.setBlockState(logPositions, world, blockPos, LEAVES, blockBox);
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
                    if (isAirOrLeaves(world, pos.up(bb))) {
                        this.setBlockState(logPositions, world, pos.up(bb), LOG, blockBox);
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

