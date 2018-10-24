package net.minecraft.world.gen.surface;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.noise.PerlinNoise;

public class NetherSurfaceBuilder extends SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultState();
    private static final BlockState NETHERRACK = Blocks.NETHERRACK.defaultState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultState();
    private static final BlockState SOUL_SAND = Blocks.SOUL_SAND.defaultState();
    protected long seed;
    protected PerlinNoise decorationNoise;

    public NetherSurfaceBuilder(Function<Dynamic<?>, ? extends BaseSurfaceBuilderConfiguration> function) {
        super(function);
    }

    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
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
        BlockState blockState3 = NETHERRACK;
        BlockState blockState4 = NETHERRACK;

        for (int s = 127; s >= 0; s--) {
            mutable.set(o, s, p);
            BlockState blockState5 = chunkAccess.getBlockState(mutable);
            if (blockState5.getBlock() != null && !blockState5.isAir()) {
                if (blockState5.getBlock() == blockState.getBlock()) {
                    if (r == -1) {
                        if (q <= 0) {
                            blockState3 = AIR;
                            blockState4 = NETHERRACK;
                        } else if (s >= n - 4 && s <= n + 1) {
                            blockState3 = NETHERRACK;
                            blockState4 = NETHERRACK;
                            if (bl2) {
                                blockState3 = GRAVEL;
                                blockState4 = NETHERRACK;
                            }

                            if (bl) {
                                blockState3 = SOUL_SAND;
                                blockState4 = SOUL_SAND;
                            }
                        }

                        if (s < n && (blockState3 == null || blockState3.isAir())) {
                            blockState3 = blockState2;
                        }

                        r = q;
                        if (s >= n - 1) {
                            chunkAccess.setBlockState(mutable, blockState3, false);
                        } else {
                            chunkAccess.setBlockState(mutable, blockState4, false);
                        }
                    } else if (r > 0) {
                        r--;
                        chunkAccess.setBlockState(mutable, blockState4, false);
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

