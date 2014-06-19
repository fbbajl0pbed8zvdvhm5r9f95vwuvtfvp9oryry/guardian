package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.feature.LakeFeature;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentStructure;
import net.minecraft.world.gen.structure.StrongholdStructure;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.TempleStructure;
import net.minecraft.world.gen.structure.VillageStructure;

public class FlatChunkGenerator implements ChunkSource {
    private World world;
    private Random random;
    private final Block[] blocks = new Block[256];
    private final byte[] blockMetadata = new byte[256];
    private final FlatWorldGeneratorSettings settings;
    private final List structures = Lists.newArrayList();
    private final boolean hasDecoration;
    private final boolean hasDungeons;
    private LakeFeature waterLake;
    private LakeFeature lavaLake;

    public FlatChunkGenerator(World var1, long var2, boolean var4, String var5) {
        this.world = var1;
        this.random = new Random(var2);
        this.settings = FlatWorldGeneratorSettings.of(var5);
        if (var4) {
            Map var6 = this.settings.getFeatures();
            if (var6.containsKey("village")) {
                Map var7 = (Map)var6.get("village");
                if (!var7.containsKey("size")) {
                    var7.put("size", "1");
                }

                this.structures.add(new VillageStructure(var7));
            }

            if (var6.containsKey("biome_1")) {
                this.structures.add(new TempleStructure((Map)var6.get("biome_1")));
            }

            if (var6.containsKey("mineshaft")) {
                this.structures.add(new MineshaftStructure((Map)var6.get("mineshaft")));
            }

            if (var6.containsKey("stronghold")) {
                this.structures.add(new StrongholdStructure((Map)var6.get("stronghold")));
            }

            if (var6.containsKey("oceanmonument")) {
                this.structures.add(new OceanMonumentStructure((Map)var6.get("oceanmonument")));
            }
        }

        this.hasDecoration = this.settings.getFeatures().containsKey("decoration");
        if (this.settings.getFeatures().containsKey("lake")) {
            this.waterLake = new LakeFeature(Blocks.WATER);
        }

        if (this.settings.getFeatures().containsKey("lava_lake")) {
            this.lavaLake = new LakeFeature(Blocks.LAVA);
        }

        this.hasDungeons = this.settings.getFeatures().containsKey("dungeon");

        for (FlatWorldLayer var10 : this.settings.getLayers()) {
            for (int var8 = var10.getY(); var8 < var10.getY() + var10.getSize(); var8++) {
                this.blocks[var8] = var10.getBlock();
                this.blockMetadata[var8] = (byte)var10.getBlockMetadata();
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
            Block var5 = this.blocks[var4];
            if (var5 != null) {
                int var6 = var4 >> 4;
                WorldChunkSection var7 = var3.getSections()[var6];
                if (var7 == null) {
                    var7 = new WorldChunkSection(var4, !this.world.dimension.hasNoSky());
                    var3.getSections()[var6] = var7;
                }

                for (int var8 = 0; var8 < 16; var8++) {
                    for (int var9 = 0; var9 < 16; var9++) {
                        var7.setBlock(var8, var4 & 15, var9, var5);
                        var7.setBlockMetadata(var8, var4 & 15, var9, this.blockMetadata[var4]);
                    }
                }
            }
        }

        var3.populateHeightMap();
        Biome[] var10 = this.world.getBiomeSource().getBiomes(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var11 = var3.getBiomes();

        for (int var12 = 0; var12 < var11.length; var12++) {
            var11[var12] = (byte)var10[var12].id;
        }

        for (Generator var14 : this.structures) {
            var14.place(this, this.world, var1, var2, null);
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

        for (StructureFeature var15 : this.structures) {
            boolean var16 = var15.place(this.world, this.random, var13);
            if (var15 instanceof VillageStructure) {
                var8 |= var16;
            }
        }

        if (this.waterLake != null && !var8 && this.random.nextInt(4) == 0) {
            this.waterLake.place(this.world, this.random, var6.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
        }

        if (this.lavaLake != null && !var8 && this.random.nextInt(8) == 0) {
            BlockPos var17 = var6.add(this.random.nextInt(16) + 8, this.random.nextInt(this.random.nextInt(248) + 8), this.random.nextInt(16) + 8);
            if (var17.getY() < 63 || this.random.nextInt(10) == 0) {
                this.lavaLake.place(this.world, this.random, var17);
            }
        }

        if (this.hasDungeons) {
            for (int var18 = 0; var18 < 8; var18++) {
                new DungeonFeature()
                    .place(this.world, this.random, var6.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
            }
        }

        if (this.hasDecoration) {
            var7.decorate(this.world, this.random, new BlockPos(var4, 0, var5));
        }
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource var1, WorldChunk var2, int var3, int var4) {
        return false;
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flush() {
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
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        Biome var3 = this.world.getBiome(var2);
        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, BlockPos var3) {
        if ("Stronghold".equals(var2)) {
            for (StructureFeature var5 : this.structures) {
                if (var5 instanceof StrongholdStructure) {
                    return var5.findNearestPosition(var1, var3);
                }
            }
        }

        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(WorldChunk var1, int var2, int var3) {
        for (StructureFeature var5 : this.structures) {
            var5.place(this, this.world, var2, var3, null);
        }
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

