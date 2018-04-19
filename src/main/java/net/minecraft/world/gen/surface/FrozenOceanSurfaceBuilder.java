package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;

public class FrozenOceanSurfaceBuilder implements SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    protected static final BlockState PACKED_ICE = Blocks.PACKED_ICE.defaultState();
    protected static final BlockState SNOW = Blocks.SNOW.defaultState();
    private static final BlockState f_19964743 = Blocks.STONE.defaultState();
    private static final BlockState AIR = Blocks.AIR.defaultState();
    private static final BlockState GRAVEL = Blocks.GRAVEL.defaultState();
    private static final BlockState ICE = Blocks.ICE.defaultState();
    private static final BlockState f_95608931 = Blocks.WATER.defaultState();
    private PerlinSimplexNoise icebergNoise;
    private PerlinSimplexNoise icebergRoofNoise;
    private long seed;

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
        double e = 0.0;
        double f = 0.0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        float g = biome.getTemperature(mutable.set(i, 63, j));
        double h = Math.min(Math.abs(d), this.icebergNoise.getValue(i * 0.1, j * 0.1));
        if (h > 1.8) {
            double n = 0.09765625;
            double o = Math.abs(this.icebergRoofNoise.getValue(i * 0.09765625, j * 0.09765625));
            e = h * h * 1.2;
            double p = Math.ceil(o * 40.0) + 14.0;
            if (e > p) {
                e = p;
            }

            if (g > 0.1F) {
                e -= 2.0;
            }

            if (e > 2.0) {
                f = l - e - 7.0;
                e += l;
            } else {
                e = 0.0;
            }
        }

        int q = i & 15;
        int r = j & 15;
        BlockState blockState = biome.getSurfaceBuilderConfig().getUnderMaterial();
        BlockState blockState2 = biome.getSurfaceBuilderConfig().getTopMaterial();
        int s = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int t = -1;
        int u = 0;
        int v = 2 + random.nextInt(4);
        int w = l + 18 + random.nextInt(10);

        for (int x = Math.max(k, (int)e + 1); x >= 0; x--) {
            mutable.set(q, x, r);
            if (chunkAccess.getBlockState(mutable).isAir() && x < (int)e && random.nextDouble() > 0.01) {
                chunkAccess.setBlockState(mutable, PACKED_ICE);
            } else if (chunkAccess.getBlockState(mutable).getMaterial() == Material.WATER && x > (int)f && x < l && f != 0.0 && random.nextDouble() > 0.15) {
                chunkAccess.setBlockState(mutable, PACKED_ICE);
            }

            BlockState blockState3 = chunkAccess.getBlockState(mutable);
            if (blockState3.isAir()) {
                t = -1;
            } else if (blockState3.getBlock() == Blocks.STONE) {
                if (t == -1) {
                    if (s <= 0) {
                        blockState2 = AIR;
                        blockState = f_19964743;
                    } else if (x >= l - 4 && x <= l + 1) {
                        blockState2 = biome.getSurfaceBuilderConfig().getTopMaterial();
                        blockState = biome.getSurfaceBuilderConfig().getUnderMaterial();
                    }

                    if (x < l && (blockState2 == null || blockState2.isAir())) {
                        if (biome.getTemperature(mutable.set(i, x, j)) < 0.15F) {
                            blockState2 = ICE;
                        } else {
                            blockState2 = f_95608931;
                        }
                    }

                    t = s;
                    if (x >= l - 1) {
                        chunkAccess.setBlockState(mutable, blockState2);
                    } else if (x < l - 7 - s) {
                        blockState2 = AIR;
                        blockState = f_19964743;
                        chunkAccess.setBlockState(mutable, GRAVEL);
                    } else {
                        chunkAccess.setBlockState(mutable, blockState);
                    }
                } else if (t > 0) {
                    t--;
                    chunkAccess.setBlockState(mutable, blockState);
                    if (t == 0 && blockState.getBlock() == Blocks.SAND && s > 1) {
                        t = random.nextInt(4) + Math.max(0, x - 63);
                        blockState = blockState.getBlock() == Blocks.RED_SAND ? Blocks.RED_SANDSTONE.defaultState() : Blocks.SANDSTONE.defaultState();
                    }
                }
            } else if (blockState3.getBlock() == Blocks.PACKED_ICE && u <= v && x > w) {
                chunkAccess.setBlockState(mutable, SNOW);
                u++;
            }
        }
    }

    @Override
    public void prepare(long l) {
        if (this.seed != l || this.icebergNoise == null || this.icebergRoofNoise == null) {
            Random random = new WorldGenRandom(l);
            this.icebergNoise = new PerlinSimplexNoise(random, 4);
            this.icebergRoofNoise = new PerlinSimplexNoise(random, 1);
        }

        this.seed = l;
    }
}

