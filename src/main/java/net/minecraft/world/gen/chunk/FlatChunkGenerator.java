package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.spawner.PhantomSpawner;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.surface.ConfiguredSurfaceBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlatChunkGenerator extends AbstractChunkGenerator<FlatChunkGeneratorSettings> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final FlatChunkGeneratorSettings settings;
    private final Biome biome;
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();

    public FlatChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, FlatChunkGeneratorSettings flatChunkGeneratorSettings) {
        super(worldAccess, biomeSource);
        this.settings = flatChunkGeneratorSettings;
        this.biome = this.configureBiome();
    }

    private Biome configureBiome() {
        Biome biome = Biome.get(this.settings.getBiome());
        FlatChunkGenerator.FlatBiome flatBiome = new FlatChunkGenerator.FlatBiome(
            biome.getSurfaceBuilder(),
            biome.getPrecipitation(),
            biome.getBiomeCategory(),
            biome.getDepth(),
            biome.getScale(),
            biome.getTemperature(),
            biome.getDownfall(),
            biome.getWaterColor(),
            biome.getWaterFogColor(),
            biome.getParent()
        );
        Map<String, Map<String, String>> map = this.settings.getFeatures();

        for (String string : map.keySet()) {
            ConfiguredFeature<?, ?>[] configuredFeatures = FlatChunkGeneratorSettings.STRUCTURES.get(string);
            if (configuredFeatures != null) {
                for (ConfiguredFeature<?, ?> configuredFeature : configuredFeatures) {
                    flatBiome.addFeature(FlatChunkGeneratorSettings.STRUCTURES_GENERATION_STEP.get(configuredFeature), configuredFeature);
                    Feature<?> feature = configuredFeature.getFeature();
                    if (feature instanceof StructureFeature) {
                        Configuration configuration = biome.getStructureConfig((StructureFeature<?>)feature);
                        flatBiome.addStructure(
                            (StructureFeature)feature,
                            configuration != null ? configuration : FlatChunkGeneratorSettings.STRUCTURE_CONFIGURATIONS.get(configuredFeature)
                        );
                    }
                }
            }
        }

        boolean bl = (!this.settings.hasVoidPlatform() || biome == Biomes.VOID) && map.containsKey("decoration");
        if (bl) {
            List<GenerationStep.Decoration> list = Lists.newArrayList();
            list.add(GenerationStep.Decoration.UNDERGROUND_ORES);
            list.add(GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            list.add(GenerationStep.Decoration.SURFACE_STRUCTURES);

            for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
                if (!list.contains(decoration)) {
                    for (ConfiguredFeature<?, ?> configuredFeature2 : biome.getFeatures(decoration)) {
                        flatBiome.addFeature(decoration, configuredFeature2);
                    }
                }
            }
        }

        return flatBiome;
    }

    @Override
    public void generate(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
        this.placeLayers(i, j, chunkAccess);
        chunkAccess.addHeightMaps(HeightMap.Type.LIQUID, HeightMap.Type.SOLID);
        chunkAccess.setStatus(ChunkStatus.BASE);
    }

    @Override
    public void carve(WorldGenRegion worldGenRegion, GenerationStep.Carving carving) {
        int i = 8;
        int j = worldGenRegion.getChunkX();
        int k = worldGenRegion.getChunkZ();
        BitSet bitSet = new BitSet(65536);
        WorldGenRandom worldGenRandom = new WorldGenRandom();

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                for (ConfiguredWorldCarver<?> configuredWorldCarver : this.biome.getCarvers(GenerationStep.Carving.AIR)) {
                    worldGenRandom.setLargeFeatureSeed(worldGenRegion.getWorld().getSeed(), l, m);
                    if (configuredWorldCarver.isStartChunk(worldGenRegion, worldGenRandom, l, m, Configuration.NONE)) {
                        configuredWorldCarver.carve(worldGenRegion, worldGenRandom, l, m, j, k, bitSet, Configuration.NONE);
                    }
                }
            }
        }
    }

    public FlatChunkGeneratorSettings getSettings() {
        return this.settings;
    }

    @Override
    public double[] getSurfaceNoise(int i, int j) {
        return new double[0];
    }

    @Override
    public int getSpawnHeight() {
        return 4;
    }

    @Override
    public void decorate(WorldGenRegion worldGenRegion) {
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        long m = worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), k, l);

        for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
            if (decoration.m_59977450() == GenerationStep.C_28981615.MAIN) {
                this.biome.placeFeatures(decoration, this, worldGenRegion, m, worldGenRandom, blockPos);
            }
        }

        for (ChunkAccess chunkAccess : worldGenRegion.m_59918256()) {
            chunkAccess.addHeightMaps(HeightMap.Type.RAIN);
        }

        for (GenerationStep.Decoration decoration2 : GenerationStep.Decoration.values()) {
            if (decoration2.m_59977450() == GenerationStep.C_28981615.POST_RAIN_HEIGHTMAP) {
                this.biome.placeFeatures(decoration2, this, worldGenRegion, m, worldGenRandom, blockPos);
            }
        }
    }

    @Override
    public void populate(WorldGenRegion worldGenRegion) {
    }

    public void placeLayers(int i, int j, ChunkAccess chunkAccess) {
        BlockState[] blockStates = this.settings.getBlocks();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < blockStates.length; k++) {
            BlockState blockState = blockStates[k];
            if (blockState != null) {
                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        chunkAccess.setBlockState(mutable.set(l, k, m), blockState);
                    }
                }
            }
        }
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Override
    public int tickSpawners(World world, boolean bl, boolean bl2) {
        int i = 0;
        return i + this.phantomSpawner.tick(world, bl, bl2);
    }

    @Override
    public boolean canGenerateStructure(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return this.biome.hasStructure(structureFeature);
    }

    @Nullable
    @Override
    public Configuration getStructureConfiguration(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return this.biome.getStructureConfig(structureFeature);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl, int i) {
        return !this.settings.getFeatures().keySet().contains(string) ? null : super.findNearestStructure(world, string, blockPos, bl, i);
    }

    class FlatBiome extends Biome {
        protected FlatBiome(
            ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder,
            Biome.Precipitation precipitation,
            Biome.BiomeCategory biomeCategory,
            float f,
            float g,
            float h,
            float i,
            int j,
            int k,
            String string
        ) {
            super(
                new Biome.Builder()
                    .setSurfaceBuilder(configuredSurfaceBuilder)
                    .setPrecipitation(precipitation)
                    .setBiomeCategory(biomeCategory)
                    .setDepth(f)
                    .setScale(g)
                    .setTemperature(h)
                    .setDownfall(i)
                    .setWaterColor(j)
                    .setWaterFogColor(k)
                    .setParent(string)
            );
        }
    }
}

