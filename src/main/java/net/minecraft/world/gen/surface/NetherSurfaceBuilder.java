package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.noise.PerlinNoise;

public class NetherSurfaceBuilder implements SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultState();
    private static final BlockState NETHERRACK = Blocks.NETHERRACK.defaultState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultState();
    private static final BlockState SOUL_SAND = Blocks.SOUL_SAND.defaultState();
    private static final BlockState f_86550599 = Blocks.LAVA.defaultState();
    protected long seed;
    protected PerlinNoise decorationNoise;

    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        int l,
        long m,
        BaseSurfaceBuilderConfiguration baseSurfaceBuilderConfiguration
    ) {
        int n = l + 1;
        int o = i & 15;
        int p = j & 15;
        double e = 0.03125;
        boolean bl = this.decorationNoise.noise(i * 0.03125, j * 0.03125, 0.0) + random.nextDouble() * 0.2 > 0.0;
        boolean bl2 = this.decorationNoise.noise(i * 0.03125, 109.0, j * 0.03125) + random.nextDouble() * 0.2 > 0.0;
        int q = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int r = -1;
        BlockState blockState = NETHERRACK;
        BlockState blockState2 = NETHERRACK;

        for (int s = 127; s >= 0; s--) {
            mutable.set(o, s, p);
            BlockState blockState3 = chunkAccess.getBlockState(mutable);
            if (blockState3.getBlock() != null && !blockState3.isAir()) {
                if (blockState3.getBlock() == Blocks.NETHERRACK) {
                    if (r == -1) {
                        if (q <= 0) {
                            blockState = AIR;
                            blockState2 = NETHERRACK;
                        } else if (s >= n - 4 && s <= n + 1) {
                            blockState = NETHERRACK;
                            blockState2 = NETHERRACK;
                            if (bl2) {
                                blockState = GRAVEL;
                                blockState2 = NETHERRACK;
                            }

                            if (bl) {
                                blockState = SOUL_SAND;
                                blockState2 = SOUL_SAND;
                            }
                        }

                        if (s < n && (blockState == null || blockState.isAir())) {
                            blockState = f_86550599;
                        }

                        r = q;
                        if (s >= n - 1) {
                            chunkAccess.setBlockState(mutable, blockState);
                        } else {
                            chunkAccess.setBlockState(mutable, blockState2);
                        }
                    } else if (r > 0) {
                        r--;
                        chunkAccess.setBlockState(mutable, blockState2);
                    }
                }
            } else {
                r = -1;
            }
        }
    }

    @Override
    public void prepare(long l) {
        if (this.seed != l || this.decorationNoise == null) {
            this.decorationNoise = new PerlinNoise(new WorldGenRandom(l), 4);
        }

        this.seed = l;
    }
}

