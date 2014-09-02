package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityCategory;
import net.minecraft.structure.MineshaftStructure;
import net.minecraft.structure.OceanMonumentStructure;
import net.minecraft.structure.StrongholdStructure;
import net.minecraft.structure.StructureFeature;
import net.minecraft.structure.TempleStructure;
import net.minecraft.structure.VillageStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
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
    private final BlockState[] field_10123 = new BlockState[256];
    private final FlatWorldHelper field_4940;
    private final List field_4941 = Lists.newArrayList();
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

            if (var6.containsKey("oceanmonument")) {
                this.field_4941.add(new OceanMonumentStructure((Map)var6.get("oceanmonument")));
            }
        }

        if (this.field_4940.getStructures().containsKey("lake")) {
            this.field_4944 = new LakesFeature(Blocks.WATER);
        }

        if (this.field_4940.getStructures().containsKey("lava_lake")) {
            this.field_4945 = new LakesFeature(Blocks.LAVA);
        }

        this.field_4943 = this.field_4940.getStructures().containsKey("dungeon");
        boolean var11 = true;

        for (FlatWorldLayer var8 : this.field_4940.getLayers()) {
            for (int var9 = var8.method_4111(); var9 < var8.method_4111() + var8.getThickness(); var9++) {
                BlockState var10 = var8.getBlockState();
                if (var10.getBlock() != Blocks.AIR) {
                    var11 = false;
                    this.field_10123[var9] = var10;
                }
            }
        }

        this.field_4942 = var11 ? false : this.field_4940.getStructures().containsKey("decoration");
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        ChunkBlockStateStorage var3 = new ChunkBlockStateStorage();

        for (int var4 = 0; var4 < this.field_10123.length; var4++) {
            BlockState var5 = this.field_10123[var4];
            if (var5 != null) {
                for (int var6 = 0; var6 < 16; var6++) {
                    for (int var7 = 0; var7 < 16; var7++) {
                        var3.set(var6, var4, var7, var5);
                    }
                }
            }
        }

        for (Carver var10 : this.field_4941) {
            var10.carveRegion(this, this.world, var1, var2, var3);
        }

        Chunk var9 = new Chunk(this.world, var3, var1, var2);
        Biome[] var11 = this.world.getBiomeSource().method_3861(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var12 = var9.getBiomeArray();

        for (int var13 = 0; var13 < var12.length; var13++) {
            var12[var13] = (byte)var11[var13].id;
        }

        var9.calculateSkyLight();
        return var9;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        BlockPos var6 = new BlockPos(var4, 0, var5);
        Biome var7 = this.world.getBiome(new BlockPos(var4 + 16, 0, var5 + 16));
        boolean var8 = false;
        this.random.setSeed(this.world.getSeed());
        long var9 = this.random.nextLong() / 2L * 2L + 1L;
        long var11 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var9 + var3 * var11 ^ this.world.getSeed());
        ChunkPos var13 = new ChunkPos(var2, var3);

        for (StructureFeature var15 : this.field_4941) {
            boolean var16 = var15.populate(this.world, this.random, var13);
            if (var15 instanceof VillageStructure) {
                var8 |= var16;
            }
        }

        if (this.field_4944 != null && !var8 && this.random.nextInt(4) == 0) {
            this.field_4944.generate(this.world, this.random, var6.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
        }

        if (this.field_4945 != null && !var8 && this.random.nextInt(8) == 0) {
            BlockPos var17 = var6.add(this.random.nextInt(16) + 8, this.random.nextInt(this.random.nextInt(248) + 8), this.random.nextInt(16) + 8);
            if (var17.getY() < 63 || this.random.nextInt(10) == 0) {
                this.field_4945.generate(this.world, this.random, var17);
            }
        }

        if (this.field_4943) {
            for (int var18 = 0; var18 < 8; var18++) {
                new DungeonFeature()
                    .generate(this.world, this.random, var6.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
            }
        }

        if (this.field_4942) {
            var7.decorate(this.world, this.random, new BlockPos(var4, 0, var5));
        }
    }

    @Override
    public boolean isChunkModified(ChunkProvider var1, Chunk var2, int var3, int var4) {
        return false;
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
    public List getSpawnEntries(EntityCategory var1, BlockPos var2) {
        Biome var3 = this.world.getBiome(var2);
        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos getNearestStructurePos(World var1, String var2, BlockPos var3) {
        if ("Stronghold".equals(var2)) {
            for (StructureFeature var5 : this.field_4941) {
                if (var5 instanceof StrongholdStructure) {
                    return var5.method_9269(var1, var3);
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
    public void handleInitialLoad(Chunk var1, int var2, int var3) {
        for (StructureFeature var5 : this.field_4941) {
            var5.carveRegion(this, this.world, var2, var3, null);
        }
    }

    @Override
    public Chunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

