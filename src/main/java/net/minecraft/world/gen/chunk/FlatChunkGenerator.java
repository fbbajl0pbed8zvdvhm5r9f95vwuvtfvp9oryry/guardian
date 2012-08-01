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

    public FlatChunkGenerator(World var1, long var2, boolean var4) {
        this.world = var1;
        this.hasDecoration = var4;
        this.random = new Random(var2);
    }

    private void populateBlocks(byte[] var1) {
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
                        var6 = Block.GRASS.id;
                    }

                    var1[var3 << 11 | var4 << 7 | var5] = (byte)var6;
                }
            }
        }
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

