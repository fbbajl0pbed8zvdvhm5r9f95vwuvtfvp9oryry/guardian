package net.minecraft.world.gen.chunk;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkGenerator;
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

public class FlatChunkGenerator implements ChunkGenerator {
    private final World world;
    private final Random random;
    private final BlockState[] blocks = new BlockState[256];
    private final FlatWorldGeneratorSettings settings;
    private final Map<String, StructureFeature> structures = new HashMap<>();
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

                this.structures.put("Village", new VillageStructure(map2));
            }

            if (map.containsKey("biome_1")) {
                this.structures.put("Temple", new TempleStructure(map.get("biome_1")));
            }

            if (map.containsKey("mineshaft")) {
                this.structures.put("Mineshaft", new MineshaftStructure(map.get("mineshaft")));
            }

            if (map.containsKey("stronghold")) {
                this.structures.put("Stronghold", new StrongholdStructure(map.get("stronghold")));
            }

            if (map.containsKey("oceanmonument")) {
                this.structures.put("Monument", new OceanMonumentStructure(map.get("oceanmonument")));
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
        this.hasDecoration = bl2 && this.settings.getBiome() != Biome.getId(Biomes.VOID) ? false : this.settings.getFeatures().containsKey("decoration");
    }

    @Override
    public WorldChunk generateChunk(int i, int j) {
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

        for (Generator generator : this.structures.values()) {
            generator.place(this.world, i, j, blockStateStorage);
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        Biome[] biomes = this.world.getBiomeSource().getBiomes(null, i * 16, j * 16, 16, 16);
        byte[] bs = worldChunk.getBiomes();

        for (int n = 0; n < bs.length; n++) {
            bs[n] = (byte)Biome.getId(biomes[n]);
        }

        worldChunk.populateHeightMap();
        return worldChunk;
    }

    @Override
    public void populateChunk(int i, int j) {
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

        for (StructureFeature structureFeature : this.structures.values()) {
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
    public boolean populateChunkAfterTerrain(WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        StructureFeature structureFeature = this.structures.get(string);
        return structureFeature != null ? structureFeature.findNearestPosition(world, blockPos, bl) : null;
    }

    @Override
    public boolean isInsideStructure(World world, String string, BlockPos blockPos) {
        StructureFeature structureFeature = this.structures.get(string);
        return structureFeature != null ? structureFeature.isInside(blockPos) : false;
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
        for (StructureFeature structureFeature : this.structures.values()) {
            structureFeature.place(this.world, i, j, null);
        }
    }
}

