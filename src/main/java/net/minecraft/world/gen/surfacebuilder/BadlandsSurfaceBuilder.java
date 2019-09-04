package net.minecraft.world.gen.surfacebuilder;

import com.mojang.datafixers.Dynamic;
import java.util.Arrays;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.noise.OctaveSimplexNoiseSampler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkRandom;

public class BadlandsSurfaceBuilder extends SurfaceBuilder<TernarySurfaceConfig> {
    private static final BlockState WHITE_TERACOTTA = Blocks.WHITE_TERRACOTTA.getDefaultState();
    private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.getDefaultState();
    private static final BlockState TERACOTTA = Blocks.TERRACOTTA.getDefaultState();
    private static final BlockState YELLOW_TERACOTTA = Blocks.YELLOW_TERRACOTTA.getDefaultState();
    private static final BlockState BROWN_TERACOTTA = Blocks.BROWN_TERRACOTTA.getDefaultState();
    private static final BlockState RED_TERACOTTA = Blocks.RED_TERRACOTTA.getDefaultState();
    private static final BlockState LIGHT_GRAY_TERACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.getDefaultState();
    protected BlockState[] layerBlocks;
    protected long seed;
    protected OctaveSimplexNoiseSampler field_15623;
    protected OctaveSimplexNoiseSampler field_15618;
    protected OctaveSimplexNoiseSampler field_15619;

    public BadlandsSurfaceBuilder(Function<Dynamic<?>, ? extends TernarySurfaceConfig> function) {
        super(function);
    }

