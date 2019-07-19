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

public class PineTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.SPRUCE_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.SPRUCE_LEAVES.getDefaultState();

    public PineTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory) {
        super(configFactory, false);
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = random.nextInt(5) + 7;
        int j = i - random.nextInt(2) - 3;
        int k = i - j;
        int l = 1 + random.nextInt(k + 1);
        if (pos.getY() >= 1 && pos.getY() + i + 1 <= 256) {
            boolean bl = true;

            for (int m = pos.getY(); m <= pos.getY() + 1 + i && bl; m++) {
                int n = 1;
                if (m - pos.getY() < j) {
                    n = 0;
                } else {
                    n = l;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int o = pos.getX() - n; o <= pos.getX() + n && bl; o++) {
                    for (int p = pos.getZ() - n; p <= pos.getZ() + n && bl; p++) {
                        if (m < 0 || m >= 256) {
                            bl = false;
                        } else if (!canTreeReplace(world, mutable.set(o, m, p))) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            if (isNaturalDirtOrGrass(world, pos.down()) && pos.getY() < 256 - i - 1) {
                this.setToDirt(world, pos.down());
                int q = 0;

                for (int r = pos.getY() + i; r >= pos.getY() + j; r--) {
                    for (int s = pos.getX() - q; s <= pos.getX() + q; s++) {
                        int t = s - pos.getX();

                        for (int u = pos.getZ() - q; u <= pos.getZ() + q; u++) {
                            int v = u - pos.getZ();
                            if (Math.abs(t) != q || Math.abs(v) != q || q <= 0) {
                                BlockPos blockPos = new BlockPos(s, r, u);
                                if (isAirOrLeaves(world, blockPos)) {
                                    this.setBlockState(logPositions, world, blockPos, LEAVES, blockBox);
                                }
                            }
                        }
                    }

                    if (q >= 1 && r == pos.getY() + j + 1) {
                        q--;
                    } else if (q < l) {
                        q++;
                    }
                }

                for (int w = 0; w < i - 1; w++) {
                    if (isAirOrLeaves(world, pos.up(w))) {
                        this.setBlockState(logPositions, world, pos.up(w), LOG, blockBox);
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

