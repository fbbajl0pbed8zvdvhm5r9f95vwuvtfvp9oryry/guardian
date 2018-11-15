package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class IcebergFeature extends Feature<IcebergConfiguration> {
    public IcebergFeature(Function<Dynamic<?>, ? extends IcebergConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        IcebergConfiguration icebergConfiguration
    ) {
        blockPos = new BlockPos(blockPos.getX(), worldAccess.getSeaLevel(), blockPos.getZ());
        boolean bl = random.nextDouble() > 0.7;
        BlockState blockState = icebergConfiguration.ice;
        double d = random.nextDouble() * 2.0 * Math.PI;
        int i = 11 - random.nextInt(5);
        int j = 3 + random.nextInt(3);
        boolean bl2 = random.nextDouble() > 0.7;
        int k = 11;
        int l = bl2 ? random.nextInt(6) + 6 : random.nextInt(15) + 3;
        if (!bl2 && random.nextDouble() > 0.9) {
            l += random.nextInt(19) + 7;
        }

        int m = Math.min(l + random.nextInt(11), 18);
        int n = Math.min(l + random.nextInt(7) - random.nextInt(5), 11);
        int o = bl2 ? i : 11;

        for (int p = -o; p < o; p++) {
            for (int q = -o; q < o; q++) {
                for (int r = 0; r < l; r++) {
                    int s = bl2 ? this.m_75549395(r, l, n) : this.m_29416028(random, r, l, n);
                    if (bl2 || p < s) {
                        this.m_96276708(worldAccess, random, blockPos, l, p, r, q, s, o, bl2, j, d, bl, blockState);
                    }
                }
            }
        }

        this.m_67376291(worldAccess, blockPos, n, l, bl2, i);

        for (int t = -o; t < o; t++) {
            for (int u = -o; u < o; u++) {
                for (int v = -1; v > -m; v--) {
                    int w = bl2 ? MathHelper.ceil(o * (1.0F - (float)Math.pow(v, 2.0) / (m * 8.0F))) : o;
                    int x = this.m_37223363(random, -v, m, n);
                    if (t < x) {
                        this.m_96276708(worldAccess, random, blockPos, m, t, v, u, x, w, bl2, j, d, bl, blockState);
                    }
                }
            }
        }

        boolean bl3 = bl2 ? random.nextDouble() > 0.1 : random.nextDouble() > 0.7;
        if (bl3) {
            this.m_39683749(random, worldAccess, n, l, blockPos, bl2, i, d, j);
        }

        return true;
    }

    private void m_39683749(Random random, WorldAccess worldAccess, int i, int j, BlockPos blockPos, boolean bl, int k, double d, int l) {
        int m = random.nextBoolean() ? -1 : 1;
        int n = random.nextBoolean() ? -1 : 1;
        int o = random.nextInt(Math.max(i / 2 - 2, 1));
        if (random.nextBoolean()) {
            o = i / 2 + 1 - random.nextInt(Math.max(i - i / 2 - 1, 1));
        }

        int p = random.nextInt(Math.max(i / 2 - 2, 1));
        if (random.nextBoolean()) {
            p = i / 2 + 1 - random.nextInt(Math.max(i - i / 2 - 1, 1));
        }

        if (bl) {
            o = p = random.nextInt(Math.max(k - 5, 1));
        }

        BlockPos blockPos2 = new BlockPos(0, 0, 0).add(m * o, 0, n * p);
        double e = bl ? d + (Math.PI / 2) : random.nextDouble() * 2.0 * Math.PI;

        for (int q = 0; q < j - 3; q++) {
            int r = this.m_29416028(random, q, j, i);
            this.m_23572276(r, q, blockPos, worldAccess, false, e, blockPos2, k, l);
        }

        for (int s = -1; s > -j + random.nextInt(5); s--) {
            int t = this.m_37223363(random, -s, j, i);
            this.m_23572276(t, s, blockPos, worldAccess, true, e, blockPos2, k, l);
        }
    }

    private void m_23572276(int i, int j, BlockPos blockPos, WorldAccess worldAccess, boolean bl, double d, BlockPos blockPos2, int k, int l) {
        int m = i + 1 + k / 3;
        int n = Math.min(i - 3, 3) + l / 2 - 1;

        for (int o = -m; o < m; o++) {
            for (int p = -m; p < m; p++) {
                double e = this.m_88528642(o, p, blockPos2, m, n, d);
                if (e < 0.0) {
                    BlockPos blockPos3 = blockPos.add(o, j, p);
                    Block block = worldAccess.getBlockState(blockPos3).getBlock();
                    if (this.m_67355465(block) || block == Blocks.SNOW) {
                        if (bl) {
                            this.setBlockState(worldAccess, blockPos3, Blocks.WATER.defaultState());
                        } else {
                            this.setBlockState(worldAccess, blockPos3, Blocks.AIR.defaultState());
                            this.m_81067103(worldAccess, blockPos3);
                        }
                    }
                }
            }
        }
    }

    private void m_81067103(WorldAccess worldAccess, BlockPos blockPos) {
        if (worldAccess.getBlockState(blockPos.up()).getBlock() == Blocks.SNOW_LAYER) {
            this.setBlockState(worldAccess, blockPos.up(), Blocks.AIR.defaultState());
        }
    }

    private void m_96276708(
        WorldAccess worldAccess,
        Random random,
        BlockPos blockPos,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        boolean bl,
        int o,
        double d,
        boolean bl2,
        BlockState blockState
    ) {
        BlockPos blockPos2 = new BlockPos(0, 0, 0);
        double e = bl ? this.m_88528642(j, l, blockPos2, n, this.m_11771196(k, i, o), d) : this.m_74915663(j, l, blockPos2, m, random);
        if (e < 0.0) {
            BlockPos blockPos3 = blockPos.add(j, k, l);
            double f = bl ? -0.5 : -6 - random.nextInt(3);
            if (e > f && random.nextDouble() > 0.9) {
                return;
            }

            this.m_65500811(blockPos3, worldAccess, random, i - k, i, bl, bl2, blockState);
        }
    }

    private void m_65500811(BlockPos blockPos, WorldAccess worldAccess, Random random, int i, int j, boolean bl, boolean bl2, BlockState blockState) {
        BlockState blockState2 = worldAccess.getBlockState(blockPos);
        Block block = blockState2.getBlock();
        if (blockState2.getMaterial() == Material.AIR || block == Blocks.SNOW || block == Blocks.ICE || block == Blocks.WATER) {
            boolean bl3 = !bl || random.nextDouble() > 0.05;
            int k = bl ? 3 : 2;
            if (bl2 && block != Blocks.WATER && i <= random.nextInt(Math.max(1, j / k)) + j * 0.6 && bl3) {
                this.setBlockState(worldAccess, blockPos, Blocks.SNOW.defaultState());
            } else {
                this.setBlockState(worldAccess, blockPos, blockState);
            }
        }
    }

    private int m_11771196(int i, int j, int k) {
        int l = k;
        if (i > 0 && j - i <= 3) {
            l -= 4 - (j - i);
        }

        return l;
    }

    private double m_74915663(int i, int j, BlockPos blockPos, int k, Random random) {
        float f = 10.0F * MathHelper.clamp(random.nextFloat(), 0.2F, 0.8F) / k;
        return f + Math.pow(i - blockPos.getX(), 2.0) + Math.pow(j - blockPos.getZ(), 2.0) - Math.pow(k, 2.0);
    }

    private double m_88528642(int i, int j, BlockPos blockPos, int k, int l, double d) {
        return Math.pow(((i - blockPos.getX()) * Math.cos(d) - (j - blockPos.getZ()) * Math.sin(d)) / k, 2.0)
            + Math.pow(((i - blockPos.getX()) * Math.sin(d) + (j - blockPos.getZ()) * Math.cos(d)) / l, 2.0)
            - 1.0;
    }

    private int m_29416028(Random random, int i, int j, int k) {
        float f = 3.5F - random.nextFloat();
        float g = (1.0F - (float)Math.pow(i, 2.0) / (j * f)) * k;
        if (j > 15 + random.nextInt(5)) {
            int l = i < 3 + random.nextInt(6) ? i / 2 : i;
            g = (1.0F - l / (j * f * 0.4F)) * k;
        }

        return MathHelper.ceil(g / 2.0F);
    }

    private int m_75549395(int i, int j, int k) {
        float f = 1.0F;
        float g = (1.0F - (float)Math.pow(i, 2.0) / (j * 1.0F)) * k;
        return MathHelper.ceil(g / 2.0F);
    }

    private int m_37223363(Random random, int i, int j, int k) {
        float f = 1.0F + random.nextFloat() / 2.0F;
        float g = (1.0F - i / (j * f)) * k;
        return MathHelper.ceil(g / 2.0F);
    }

    private boolean m_67355465(Block block) {
        return block == Blocks.PACKED_ICE || block == Blocks.SNOW || block == Blocks.BLUE_ICE;
    }

    private boolean m_79058101(BlockView blockView, BlockPos blockPos) {
        return blockView.getBlockState(blockPos.down()).getMaterial() == Material.AIR;
    }

    private void m_67376291(WorldAccess worldAccess, BlockPos blockPos, int i, int j, boolean bl, int k) {
        int l = bl ? k : i / 2;

        for (int m = -l; m <= l; m++) {
            for (int n = -l; n <= l; n++) {
                for (int o = 0; o <= j; o++) {
                    BlockPos blockPos2 = blockPos.add(m, o, n);
                    Block block = worldAccess.getBlockState(blockPos2).getBlock();
                    if (this.m_67355465(block) || block == Blocks.SNOW_LAYER) {
                        if (this.m_79058101(worldAccess, blockPos2)) {
                            this.setBlockState(worldAccess, blockPos2, Blocks.AIR.defaultState());
                            this.setBlockState(worldAccess, blockPos2.up(), Blocks.AIR.defaultState());
                        } else if (this.m_67355465(block)) {
                            Block[] blocks = new Block[]{
                                worldAccess.getBlockState(blockPos2.west()).getBlock(),
                                worldAccess.getBlockState(blockPos2.east()).getBlock(),
                                worldAccess.getBlockState(blockPos2.north()).getBlock(),
                                worldAccess.getBlockState(blockPos2.south()).getBlock()
                            };
                            int p = 0;

                            for (Block block2 : blocks) {
                                if (!this.m_67355465(block2)) {
                                    p++;
                                }
                            }

                            if (p >= 3) {
                                this.setBlockState(worldAccess, blockPos2, Blocks.AIR.defaultState());
                            }
                        }
                    }
                }
            }
        }
    }
}