    public void method_15208(
        Random random,
        Chunk chunk,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        TernarySurfaceConfig ternarySurfaceConfig
    ) {
        int n = i & 15;
        int o = j & 15;
        BlockState blockState3 = WHITE_TERACOTTA;
        BlockState blockState4 = biome.getSurfaceConfig().getUnderMaterial();
        int p = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        boolean bl = Math.cos(d / 3.0 * Math.PI) > 0.0;
        int q = -1;
        boolean bl2 = false;
        int r = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int s = k; s >= 0; s--) {
            if (r < 15) {
                mutable.set(n, s, o);
                BlockState blockState5 = chunk.getBlockState(mutable);
                if (blockState5.isAir()) {
                    q = -1;
                } else if (blockState5.getBlock() == blockState.getBlock()) {
                    if (q == -1) {
                        bl2 = false;
                        if (p <= 0) {
                            blockState3 = Blocks.AIR.getDefaultState();
                            blockState4 = blockState;
                        } else if (s >= l - 4 && s <= l + 1) {
                            blockState3 = WHITE_TERACOTTA;
                            blockState4 = biome.getSurfaceConfig().getUnderMaterial();
                        }

                        if (s < l && (blockState3 == null || blockState3.isAir())) {
                            blockState3 = blockState2;
                        }

                        q = p + Math.max(0, s - l);
                        if (s >= l - 1) {
                            if (s <= l + 3 + p) {
                                chunk.setBlockState(mutable, biome.getSurfaceConfig().getTopMaterial(), false);
                                bl2 = true;
                            } else {
                                BlockState blockState6;
                                if (s < 64 || s > 127) {
                                    blockState6 = ORANGE_TERRACOTTA;
                                } else if (bl) {
                                    blockState6 = TERACOTTA;
                                } else {
                                    blockState6 = this.method_15207(i, s, j);
                                }

                                chunk.setBlockState(mutable, blockState6, false);
                            }
                        } else {
                            chunk.setBlockState(mutable, blockState4, false);
                            Block block = blockState4.getBlock();
                            if (block == Blocks.WHITE_TERRACOTTA
                                || block == Blocks.ORANGE_TERRACOTTA
                                || block == Blocks.MAGENTA_TERRACOTTA
                                || block == Blocks.LIGHT_BLUE_TERRACOTTA
                                || block == Blocks.YELLOW_TERRACOTTA
                                || block == Blocks.LIME_TERRACOTTA
                                || block == Blocks.PINK_TERRACOTTA
                                || block == Blocks.GRAY_TERRACOTTA
                                || block == Blocks.LIGHT_GRAY_TERRACOTTA
                                || block == Blocks.CYAN_TERRACOTTA
                                || block == Blocks.PURPLE_TERRACOTTA
                                || block == Blocks.BLUE_TERRACOTTA
                                || block == Blocks.BROWN_TERRACOTTA
                                || block == Blocks.GREEN_TERRACOTTA
                                || block == Blocks.RED_TERRACOTTA
                                || block == Blocks.BLACK_TERRACOTTA) {
                                chunk.setBlockState(mutable, ORANGE_TERRACOTTA, false);
                            }
                        }
                    } else if (q > 0) {
                        q--;
                        if (bl2) {
                            chunk.setBlockState(mutable, ORANGE_TERRACOTTA, false);
                        } else {
                            chunk.setBlockState(mutable, this.method_15207(i, s, j), false);
                        }
                    }

                    r++;
                }
            }
        }
    }

    @Override
    public void initSeed(long l) {
        if (this.seed != l || this.layerBlocks == null) {
            this.initLayerBlocks(l);
        }

        if (this.seed != l || this.field_15623 == null || this.field_15618 == null) {
            ChunkRandom chunkRandom = new ChunkRandom(l);
            this.field_15623 = new OctaveSimplexNoiseSampler(chunkRandom, 3, 0);
            this.field_15618 = new OctaveSimplexNoiseSampler(chunkRandom, 0, 0);
        }

        this.seed = l;
    }

    protected void initLayerBlocks(long l) {
        this.layerBlocks = new BlockState[64];
        Arrays.fill(this.layerBlocks, TERACOTTA);
        ChunkRandom chunkRandom = new ChunkRandom(l);
        this.field_15619 = new OctaveSimplexNoiseSampler(chunkRandom, 0, 0);

        for (int i = 0; i < 64; i++) {
            i += chunkRandom.nextInt(5) + 1;
            if (i < 64) {
                this.layerBlocks[i] = ORANGE_TERRACOTTA;
            }
        }

        int j = chunkRandom.nextInt(4) + 2;

        for (int k = 0; k < j; k++) {
            int m = chunkRandom.nextInt(3) + 1;
            int n = chunkRandom.nextInt(64);

            for (int o = 0; n + o < 64 && o < m; o++) {
                this.layerBlocks[n + o] = YELLOW_TERACOTTA;
            }
        }

        int p = chunkRandom.nextInt(4) + 2;

        for (int q = 0; q < p; q++) {
            int r = chunkRandom.nextInt(3) + 2;
            int s = chunkRandom.nextInt(64);

            for (int t = 0; s + t < 64 && t < r; t++) {
                this.layerBlocks[s + t] = BROWN_TERACOTTA;
            }
        }

        int u = chunkRandom.nextInt(4) + 2;

        for (int v = 0; v < u; v++) {
            int w = chunkRandom.nextInt(3) + 1;
            int x = chunkRandom.nextInt(64);

            for (int y = 0; x + y < 64 && y < w; y++) {
                this.layerBlocks[x + y] = RED_TERACOTTA;
            }
        }

        int z = chunkRandom.nextInt(3) + 3;
        int ab = 0;

        for (int bb = 0; bb < z; bb++) {
            int cb = 1;
            ab += chunkRandom.nextInt(16) + 4;

            for (int db = 0; ab + db < 64 && db < 1; db++) {
                this.layerBlocks[ab + db] = WHITE_TERACOTTA;
                if (ab + db > 1 && chunkRandom.nextBoolean()) {
                    this.layerBlocks[ab + db - 1] = LIGHT_GRAY_TERACOTTA;
                }

                if (ab + db < 63 && chunkRandom.nextBoolean()) {
                    this.layerBlocks[ab + db + 1] = LIGHT_GRAY_TERACOTTA;
                }
            }
        }
    }

    protected BlockState method_15207(int i, int j, int k) {
        int l = (int)Math.round(this.field_15619.sample(i / 512.0, k / 512.0, false) * 2.0);
        return this.layerBlocks[(j + l + 64) % 64];
    }
}

