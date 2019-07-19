package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class SwampTreeFeature extends AbstractTreeFeature<NoneFeatureConfiguration> {
    private static final BlockState TRUNK = Blocks.OAK_LOG.defaultBlockState();
    private static final BlockState LEAF = Blocks.OAK_LEAVES.defaultBlockState();

    public SwampTreeFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function, false);
    }

    @Override
    public boolean doPlace(Set<BlockPos> set, LevelSimulatedRW levelSimulatedRW, Random random, BlockPos blockPos, BoundingBox boundingBox) {
        int i = random.nextInt(4) + 5;
        blockPos = levelSimulatedRW.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, blockPos);
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 3;
                }

                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j >= 0 && j < 256) {
                            mutableBlockPos.set(l, j, m);
                            if (!isAirOrLeaves(levelSimulatedRW, mutableBlockPos)) {
                                if (isBlockWater(levelSimulatedRW, mutableBlockPos)) {
                                    if (j > blockPos.getY()) {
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

            if (isGrassOrDirt(levelSimulatedRW, blockPos.below()) && blockPos.getY() < 256 - i - 1) {
                this.setDirtAt(levelSimulatedRW, blockPos.below());

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 2 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                if (isAirOrLeaves(levelSimulatedRW, blockPos2) || isReplaceablePlant(levelSimulatedRW, blockPos2)) {
                                    this.setBlock(set, levelSimulatedRW, blockPos2, LEAF, boundingBox);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockPos blockPos3 = blockPos.above(u);
                    if (isAirOrLeaves(levelSimulatedRW, blockPos3) || isBlockWater(levelSimulatedRW, blockPos3)) {
                        this.setBlock(set, levelSimulatedRW, blockPos3, TRUNK, boundingBox);
                    }
                }

                for (int v = blockPos.getY() - 3 + i; v <= blockPos.getY() + i; v++) {
                    int w = v - (blockPos.getY() + i);
                    int x = 2 - w / 2;
                    BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

                    for (int y = blockPos.getX() - x; y <= blockPos.getX() + x; y++) {
                        for (int z = blockPos.getZ() - x; z <= blockPos.getZ() + x; z++) {
                            mutableBlockPos2.set(y, v, z);
                            if (isLeaves(levelSimulatedRW, mutableBlockPos2)) {
                                BlockPos blockPos4 = mutableBlockPos2.west();
                                BlockPos blockPos5 = mutableBlockPos2.east();
                                BlockPos blockPos6 = mutableBlockPos2.north();
                                BlockPos blockPos7 = mutableBlockPos2.south();
                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos4)) {
                                    this.addVine(levelSimulatedRW, blockPos4, VineBlock.EAST);
                                }

                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos5)) {
                                    this.addVine(levelSimulatedRW, blockPos5, VineBlock.WEST);
                                }

                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos6)) {
                                    this.addVine(levelSimulatedRW, blockPos6, VineBlock.SOUTH);
                                }

                                if (random.nextInt(4) == 0 && isAir(levelSimulatedRW, blockPos7)) {
                                    this.addVine(levelSimulatedRW, blockPos7, VineBlock.NORTH);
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

    private void addVine(LevelSimulatedRW levelSimulatedRW, BlockPos blockPos, BooleanProperty booleanProperty) {
        BlockState blockState = Blocks.VINE.defaultBlockState().setValue(booleanProperty, true);
        this.setBlock(levelSimulatedRW, blockPos, blockState);
        int i = 4;

        for (BlockPos var6 = blockPos.below(); isAir(levelSimulatedRW, var6) && i > 0; i--) {
            this.setBlock(levelSimulatedRW, var6, blockState);
            var6 = var6.below();
        }
    }
}

