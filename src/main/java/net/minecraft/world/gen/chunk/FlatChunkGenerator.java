package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.carver.ConfiguredWorldCarver;
import net.minecraft.world.gen.chunk.settings.FlatChunkGeneratorSettings;
import net.minecraft.world.gen.feature.ConfiguredFeature;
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
        Biome biome = this.settings.getBiome();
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
            C_62232938<?>[] c_62232938s = FlatChunkGeneratorSettings.STRUCTURES.get(string);
            if (c_62232938s != null) {
                for (C_62232938<?> c_62232938 : c_62232938s) {
                    flatBiome.addFeature(FlatChunkGeneratorSettings.STRUCTURES_GENERATION_STEP.get(c_62232938), c_62232938);
                    C_62232938<?> c_622329382 = ((ConfiguredFeature)c_62232938.f_27609132).feature;
                    if (c_622329382.f_72759072 instanceof StructureFeature) {
                        StructureFeature<Configuration> structureFeature = (StructureFeature<Configuration>)c_622329382.f_72759072;
                        Configuration configuration = biome.getStructureConfig(structureFeature);
                        flatBiome.addStructure(
                            structureFeature, configuration != null ? configuration : FlatChunkGeneratorSettings.STRUCTURE_CONFIGURATIONS.get(c_62232938)
                        );
                    }
                }
            }
        }

        boolean bl = (!this.settings.hasVoidPlatform() || biome == Biomes.VOID) && map.containsKey("decoration");
        if (bl) {
            List<GenerationStep.Decoration> list = Lists.newArrayList();
            list.add(GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            list.add(GenerationStep.Decoration.SURFACE_STRUCTURES);

            for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
                if (!list.contains(decoration)) {
                    for (C_62232938<?> c_622329383 : biome.getFeatures(decoration)) {
                        flatBiome.addFeature(decoration, c_622329383);
                    }
                }
            }
        }

        return flatBiome;
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
        this.m_77550574(chunkAccess);
        chunkAccess.removeNoiseMask();
    }

    @Override
    protected void m_77550574(ChunkAccess chunkAccess) {
        BlockState[] blockStates = this.settings.getBlocks();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < blockStates.length; i++) {
            BlockState blockState = blockStates[i];
            if (blockState != null) {
                for (int j = 0; j < 16; j++) {
                    for (int k = 0; k < 16; k++) {
                        chunkAccess.setBlockState(mutable.set(j, i, k), blockState, false);
                    }
                }
            }
        }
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
                List<ConfiguredWorldCarver<?>> list = this.biome.getCarvers(GenerationStep.Carving.AIR);
                ListIterator<ConfiguredWorldCarver<?>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int n = listIterator.nextIndex();
                    ConfiguredWorldCarver<?> configuredWorldCarver = listIterator.next();
                    worldGenRandom.setLargeFeatureSeed(worldGenRegion.getWorld().getSeed() + n, l, m);
                    if (configuredWorldCarver.m_90392728(worldGenRegion, worldGenRandom, l, m)) {
                        configuredWorldCarver.m_19206700(worldGenRegion, worldGenRandom, l, m, j, k, bitSet);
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
        ChunkAccess chunkAccess = this.world.getChunkAt(0, 0);
        return chunkAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, 8, 8);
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
            this.biome.placeFeatures(decoration, this, worldGenRegion, m, worldGenRandom, blockPos);
        }
    }

    @Override
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        BlockState[] blockStates = this.settings.getBlocks();
        HeightMap heightMap = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);

        for (int k = 0; k < blockStates.length; k++) {
            BlockState blockState = blockStates[k];
            if (blockState != null) {
                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        bitSet.set(l | m << 4 | k << 8);
                        heightMap.update(l, k, m, blockState);
                        heightMap2.update(l, k, m, blockState);
                    }
                }
            }
        }
    }

    @Override
    public void tickSpawners(World world, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(world, bl, bl2);
    }

    @Override
    public boolean canGenerateStructure(Biome biome, StructureFeature<? extends Configuration> structureFeature) {
        return this.biome.hasStructure(structureFeature);
    }

    @Nullable
    @Override
    public <C extends Configuration> C getStructureConfiguration(Biome biome, StructureFeature<C> structureFeature) {
        return this.biome.getStructureConfig(structureFeature);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, int i, boolean bl) {
        return !this.settings.getFeatures().keySet().contains(string.toLowerCase(Locale.ROOT))
            ? null
            : super.findNearestStructure(world, string, blockPos, i, bl);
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

