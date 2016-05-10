package net.minecraft.world.gen.carver;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;

public class CaveCarver extends Carver {
    protected static final BlockState field_12958 = Blocks.LAVA.getDefaultState();
    protected static final BlockState field_12959 = Blocks.AIR.getDefaultState();
    protected static final BlockState field_12960 = Blocks.SANDSTONE.getDefaultState();
    protected static final BlockState field_12961 = Blocks.RED_SANDSTONE.getDefaultState();

    protected void carveCave(long seed, int mainChunkX, int mainChunkZ, ChunkBlockStateStorage chunkStorage, double x, double y, double z) {
        this.carveCave(seed, mainChunkX, mainChunkZ, chunkStorage, x, y, z, 1.0F + this.random.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5);
    }

    protected void carveCave(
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
        double d = mainChunkX * 16 + 8;
        double e = mainChunkZ * 16 + 8;
        float f = 0.0F;
        float g = 0.0F;
        Random random = new Random(seed);
        if (branchCount <= 0) {
            int i = this.complexity * 16 - 16;
            branchCount = i - random.nextInt(i / 4);
        }

        boolean bl = false;
        if (branch == -1) {
            branch = branchCount / 2;
            bl = true;
        }

        int j = random.nextInt(branchCount / 2) + branchCount / 4;
        boolean bl2 = random.nextInt(6) == 0;

        while (branch < branchCount) {
            double h = 1.5 + MathHelper.sin(branch * (float) Math.PI / branchCount) * baseWidth;
            double k = h * heightWidthRatio;
            float l = MathHelper.cos(yAngle);
            float m = MathHelper.sin(yAngle);
            x += MathHelper.cos(xzAngle) * l;
            y += m;
            z += MathHelper.sin(xzAngle) * l;
            if (bl2) {
                yAngle *= 0.92F;
            } else {
                yAngle *= 0.7F;
            }

            yAngle += g * 0.1F;
            xzAngle += f * 0.1F;
            g *= 0.9F;
            f *= 0.75F;
            g += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            f += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (!bl && branch == j && baseWidth > 1.0F && branchCount > 0) {
                this.carveCave(
                    random.nextLong(),
                    mainChunkX,
                    mainChunkZ,
                    chunkStorage,
                    x,
                    y,
                    z,
                    random.nextFloat() * 0.5F + 0.5F,
                    xzAngle - (float) (Math.PI / 2),
                    yAngle / 3.0F,
                    branch,
                    branchCount,
                    1.0
                );
                this.carveCave(
                    random.nextLong(),
                    mainChunkX,
                    mainChunkZ,
                    chunkStorage,
                    x,
                    y,
                    z,
                    random.nextFloat() * 0.5F + 0.5F,
                    xzAngle + (float) (Math.PI / 2),
                    yAngle / 3.0F,
                    branch,
                    branchCount,
                    1.0
                );
                return;
            }

            if (bl || random.nextInt(4) != 0) {
                double n = x - d;
                double o = z - e;
                double p = branchCount - branch;
                double q = baseWidth + 2.0F + 16.0F;
                if (n * n + o * o - p * p > q * q) {
                    return;
                }

                if (!(x < d - 16.0 - h * 2.0) && !(z < e - 16.0 - h * 2.0) && !(x > d + 16.0 + h * 2.0) && !(z > e + 16.0 + h * 2.0)) {
                    int r = MathHelper.floor(x - h) - mainChunkX * 16 - 1;
                    int s = MathHelper.floor(x + h) - mainChunkX * 16 + 1;
                    int t = MathHelper.floor(y - k) - 1;
                    int u = MathHelper.floor(y + k) + 1;
                    int v = MathHelper.floor(z - h) - mainChunkZ * 16 - 1;
                    int w = MathHelper.floor(z + h) - mainChunkZ * 16 + 1;
                    if (r < 0) {
                        r = 0;
                    }

                    if (s > 16) {
                        s = 16;
                    }

                    if (t < 1) {
                        t = 1;
                    }

                    if (u > 248) {
                        u = 248;
                    }

                    if (v < 0) {
                        v = 0;
                    }

                    if (w > 16) {
                        w = 16;
                    }

                    boolean bl3 = false;

                    for (int ab = r; !bl3 && ab < s; ab++) {
                        for (int bb = v; !bl3 && bb < w; bb++) {
                            for (int cb = u + 1; !bl3 && cb >= t - 1; cb--) {
                                if (cb >= 0 && cb < 256) {
                                    BlockState blockState = chunkStorage.get(ab, cb, bb);
                                    if (blockState.getBlock() == Blocks.FLOWING_WATER || blockState.getBlock() == Blocks.WATER) {
                                        bl3 = true;
                                    }

                                    if (cb != t - 1 && ab != r && ab != s - 1 && bb != v && bb != w - 1) {
                                        cb = t;
                                    }
                                }
                            }
                        }
                    }

                    if (!bl3) {
                        BlockPos.Mutable mutable = new BlockPos.Mutable();

                        for (int db = r; db < s; db++) {
                            double eb = (db + mainChunkX * 16 + 0.5 - x) / h;

                            for (int fb = v; fb < w; fb++) {
                                double gb = (fb + mainChunkZ * 16 + 0.5 - z) / h;
                                boolean bl4 = false;
                                if (eb * eb + gb * gb < 1.0) {
                                    for (int hb = u; hb > t; hb--) {
                                        double ib = (hb - 1 + 0.5 - y) / k;
                                        if (ib > -0.7 && eb * eb + ib * ib + gb * gb < 1.0) {
                                            BlockState blockState2 = chunkStorage.get(db, hb, fb);
                                            BlockState blockState3 = (BlockState)Objects.firstNonNull(chunkStorage.get(db, hb + 1, fb), field_12959);
                                            if (blockState2.getBlock() == Blocks.GRASS || blockState2.getBlock() == Blocks.MYCELIUM) {
                                                bl4 = true;
                                            }

                                            if (this.canCarveBlock(blockState2, blockState3)) {
                                                if (hb - 1 < 10) {
                                                    chunkStorage.set(db, hb, fb, field_12958);
                                                } else {
                                                    chunkStorage.set(db, hb, fb, field_12959);
                                                    if (blockState3.getBlock() == Blocks.SAND) {
                                                        chunkStorage.set(
                                                            db,
                                                            hb + 1,
                                                            fb,
                                                            blockState3.get(SandBlock.sandType) == SandBlock.SandType.RED_SAND ? field_12961 : field_12960
                                                        );
                                                    }

                                                    if (bl4 && chunkStorage.get(db, hb - 1, fb).getBlock() == Blocks.DIRT) {
                                                        mutable.setPosition(db + mainChunkX * 16, 0, fb + mainChunkZ * 16);
                                                        chunkStorage.set(db, hb - 1, fb, this.world.getBiome(mutable).topBlock.getBlock().getDefaultState());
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

            branch++;
        }
    }

    protected boolean canCarveBlock(BlockState block, BlockState blockBelow) {
        if (block.getBlock() == Blocks.STONE) {
            return true;
        } else if (block.getBlock() == Blocks.DIRT) {
            return true;
        } else if (block.getBlock() == Blocks.GRASS) {
            return true;
        } else if (block.getBlock() == Blocks.TERRACOTTA) {
            return true;
        } else if (block.getBlock() == Blocks.STAINED_TERRACOTTA) {
            return true;
        } else if (block.getBlock() == Blocks.SANDSTONE) {
            return true;
        } else if (block.getBlock() == Blocks.RED_SANDSTONE) {
            return true;
        } else if (block.getBlock() == Blocks.MYCELIUM) {
            return true;
        } else {
            return block.getBlock() == Blocks.SNOW_LAYER
                ? true
                : (block.getBlock() == Blocks.SAND || block.getBlock() == Blocks.GRAVEL) && blockBelow.getMaterial() != Material.WATER;
        }
    }

    @Override
    protected void carve(World world, int chunkX, int chunkZ, int mainChunkX, int mainChunkZ, ChunkBlockStateStorage chunkStorage) {
        int i = this.random.nextInt(this.random.nextInt(this.random.nextInt(15) + 1) + 1);
        if (this.random.nextInt(7) != 0) {
            i = 0;
        }

        for (int j = 0; j < i; j++) {
            double d = chunkX * 16 + this.random.nextInt(16);
            double e = this.random.nextInt(this.random.nextInt(120) + 8);
            double f = chunkZ * 16 + this.random.nextInt(16);
            int k = 1;
            if (this.random.nextInt(4) == 0) {
                this.carveCave(this.random.nextLong(), mainChunkX, mainChunkZ, chunkStorage, d, e, f);
                k += this.random.nextInt(4);
            }

            for (int l = 0; l < k; l++) {
                float g = this.random.nextFloat() * (float) (Math.PI * 2);
                float h = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float m = this.random.nextFloat() * 2.0F + this.random.nextFloat();
                if (this.random.nextInt(10) == 0) {
                    m *= this.random.nextFloat() * this.random.nextFloat() * 3.0F + 1.0F;
                }

                this.carveCave(this.random.nextLong(), mainChunkX, mainChunkZ, chunkStorage, d, e, f, m, g, h, 0, 0, 1.0);
            }
        }
    }
}

