package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class AcaciaTreeFeature extends AbstractTreeFeature<FeatureConfiguration> {
    private static final BlockState LOG = Blocks.ACACIA_LOG.defaultState();
    private static final BlockState LEAVES = Blocks.ACACIA_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false);

    public AcaciaTreeFeature(boolean bl) {
        super(bl);
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        int i = random.nextInt(3) + random.nextInt(3) + 5;
        boolean bl = true;
        if (blockPos.getY() >= 1 && blockPos.getY() + i + 1 <= 256) {
            for (int j = blockPos.getY(); j <= blockPos.getY() + 1 + i; j++) {
                int k = 1;
                if (j == blockPos.getY()) {
                    k = 0;
                }

                if (j >= blockPos.getY() + 1 + i - 2) {
                    k = 2;
                }

                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int l = blockPos.getX() - k; l <= blockPos.getX() + k && bl; l++) {
                    for (int m = blockPos.getZ() - k; m <= blockPos.getZ() + k && bl; m++) {
                        if (j < 0 || j >= 256) {
                            bl = false;
                        } else if (!this.canReplace(worldAccess.getBlockState(mutable.set(l, j, m)).getBlock())) {
                            bl = false;
                        }
                    }
                }
            }

            if (!bl) {
                return false;
            }

            Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
            if ((block == Blocks.GRASS_BLOCK || Block.isDirt(block)) && blockPos.getY() < 256 - i - 1) {
                this.placeDirt(worldAccess, blockPos.down());
                Direction direction = Direction.Plane.HORIZONTAL.pick(random);
                int n = i - random.nextInt(4) - 1;
                int o = 3 - random.nextInt(3);
                int p = blockPos.getX();
                int q = blockPos.getZ();
                int r = 0;

                for (int s = 0; s < i; s++) {
                    int t = blockPos.getY() + s;
                    if (s >= n && o > 0) {
                        p += direction.getOffsetX();
                        q += direction.getOffsetZ();
                        o--;
                    }

                    BlockPos blockPos2 = new BlockPos(p, t, q);
                    BlockState blockState = worldAccess.getBlockState(blockPos2);
                    if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
                        this.placeLog(worldAccess, blockPos2);
                        r = t;
                    }
                }

                BlockPos blockPos3 = new BlockPos(p, r, q);

                for (int u = -3; u <= 3; u++) {
                    for (int v = -3; v <= 3; v++) {
                        if (Math.abs(u) != 3 || Math.abs(v) != 3) {
                            this.placeLeaves(worldAccess, blockPos3.add(u, 0, v));
                        }
                    }
                }

                blockPos3 = blockPos3.up();

                for (int w = -1; w <= 1; w++) {
                    for (int x = -1; x <= 1; x++) {
                        this.placeLeaves(worldAccess, blockPos3.add(w, 0, x));
                    }
                }

                this.placeLeaves(worldAccess, blockPos3.east(2));
                this.placeLeaves(worldAccess, blockPos3.west(2));
                this.placeLeaves(worldAccess, blockPos3.south(2));
                this.placeLeaves(worldAccess, blockPos3.north(2));
                p = blockPos.getX();
                q = blockPos.getZ();
                Direction direction2 = Direction.Plane.HORIZONTAL.pick(random);
                if (direction2 != direction) {
                    int y = n - random.nextInt(2) - 1;
                    int z = 1 + random.nextInt(3);
                    r = 0;

                    for (int ab = y; ab < i && z > 0; z--) {
                        if (ab >= 1) {
                            int bb = blockPos.getY() + ab;
                            p += direction2.getOffsetX();
                            q += direction2.getOffsetZ();
                            BlockPos blockPos4 = new BlockPos(p, bb, q);
                            BlockState blockState2 = worldAccess.getBlockState(blockPos4);
                            if (blockState2.isAir() || blockState2.getMaterial() == Material.LEAVES) {
                                this.placeLog(worldAccess, blockPos4);
                                r = bb;
                            }
                        }

                        ab++;
                    }

                    if (r > 0) {
                        BlockPos blockPos5 = new BlockPos(p, r, q);

                        for (int cb = -2; cb <= 2; cb++) {
                            for (int db = -2; db <= 2; db++) {
                                if (Math.abs(cb) != 2 || Math.abs(db) != 2) {
                                    this.placeLeaves(worldAccess, blockPos5.add(cb, 0, db));
                                }
                            }
                        }

                        blockPos5 = blockPos5.up();

                        for (int eb = -1; eb <= 1; eb++) {
                            for (int fb = -1; fb <= 1; fb++) {
                                this.placeLeaves(worldAccess, blockPos5.add(eb, 0, fb));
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

    private void placeLog(WorldAccess worldAccess, BlockPos blockPos) {
        this.setBlockState(worldAccess, blockPos, LOG);
    }

    private void placeLeaves(WorldAccess worldAccess, BlockPos blockPos) {
        BlockState blockState = worldAccess.getBlockState(blockPos);
        if (blockState.isAir() || blockState.getMaterial() == Material.LEAVES) {
            this.setBlockState(worldAccess, blockPos, LEAVES);
        }
    }
}

