package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.structure.VillageStructure;

public class FlatChunkGenerator implements ChunkSource {
    private World world;
    private Random random;
    private final boolean hasDecoration;
    private VillageStructure village = new VillageStructure(1);
    private final byte[] f_87996056 = new byte[32768];

    public FlatChunkGenerator(World var1, long var2, boolean var4, String var5) {
        this.world = var1;
        this.hasDecoration = var4;
        this.random = new Random(var2);
        if (var5 != null && var5.length() > 0) {
            String[] var20 = var5.split(",");
            int var21 = 0;

            for (String var11 : var20) {
                String[] var12 = var11.split("x", 2);
                int var13 = 1;
                if (var12.length == 2) {
                    try {
                        var13 = Integer.parseInt(var12[0]);
                        if (var21 + var13 >= 128) {
                            var13 = 128 - var21;
                        }

                        if (var13 < 0) {
                            var13 = 0;
                        }
                    } catch (Throwable var18) {
                        break;
                    }
                }

                int var14;
                try {
                    var14 = Integer.parseInt(var12[var12.length - 1]);
                    if (Block.BY_ID[var14] == null) {
                        var14 = 0;
                    }
                } catch (Throwable var19) {
                    break;
                }

                for (int var15 = 0; var15 < 16; var15++) {
                    for (int var16 = var21; var16 < var21 + var13; var16++) {
                        for (int var17 = 0; var17 < 16; var17++) {
                            this.f_87996056[var15 << 11 | var17 << 7 | var16] = (byte)var14;
                        }
                    }
                }

                var21 += var13;
            }
        } else {
            for (int var6 = 0; var6 < 16; var6++) {
                for (int var7 = 0; var7 < 16; var7++) {
                    for (int var8 = 0; var8 < 128; var8++) {
                        int var9 = 0;
                        if (var8 == 0) {
                            var9 = Block.BEDROCK.id;
                        } else if (var8 <= 2) {
                            var9 = Block.DIRT.id;
                        } else if (var8 == 3) {
                            var9 = Block.GRASS.id;
                        }

                        this.f_87996056[var6 << 11 | var7 << 7 | var8] = (byte)var9;
                    }
                }
            }
        }
    }

    private void populateBlocks(byte[] var1) {
        System.arraycopy(this.f_87996056, 0, var1, 0, var1.length);
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        byte[] var3 = new byte[32768];
        this.populateBlocks(var3);
        WorldChunk var4 = new WorldChunk(this.world, var3, var1, var2);
        if (this.hasDecoration) {
            this.village.place(this, this.world, var1, var2, var3);
        }

        Biome[] var5 = this.world.getBiomeSource().getBiomes(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var6 = var4.getBiomes();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)var5[var7].id;
        }

        var4.populateHeightMap();
        return var4;
    }

    @Override
    public boolean hasChunk(int var1, int var2) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
        this.random.setSeed(this.world.getSeed());
        long var4 = this.random.nextLong() / 2L * 2L + 1L;
        long var6 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var4 + var3 * var6 ^ this.world.getSeed());
        if (this.hasDecoration) {
            this.village.place(this.world, this.random, var2, var3);
        }
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public boolean tick() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    @Override
    public String getDebugInfo() {
        return "FlatLevelSource";
    }

    @Override
    public List getSpawnEntries(MobCategory var1, int var2, int var3, int var4) {
        Biome var5 = this.world.getBiome(var2, var4);
        return var5 == null ? null : var5.getSpawnEntries(var1);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, int var3, int var4, int var5) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }
}

