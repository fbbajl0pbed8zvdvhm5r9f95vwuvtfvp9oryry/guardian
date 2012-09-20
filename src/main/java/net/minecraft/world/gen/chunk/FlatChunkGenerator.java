package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.gen.structure.VillageStructure;

public class FlatChunkGenerator implements ChunkSource {
    private World world;
    private Random random;
    private final boolean hasDecoration;
    private VillageStructure village = new VillageStructure(1);
    private final byte[] blocks = new byte[256];
    private final byte[] blockMetadata = new byte[256];
    private final FlatWorldGeneratorSettings settings;

    public FlatChunkGenerator(World var1, long var2, boolean var4, String var5) {
        this.world = var1;
        this.hasDecoration = var4;
        this.random = new Random(var2);
        this.settings = FlatWorldGeneratorSettings.of(var5);

        for (FlatWorldLayer var7 : this.settings.getLayers()) {
            for (int var8 = var7.getY(); var8 < var7.getY() + var7.getSize(); var8++) {
                this.blocks[var8] = (byte)(var7.getBlock() & 0xFF);
                this.blockMetadata[var8] = (byte)var7.getBlockMetadata();
            }
        }
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        WorldChunk var3 = new WorldChunk(this.world, var1, var2);

        for (int var4 = 0; var4 < this.blocks.length; var4++) {
            int var5 = var4 >> 4;
            WorldChunkSection var6 = var3.getSections()[var5];
            if (var6 == null) {
                var6 = new WorldChunkSection(var4);
                var3.getSections()[var5] = var6;
            }

            for (int var7 = 0; var7 < 16; var7++) {
                for (int var8 = 0; var8 < 16; var8++) {
                    var6.setBlock(var7, var4 & 15, var8, this.blocks[var4] & 255);
                    var6.setBlockMetadata(var7, var4 & 15, var8, this.blockMetadata[var4]);
                }
            }
        }

        var3.populateHeightMap();
        Biome[] var9 = this.world.getBiomeSource().getBiomes(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var10 = var3.getBiomes();

        for (int var11 = 0; var11 < var10.length; var11++) {
            var10[var11] = (byte)var9[var11].id;
        }

        if (this.hasDecoration) {
            this.village.place(this, this.world, var1, var2, null);
        }

        var3.populateHeightMap();
        return var3;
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

    @Override
    public void placeStructures(int var1, int var2) {
        if (this.hasDecoration) {
            this.village.place(this, this.world, var1, var2, null);
        }
    }
}

