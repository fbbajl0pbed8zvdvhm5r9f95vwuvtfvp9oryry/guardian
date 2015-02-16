package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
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
    private final BlockState[] blocks = new BlockState[256];
    private final FlatWorldGeneratorSettings settings;
    private final List<StructureFeature> structures = Lists.newArrayList();
    private final boolean hasDecoration;
    private final boolean hasDungeons;
    private LakeFeature waterLake;
    private LakeFeature lavaLake;

    public FlatChunkGenerator(World world, long l, boolean bl, String string) {
        this.world = world;
        this.random = new Random(l);
        this.settings = FlatWorldGeneratorSettings.of(string);
        if (bl) {
            Map<String, Map<String, String>> map = this.settings.getFeatures();
            if (map.containsKey("village")) {
                Map<String, String> map2 = map.get("village");
                if (!map2.containsKey("size")) {
                    map2.put("size", "1");
                }

                this.structures.add(new VillageStructure(map2));
            }

            if (map.containsKey("biome_1")) {
                this.structures.add(new TempleStructure(map.get("biome_1")));
            }

            if (map.containsKey("mineshaft")) {
                this.structures.add(new MineshaftStructure(map.get("mineshaft")));
            }

            if (map.containsKey("stronghold")) {
                this.structures.add(new StrongholdStructure(map.get("stronghold")));
            }

            if (map.containsKey("oceanmonument")) {
                this.structures.add(new OceanMonumentStructure(map.get("oceanmonument")));
            }
        }

        if (this.settings.getFeatures().containsKey("lake")) {
            this.waterLake = new LakeFeature(Blocks.WATER);
        }

        if (this.settings.getFeatures().containsKey("lava_lake")) {
            this.lavaLake = new LakeFeature(Blocks.LAVA);
        }

        this.hasDungeons = this.settings.getFeatures().containsKey("dungeon");
        int i = 0;
        int j = 0;
        boolean bl2 = true;

        for (FlatWorldLayer flatWorldLayer : this.settings.getLayers()) {
            for (int k = flatWorldLayer.getY(); k < flatWorldLayer.getY() + flatWorldLayer.getSize(); k++) {
                BlockState blockState = flatWorldLayer.getBlockState();
                if (blockState.getBlock() != Blocks.AIR) {
                    bl2 = false;
                    this.blocks[k] = blockState;
                }
            }

            if (flatWorldLayer.getBlockState().getBlock() == Blocks.AIR) {
                j += flatWorldLayer.getSize();
            } else {
                i += flatWorldLayer.getSize() + j;
                j = 0;
            }
        }

        world.setSeaLevel(i);
        this.hasDecoration = bl2 ? false : this.settings.getFeatures().containsKey("decoration");
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        BlockStateStorage blockStateStorage = new BlockStateStorage();

        for (int k = 0; k < this.blocks.length; k++) {
            BlockState blockState = this.blocks[k];
            if (blockState != null) {
                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        blockStateStorage.set(l, k, m, blockState);
                    }
                }
            }
        }

        for (Generator generator : this.structures) {
            generator.place(this, this.world, i, j, blockStateStorage);
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        Biome[] biomes = this.world.getBiomeSource().getBiomes(null, i * 16, j * 16, 16, 16);
        byte[] bs = worldChunk.getBiomes();

        for (int n = 0; n < bs.length; n++) {
            bs[n] = (byte)biomes[n].id;
        }

        worldChunk.populateHeightMap();
        return worldChunk;
    }

    @Override
    public boolean hasChunk(int i, int j) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource chunkSource, int i, int j) {
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = this.world.getBiome(new BlockPos(k + 16, 0, l + 16));
        boolean bl = false;
        this.random.setSeed(this.world.getSeed());
        long m = this.random.nextLong() / 2L * 2L + 1L;
        long n = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(i * m + j * n ^ this.world.getSeed());
        ChunkPos chunkPos = new ChunkPos(i, j);

        for (StructureFeature structureFeature : this.structures) {
            boolean bl2 = structureFeature.place(this.world, this.random, chunkPos);
            if (structureFeature instanceof VillageStructure) {
                bl |= bl2;
            }
        }

        if (this.waterLake != null && !bl && this.random.nextInt(4) == 0) {
            this.waterLake.place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
        }

        if (this.lavaLake != null && !bl && this.random.nextInt(8) == 0) {
            BlockPos blockPos2 = blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(this.random.nextInt(248) + 8), this.random.nextInt(16) + 8);
            if (blockPos2.getY() < this.world.getSeaLevel() || this.random.nextInt(10) == 0) {
                this.lavaLake.place(this.world, this.random, blockPos2);
            }
        }

        if (this.hasDungeons) {
            for (int o = 0; o < 8; o++) {
                new DungeonFeature()
                    .place(this.world, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
            }
        }

        if (this.hasDecoration) {
            biome.decorate(this.world, this.random, blockPos);
        }
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource chunkSource, WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public boolean save(boolean bl, ProgressListener progressListener) {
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
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos) {
        if ("Stronghold".equals(string)) {
            for (StructureFeature structureFeature : this.structures) {
                if (structureFeature instanceof StrongholdStructure) {
                    return structureFeature.findNearestPosition(world, blockPos);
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
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
        for (StructureFeature structureFeature : this.structures) {
            structureFeature.place(this, this.world, i, j, null);
        }
    }

    @Override
    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

