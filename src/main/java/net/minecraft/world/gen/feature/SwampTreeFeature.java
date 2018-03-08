package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class SwampTreeFeature extends AbstractTreeFeature<FeatureConfiguration> {
    private static final BlockState LOG = Blocks.OAK_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.OAK_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false);

    public SwampTreeFeature() {
        super(false);
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = random.nextInt(4) + 5;

        while (worldAccess.getBlockState(blockPos.down()).getFluidState().getFluid() == Fluids.EMPTY) {
            blockPos = blockPos.down();
        }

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

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j >= 0 && j < 256) {
                            BlockState blockState = worldAccess.getBlockState(mutable.set(l, j, m));
                            Block block = blockState.getBlock();
                            if (!blockState.isAir() && blockState.getMaterial() != Material.LEAVES) {
                                if (block == Blocks.WATER) {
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

            Block block2 = worldAccess.getBlockState(blockPos.down()).getBlock();
            if ((block2 == Blocks.GRASS_BLOCK || Block.isDirt(block2)) && blockPos.getY() < 256 - i - 1) {
                this.placeDirt(worldAccess, blockPos.down());

                for (int n = blockPos.getY() - 3 + i; n <= blockPos.getY() + i; n++) {
                    int o = n - (blockPos.getY() + i);
                    int p = 2 - o / 2;

                    for (int q = blockPos.getX() - p; q <= blockPos.getX() + p; q++) {
                        int r = q - blockPos.getX();

                        for (int s = blockPos.getZ() - p; s <= blockPos.getZ() + p; s++) {
                            int t = s - blockPos.getZ();
                            if (Math.abs(r) != p || Math.abs(t) != p || random.nextInt(2) != 0 && o != 0) {
                                BlockPos blockPos2 = new BlockPos(q, n, s);
                                if (!worldAccess.getBlockState(blockPos2).isSolidRender(worldAccess, blockPos2)) {
                                    this.setBlockState(worldAccess, blockPos2, LEAVES);
                                }
                            }
                        }
                    }
                }

                for (int u = 0; u < i; u++) {
                    BlockState blockState2 = worldAccess.getBlockState(blockPos.up(u));
                    Block block3 = blockState2.getBlock();
                    if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES || block3 == Blocks.WATER) {
                        this.setBlockState(worldAccess, blockPos.up(u), LOG);
                    }
                }

                for (int v = blockPos.getY() - 3 + i; v <= blockPos.getY() + i; v++) {
                    int w = v - (blockPos.getY() + i);
                    int x = 2 - w / 2;
                    BlockPos.Mutable mutable2 = new BlockPos.Mutable();

                    for (int y = blockPos.getX() - x; y <= blockPos.getX() + x; y++) {
                        for (int z = blockPos.getZ() - x; z <= blockPos.getZ() + x; z++) {
                            mutable2.set(y, v, z);
                            if (worldAccess.getBlockState(mutable2).getMaterial() == Material.LEAVES) {
                                BlockPos blockPos3 = mutable2.west();
                                BlockPos blockPos4 = mutable2.east();
                                BlockPos blockPos5 = mutable2.north();
                                BlockPos blockPos6 = mutable2.south();
                                if (random.nextInt(4) == 0 && worldAccess.getBlockState(blockPos3).isAir()) {
                                    this.placeVines(worldAccess, blockPos3, VineBlock.EAST);
                                }

                                if (random.nextInt(4) == 0 && worldAccess.getBlockState(blockPos4).isAir()) {
                                    this.placeVines(worldAccess, blockPos4, VineBlock.WEST);
                                }

                                if (random.nextInt(4) == 0 && worldAccess.getBlockState(blockPos5).isAir()) {
                                    this.placeVines(worldAccess, blockPos5, VineBlock.SOUTH);
                                }

                                if (random.nextInt(4) == 0 && worldAccess.getBlockState(blockPos6).isAir()) {
                                    this.placeVines(worldAccess, blockPos6, VineBlock.NORTH);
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

    private void placeVines(WorldAccess worldAccess, BlockPos blockPos, BooleanProperty booleanProperty) {
        BlockState blockState = Blocks.VINE.defaultState().set(booleanProperty, true);
        this.setBlockState(worldAccess, blockPos, blockState);
        int i = 4;

        for (BlockPos var6 = blockPos.down(); worldAccess.getBlockState(var6).isAir() && i > 0; i--) {
            this.setBlockState(worldAccess, var6, blockState);
            var6 = var6.down();
        }
    }
}

