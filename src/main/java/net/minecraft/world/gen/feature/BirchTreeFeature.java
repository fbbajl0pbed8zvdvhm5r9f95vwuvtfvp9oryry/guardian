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

public class BirchTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.BIRCH_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.BIRCH_LEAVES.getDefaultState();
    private final boolean alwaysTall;

    public BirchTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory, boolean emitNeighborBlockUpdates, boolean alwaysTall) {
        super(configFactory, emitNeighborBlockUpdates);
        this.alwaysTall = alwaysTall;
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = random.nextInt(3) + 5;
        if (this.alwaysTall) {
            i += random.nextInt(7);
        }

        boolean bl = true;
        if (pos.getY() >= 1 && pos.getY() + i + 1 <= 256) {
            for (int j = pos.getY(); j <= pos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == pos.getY()) {
                    k = 0;
                }

                if (j >= pos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = pos.getX() - k; l <= pos.getX() + k && bl; l++) {
                    for (int m = pos.getZ() - k; m <= pos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!canTreeReplace(world, mutable.set(l, j, m))) {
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

                for (int n = pos.getY() - 3 + i; n <= pos.getY() + i; n++) {
                    int o = n - (pos.getY() + i);
                    int p = 1 - o / 2;

                    for (int q = pos.getX() - p; q <= pos.getX() + p; q++) {
                        int r = q - pos.getX();

                        for (int s = pos.getZ() - p; s <= pos.getZ() + p; s++) {
                            int t = s - pos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos = new BlockPos(q, n, s);
                                if (isAirOrLeaves(world, blockPos)) {
                                    this.setBlockState(logPositions, world, blockPos, LEAVES, blockBox);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    if (isAirOrLeaves(world, pos.up(u))) {
                        this.setBlockState(logPositions, world, pos.up(u), LOG, blockBox);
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

