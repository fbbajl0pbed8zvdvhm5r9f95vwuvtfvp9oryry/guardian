package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.ModifiableTestableWorld;

public class SwampTreeFeature extends AbstractTreeFeature<DefaultFeatureConfig> {
    private static final BlockState LOG = Blocks.OAK_LOG.getDefaultState();
    private static final BlockState LEAVES = Blocks.OAK_LEAVES.getDefaultState();

    public SwampTreeFeature(Function<Dynamic<?>, ? extends DefaultFeatureConfig> configFactory) {
        super(configFactory, false);
    }

    @Override
    public boolean generate(Set<BlockPos> logPositions, ModifiableTestableWorld world, Random random, BlockPos pos, BlockBox blockBox) {
        int i = random.nextInt(4) + 5;
        pos = world.getTopPosition(Heightmap.Type.OCEAN_FLOOR, pos);
        boolean bl = true;
        if (pos.getY() >= 1 && pos.getY() + i + 1 <= 256) {
            for (int j = pos.getY(); j <= pos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == pos.getY()) {
                    k = 0;
                }

                if (j >= pos.getY() + 1 + i - 2) {
                    k = 3;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = pos.getX() - k; l <= pos.getX() + k && bl; l++) {
                    for (int m = pos.getZ() - k; m <= pos.getZ() + k && bl; m++) {
                        if (j >= 0 && j < 256) {
                            mutable.set(l, j, m);
                            if (!isAirOrLeaves(world, mutable)) {
                                if (isWater(world, mutable)) {
                                    if (j > pos.getY()) {
                                        bl = false;
                                    }
                                } else {
                                    bl = false;
                                }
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

            if (isNaturalDirtOrGrass(world, pos.down()) && pos.getY() < 256 - i - 1) {
                this.setToDirt(world, pos.down());

                for (int n = pos.getY() - 3 + i; n <= pos.getY() + i; n++) {
                    int o = n - (pos.getY() + i);
                    int p = 2 - o / 2;

                    for (int q = pos.getX() - p; q <= pos.getX() + p; q++) {
                        int r = q - pos.getX();

                        for (int s = pos.getZ() - p; s <= pos.getZ() + p; s++) {
                            int t = s - pos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos = new BlockPos(q, n, s);
                                if (isAirOrLeaves(world, blockPos) || isReplaceablePlant(world, blockPos)) {
                                    this.setBlockState(logPositions, world, blockPos, LEAVES, blockBox);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockPos blockPos2 = pos.up(u);
                    if (isAirOrLeaves(world, blockPos2) || isWater(world, blockPos2)) {
                        this.setBlockState(logPositions, world, blockPos2, LOG, blockBox);
                    }
                }

                for (int v = pos.getY() - 3 + i; v <= pos.getY() + i; v++) {
                    int w = v - (pos.getY() + i);
                    int x = 2 - w / 2;
                    BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                    for (int y = pos.getX() - x; y <= pos.getX() + x; y++) {
                        for (int z = pos.getZ() - x; z <= pos.getZ() + x; z++) {
                            mutable2.set(y, v, z);
                            if (isLeaves(world, mutable2)) {
                                BlockPos blockPos3 = mutable2.west();
                                BlockPos blockPos4 = mutable2.east();
                                BlockPos blockPos5 = mutable2.north();
                                BlockPos blockPos6 = mutable2.south();
                                if (random.nextInt(4) == 0 && isAir(world, blockPos3)) {
                                    this.makeVines(world, blockPos3, VineBlock.EAST);
                                }

                                if (random.nextInt(4) == 0 && isAir(world, blockPos4)) {
                                    this.makeVines(world, blockPos4, VineBlock.WEST);
                                }

                                if (random.nextInt(4) == 0 && isAir(world, blockPos5)) {
                                    this.makeVines(world, blockPos5, VineBlock.SOUTH);
                                }

                                if (random.nextInt(4) == 0 && isAir(world, blockPos6)) {
                                    this.makeVines(world, blockPos6, VineBlock.NORTH);
                                }
                            }
                        }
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

    private void makeVines(ModifiableTestableWorld world, BlockPos pos, BooleanProperty directionProperty) {
        BlockState blockState = Blocks.VINE.getDefaultState().with(directionProperty, true);
        this.setBlockState(world, pos, blockState);
        int i = 4;

        for (BlockPos var6 = pos.down(); isAir(world, var6) && i > 0; i--) {
            this.setBlockState(world, var6, blockState);
            var6 = var6.down();
        }
    }
}

