package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityCategory;
import net.minecraft.structure.VillageStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class FlatChunkGenerator implements ChunkProvider {
    private World world;
    private Random random;
    private final boolean field_4796;
    private VillageStructure field_4797 = new VillageStructure(1);

    public FlatChunkGenerator(World var1, long var2, boolean var4) {
        this.world = var1;
        this.field_4796 = var4;
        this.random = new Random(var2);
    }

    private void method_3997(byte[] var1) {
        int var2 = var1.length / 256;

        for (int var3 = 0; var3 < 16; var3++) {
            for (int var4 = 0; var4 < 16; var4++) {
                for (int var5 = 0; var5 < var2; var5++) {
                    int var6 = 0;
                    if (var5 == 0) {
                        var6 = Block.BEDROCK.id;
                    } else if (var5 <= 2) {
                        var6 = Block.DIRT.id;
                    } else if (var5 == 3) {
                        var6 = Block.GRASS_BLOCK.id;
                    }

                    var1[var3 << 11 | var4 << 7 | var5] = (byte)var6;
                }
            }
        }
    }

    @Override
    public Chunk getOrGenerateChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        byte[] var3 = new byte[32768];
        this.method_3997(var3);
        Chunk var4 = new Chunk(this.world, var3, var1, var2);
        if (this.field_4796) {
            this.field_4797.method_4004(this, this.world, var1, var2, var3);
        }

        Biome[] var5 = this.world.getBiomeSource().method_3861(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var6 = var4.getBiomeArray();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)var5[var7].id;
        }

        var4.calculateSkyLight();
        return var4;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        this.random.setSeed(this.world.getSeed());
        long var4 = this.random.nextLong() / 2L * 2L + 1L;
        long var6 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var4 + var3 * var6 ^ this.world.getSeed());
        if (this.field_4796) {
            this.field_4797.method_48(this.world, this.random, var2, var3);
        }
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public boolean tickChunks() {
        return false;
    }

    @Override
    public boolean isSavingEnabled() {
        return true;
    }

    @Override
    public String getChunkProviderName() {
        return "FlatLevelSource";
    }

    @Override
    public List method_3865(EntityCategory var1, int var2, int var3, int var4) {
        Biome var5 = this.world.getBiome(var2, var4);
        return var5 == null ? null : var5.getSpawnEntries(var1);
    }

    @Override
    public Vec3i getFeatureLocation(World var1, String var2, int var3, int var4, int var5) {
        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }
}

