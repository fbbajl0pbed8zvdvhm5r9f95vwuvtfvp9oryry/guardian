package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class DefaultSurfaceBuilder implements SurfaceBuilder {
    @Override
    public void build(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, int l, long m) {
        this.build(random, chunkAccess, biome, i, j, k, d, biome.getSurfaceBlock(), biome.getSubsurfaceBlock(), l);
    }

    protected void build(
        Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l
    ) {
        BlockState blockState3 = blockState;
        BlockState blockState4 = blockState2;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int m = -1;
        int n = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int o = i & 15;
        int p = j & 15;

        for (int q = 5; q >= 0; q--) {
            if (q <= random.nextInt(5)) {
                chunkAccess.setBlockState(mutable.set(o, q, p), Blocks.BEDROCK.defaultState());
            }
        }

        for (int r = k; r >= 0; r--) {
            mutable.set(o, r, p);
            BlockState blockState5 = chunkAccess.getBlockState(mutable);
            if (blockState5.getMaterial() == Material.AIR) {
                m = -1;
            } else if (blockState5.getBlock() == Blocks.STONE) {
                if (m == -1) {
                    if (n <= 0) {
                        blockState3 = Blocks.AIR.defaultState();
                        blockState4 = Blocks.STONE.defaultState();
                    } else if (r >= l - 4 && r <= l + 1) {
                        blockState3 = blockState;
                        blockState4 = blockState2;
                    }

                    if (r < l && (blockState3 == null || blockState3.getMaterial() == Material.AIR)) {
                        if (biome.getTemperature(mutable.set(i, r, j)) < 0.15F) {
                            blockState3 = Blocks.ICE.defaultState();
                        } else {
                            blockState3 = Blocks.WATER.defaultState();
                        }

                        mutable.set(o, r, p);
                    }

                    m = n;
                    if (r >= l - 1) {
                        chunkAccess.setBlockState(mutable, blockState3);
                    } else if (r < l - 7 - n) {
                        blockState3 = Blocks.AIR.defaultState();
                        blockState4 = Blocks.STONE.defaultState();
                        chunkAccess.setBlockState(mutable, Blocks.GRAVEL.defaultState());
                    } else {
                        chunkAccess.setBlockState(mutable, blockState4);
                    }
                } else if (m > 0) {
                    m--;
                    chunkAccess.setBlockState(mutable, blockState4);
                    if (m == 0 && blockState4.getBlock() == Blocks.SAND && n > 1) {
                        m = random.nextInt(4) + Math.max(0, r - 63);
                        blockState4 = blockState4.getBlock() == Blocks.RED_SAND ? Blocks.RED_SANDSTONE.defaultState() : Blocks.SANDSTONE.defaultState();
                    }
                }
            }
        }
    }
}

