package net.minecraft.world.chunk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityCategory;
import net.minecraft.structure.MineshaftStructure;
import net.minecraft.structure.StrongholdStructure;
import net.minecraft.structure.StructureFeature;
import net.minecraft.structure.TempleStructure;
import net.minecraft.structure.VillageStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.FlatWorldHelper;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.feature.LakesFeature;
import net.minecraft.world.gen.layer.FlatWorldLayer;

public class FlatChunkGenerator implements ChunkProvider {
    private World world;
    private Random random;
    private final Block[] field_7510 = new Block[256];
    private final byte[] field_4939 = new byte[256];
    private final FlatWorldHelper field_4940;
    private final List field_4941 = new ArrayList();
    private final boolean field_4942;
    private final boolean field_4943;
    private LakesFeature field_4944;
    private LakesFeature field_4945;

    public FlatChunkGenerator(World var1, long var2, boolean var4, String var5) {
        this.world = var1;
        this.random = new Random(var2);
        this.field_4940 = FlatWorldHelper.getHelper(var5);
        if (var4) {
            Map var6 = this.field_4940.getStructures();
            if (var6.containsKey("village")) {
                Map var7 = (Map)var6.get("village");
                if (!var7.containsKey("size")) {
                    var7.put("size", "1");
                }

                this.field_4941.add(new VillageStructure(var7));
            }

            if (var6.containsKey("biome_1")) {
                this.field_4941.add(new TempleStructure((Map)var6.get("biome_1")));
            }

            if (var6.containsKey("mineshaft")) {
                this.field_4941.add(new MineshaftStructure((Map)var6.get("mineshaft")));
            }

            if (var6.containsKey("stronghold")) {
                this.field_4941.add(new StrongholdStructure((Map)var6.get("stronghold")));
            }
        }

        this.field_4942 = this.field_4940.getStructures().containsKey("decoration");
        if (this.field_4940.getStructures().containsKey("lake")) {
            this.field_4944 = new LakesFeature(Blocks.WATER);
        }

        if (this.field_4940.getStructures().containsKey("lava_lake")) {
            this.field_4945 = new LakesFeature(Blocks.LAVA);
        }

        this.field_4943 = this.field_4940.getStructures().containsKey("dungeon");

        for (FlatWorldLayer var10 : this.field_4940.getLayers()) {
            for (int var8 = var10.method_4111(); var8 < var10.method_4111() + var10.getThickness(); var8++) {
                this.field_7510[var8] = var10.getBlock();
                this.field_4939[var8] = (byte)var10.getBlockData();
            }
        }
    }

    @Override
    public Chunk getOrGenerateChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        Chunk var3 = new Chunk(this.world, var1, var2);

        for (int var4 = 0; var4 < this.field_7510.length; var4++) {
            Block var5 = this.field_7510[var4];
            if (var5 != null) {
                int var6 = var4 >> 4;
                ChunkSection var7 = var3.getBlockStorage()[var6];
                if (var7 == null) {
                    var7 = new ChunkSection(var4, !this.world.dimension.hasNoSkylight);
                    var3.getBlockStorage()[var6] = var7;
                }

                for (int var8 = 0; var8 < 16; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        var7.method_3927(var8, var4 & 15, var9, var5);
                        var7.setBlockData(var8, var4 & 15, var9, this.field_4939[var4]);
                    }
                }
            }
        }

        var3.calculateSkyLight();
        Biome[] var10 = this.world.getBiomeSource().method_3861(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var11 = var3.getBiomeArray();

        for (int var12 = 0; var12 < var11.length; var12++) {
            var11[var12] = (byte)var10[var12].id;
        }

        for (Carver var14 : this.field_4941) {
            var14.method_4004(this, this.world, var1, var2, null);
        }

        var3.calculateSkyLight();
        return var3;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        Biome var6 = this.world.getBiome(var4 + 16, var5 + 16);
        boolean var7 = false;
        this.random.setSeed(this.world.getSeed());
        long var8 = this.random.nextLong() / 2L * 2L + 1L;
        long var10 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var8 + var3 * var10 ^ this.world.getSeed());

        for (StructureFeature var13 : this.field_4941) {
            boolean var14 = var13.method_48(this.world, this.random, var2, var3);
            if (var13 instanceof VillageStructure) {
                var7 |= var14;
            }
        }

        if (this.field_4944 != null && !var7 && this.random.nextInt(4) == 0) {
            int var16 = var4 + this.random.nextInt(16) + 8;
            int var19 = this.random.nextInt(256);
            int var22 = var5 + this.random.nextInt(16) + 8;
            this.field_4944.method_4028(this.world, this.random, var16, var19, var22);
        }

        if (this.field_4945 != null && !var7 && this.random.nextInt(8) == 0) {
            int var17 = var4 + this.random.nextInt(16) + 8;
            int var20 = this.random.nextInt(this.random.nextInt(248) + 8);
            int var23 = var5 + this.random.nextInt(16) + 8;
            if (var20 < 63 || this.random.nextInt(10) == 0) {
                this.field_4945.method_4028(this.world, this.random, var17, var20, var23);
            }
        }

        if (this.field_4943) {
            for (int var18 = 0; var18 < 8; var18++) {
                int var21 = var4 + this.random.nextInt(16) + 8;
                int var24 = this.random.nextInt(256);
                int var15 = var5 + this.random.nextInt(16) + 8;
                new DungeonFeature().method_4028(this.world, this.random, var21, var24, var15);
            }
        }

        if (this.field_4942) {
            var6.decorate(this.world, this.random, var4, var5);
        }
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flushChunks() {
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
        return var5.getSpawnEntries(var1);
    }

    @Override
    public Vec3i getFeatureLocation(World var1, String var2, int var3, int var4, int var5) {
        if ("Stronghold".equals(var2)) {
            for (StructureFeature var7 : this.field_4941) {
                if (var7 instanceof StrongholdStructure) {
                    return var7.method_47(var1, var3, var4, var5);
                }
            }
        }

        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void method_4702(int var1, int var2) {
        for (StructureFeature var4 : this.field_4941) {
            var4.method_4004(this, this.world, var1, var2, null);
        }
    }
}

