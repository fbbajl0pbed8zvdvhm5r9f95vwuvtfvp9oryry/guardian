package net.minecraft.world.gen.carver;

import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

public class RavineCarver extends Carver {
    protected static final BlockState field_12953 = Blocks.FLOWING_LAVA.getDefaultState();
    protected static final BlockState field_12954 = Blocks.AIR.getDefaultState();
    private final float[] heightToHorizontalStretchFactor = new float[1024];

    protected void carveRavine(
        long seed,
        int mainChunkX,
        int mainChunkZ,
        ChunkBlockStateStorage chunkStorage,
        double x,
        double y,
        double z,
        float baseWidth,
        float xzAngle,
        float yAngle,
        int branch,
        int branchCount,
        double heightWidthRatio
    ) {
        Random random = new Random(seed);
        double d = mainChunkX * 16 + 8;
        double e = mainChunkZ * 16 + 8;
        float f = 0.0F;
        float g = 0.0F;
        if (branchCount <= 0) {
            int i = this.complexity * 16 - 16;
            branchCount = i - random.nextInt(i / 4);
        }

        boolean bl = false;
        if (branch == -1) {
            branch = branchCount / 2;
            bl = true;
        }

        float h = 1.0F;

        for (int j = 0; j < 256; j++) {
            if (j == 0 || random.nextInt(3) == 0) {
                h = 1.0F + random.nextFloat() * random.nextFloat();
            }

            this.heightToHorizontalStretchFactor[j] = h * h;
        }

        for (; branch < branchCount; branch++) {
            double k = 1.5 + MathHelper.sin(branch * (float) Math.PI / branchCount) * baseWidth;
            double l = k * heightWidthRatio;
            k *= random.nextFloat() * 0.25 + 0.75;
            l *= random.nextFloat() * 0.25 + 0.75;
            float m = MathHelper.cos(yAngle);
            float n = MathHelper.sin(yAngle);
            x += MathHelper.cos(xzAngle) * m;
            y += n;
            z += MathHelper.sin(xzAngle) * m;
            yAngle *= 0.7F;
            yAngle += g * 0.05F;
            xzAngle += f * 0.05F;
            g *= 0.8F;
            f *= 0.5F;
            g += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            f += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (bl || random.nextInt(4) != 0) {
                double o = x - d;
                double p = z - e;
                double q = branchCount - branch;
                double r = baseWidth + 2.0F + 16.0F;
                if (o * o + p * p - q * q > r * r) {
                    return;
                }

                if (!(x < d - 16.0 - k * 2.0) && !(z < e - 16.0 - k * 2.0) && !(x > d + 16.0 + k * 2.0) && !(z > e + 16.0 + k * 2.0)) {
                    int s = MathHelper.floor(x - k) - mainChunkX * 16 - 1;
                    int t = MathHelper.floor(x + k) - mainChunkX * 16 + 1;
                    int u = MathHelper.floor(y - l) - 1;
                    int v = MathHelper.floor(y + l) + 1;
                    int w = MathHelper.floor(z - k) - mainChunkZ * 16 - 1;
                    int ab = MathHelper.floor(z + k) - mainChunkZ * 16 + 1;
                    if (s < 0) {
                        s = 0;
                    }

                    if (t > 16) {
                        t = 16;
                    }

                    if (u < 1) {
                        u = 1;
                    }

                    if (v > 248) {
                        v = 248;
                    }

                    if (w < 0) {
                        w = 0;
                    }

                    if (ab > 16) {
                        ab = 16;
                    }

                    boolean bl2 = false;

                    for (int bb = s; !bl2 && bb < t; bb++) {
                        for (int cb = w; !bl2 && cb < ab; cb++) {
                            for (int db = v + 1; !bl2 && db >= u - 1; db--) {
                                if (db >= 0 && db < 256) {
                                    BlockState blockState = chunkStorage.get(bb, db, cb);
                                    if (blockState.getBlock() == Blocks.FLOWING_WATER || blockState.getBlock() == Blocks.WATER) {
                                        bl2 = true;
                                    }

                                    if (db != u - 1 && bb != s && bb != t - 1 && cb != w && cb != ab - 1) {
                                        db = u;
                                    }
                                }
                            }
                        }
                    }

                    if (!bl2) {
                        BlockPos.Mutable mutable = new BlockPos.Mutable();

                        for (int eb = s; eb < t; eb++) {
                            double fb = (eb + mainChunkX * 16 + 0.5 - x) / k;

                            for (int gb = w; gb < ab; gb++) {
                                double hb = (gb + mainChunkZ * 16 + 0.5 - z) / k;
                                boolean bl3 = false;
                                if (fb * fb + hb * hb < 1.0) {
                                    for (int ib = v; ib > u; ib--) {
                                        double jb = (ib - 1 + 0.5 - y) / l;
                                        if ((fb * fb + hb * hb) * this.heightToHorizontalStretchFactor[ib - 1] + jb * jb / 6.0 < 1.0) {
                                            BlockState blockState2 = chunkStorage.get(eb, ib, gb);
                                            if (blockState2.getBlock() == Blocks.GRASS) {
                                                bl3 = true;
                                            }

                                            if (blockState2.getBlock() == Blocks.STONE
                                                || blockState2.getBlock() == Blocks.DIRT
                                                || blockState2.getBlock() == Blocks.GRASS) {
                                                if (ib - 1 < 10) {
                                                    chunkStorage.set(eb, ib, gb, field_12953);
                                                } else {
                                                    chunkStorage.set(eb, ib, gb, field_12954);
                                                    if (bl3 && chunkStorage.get(eb, ib - 1, gb).getBlock() == Blocks.DIRT) {
                                                        mutable.setPosition(eb + mainChunkX * 16, 0, gb + mainChunkZ * 16);
                                                        chunkStorage.set(eb, ib - 1, gb, this.world.getBiome(mutable).topBlock);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (bl) {
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void carve(World world, int chunkX, int chunkZ, int mainChunkX, int mainChunkZ, ChunkBlockStateStorage chunkStorage) {
        if (this.random.nextInt(50) == 0) {
            double d = chunkX * 16 + this.random.nextInt(16);
            double e = this.random.nextInt(this.random.nextInt(40) + 8) + 20;
            double f = chunkZ * 16 + this.random.nextInt(16);
            int i = 1;

            for (int j = 0; j < 1; j++) {
                float g = this.random.nextFloat() * (float) (Math.PI * 2);
                float h = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float k = (this.random.nextFloat() * 2.0F + this.random.nextFloat()) * 2.0F;
                this.carveRavine(this.random.nextLong(), mainChunkX, mainChunkZ, chunkStorage, d, e, f, k, g, h, 0, 0, 3.0);
            }
        }
    }
}

