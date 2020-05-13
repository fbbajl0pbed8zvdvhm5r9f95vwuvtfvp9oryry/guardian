package net.minecraft.world.level.levelgen;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.surfacebuilders.ConfiguredSurfaceBuilder;

public class FlatLevelSource extends ChunkGenerator {
    private final Biome biomeWrapper;
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();
    private final CatSpawner catSpawner = new CatSpawner();
    private final FlatLevelGeneratorSettings settings;

    public FlatLevelSource(FlatLevelGeneratorSettings flatLevelGeneratorSettings) {
        super(new FixedBiomeSource(flatLevelGeneratorSettings.getBiome()), flatLevelGeneratorSettings.structureSettings());
        this.settings = flatLevelGeneratorSettings;
        this.biomeWrapper = this.getBiomeFromSettings();
    }

    @Environment(EnvType.CLIENT)
    public ChunkGenerator withSeed(long l) {
        return this;
    }

    private Biome getBiomeFromSettings() {
        Biome biome = this.settings.getBiome();
        FlatLevelBiomeWrapper flatLevelBiomeWrapper = new FlatLevelBiomeWrapper(biome.getSurfaceBuilder(), biome.getPrecipitation(), biome.getBiomeCategory(), biome.getDepth(), biome.getScale(), biome.getTemperature(), biome.getDownfall(), biome.getSpecialEffects(), biome.getParent());
        Map<String, Map<String, String>> map = this.settings.getStructuresOptions();
        Iterator var4 = map.keySet().iterator();

        while(true) {
            ConfiguredFeature[] configuredFeatures;
            int var8;
            do {
                if (!var4.hasNext()) {
                    boolean bl = (!this.settings.isVoidGen() || biome == Biomes.THE_VOID) && map.containsKey("decoration");
                    if (bl) {
                        List<GenerationStep.Decoration> list = Lists.newArrayList();
                        list.add(GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
                        list.add(GenerationStep.Decoration.SURFACE_STRUCTURES);
                        GenerationStep.Decoration[] var17 = GenerationStep.Decoration.values();
                        int var19 = var17.length;

                        for(var8 = 0; var8 < var19; ++var8) {
                            GenerationStep.Decoration decoration = var17[var8];
                            if (!list.contains(decoration)) {
                                Iterator var22 = biome.getFeaturesForStep(decoration).iterator();

                                while(var22.hasNext()) {
                                    ConfiguredFeature<?, ?> configuredFeature2 = (ConfiguredFeature)var22.next();
                                    flatLevelBiomeWrapper.addFeature(decoration, configuredFeature2);
                                }
                            }
                        }
                    }

                    BlockState[] blockStates = this.settings.getLayers();

                    for(int i = 0; i < blockStates.length; ++i) {
                        BlockState blockState = blockStates[i];
                        if (blockState != null && !Heightmap.Types.MOTION_BLOCKING.isOpaque().test(blockState)) {
                            this.settings.deleteLayer(i);
                            flatLevelBiomeWrapper.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, Feature.FILL_LAYER.configured(new LayerConfiguration(i, blockState)));
                        }
                    }

                    return flatLevelBiomeWrapper;
                }

                String string = (String)var4.next();
                configuredFeatures = (ConfiguredFeature[])FlatLevelGeneratorSettings.STRUCTURE_FEATURES.get(string);
            } while(configuredFeatures == null);

            ConfiguredFeature[] var7 = configuredFeatures;
            var8 = configuredFeatures.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                ConfiguredFeature<?, ?> configuredFeature = var7[var9];
                flatLevelBiomeWrapper.addFeature((GenerationStep.Decoration)FlatLevelGeneratorSettings.STRUCTURE_FEATURES_STEP.get(configuredFeature), configuredFeature);
                if (configuredFeature.feature instanceof StructureFeature) {
                    StructureFeature<FeatureConfiguration> structureFeature = (StructureFeature)configuredFeature.feature;
                    FeatureConfiguration featureConfiguration = biome.getStructureConfiguration(structureFeature);
                    FeatureConfiguration featureConfiguration2 = featureConfiguration != null ? featureConfiguration : (FeatureConfiguration)FlatLevelGeneratorSettings.STRUCTURE_FEATURES_DEFAULT.get(configuredFeature);
                    flatLevelBiomeWrapper.addStructureStart(structureFeature.configured(featureConfiguration2));
                }
            }
        }
    }

    public void buildSurfaceAndBedrock(WorldGenRegion worldGenRegion, ChunkAccess chunkAccess) {
    }

    public int getSpawnHeight() {
        BlockState[] blockStates = this.settings.getLayers();

        for(int i = 0; i < blockStates.length; ++i) {
            BlockState blockState = blockStates[i] == null ? Blocks.AIR.defaultBlockState() : blockStates[i];
            if (!Heightmap.Types.MOTION_BLOCKING.isOpaque().test(blockState)) {
                return i - 1;
            }
        }

        return blockStates.length;
    }

    protected Biome getCarvingOrDecorationBiome(BiomeManager biomeManager, BlockPos blockPos) {
        return this.biomeWrapper;
    }

    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        return this.biomeWrapper.isValidStart(structureFeature);
    }

    public void fillFromNoise(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess) {
        BlockState[] blockStates = this.settings.getLayers();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Heightmap heightmap = chunkAccess.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = chunkAccess.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        for(int i = 0; i < blockStates.length; ++i) {
            BlockState blockState = blockStates[i];
            if (blockState != null) {
                for(int j = 0; j < 16; ++j) {
                    for(int k = 0; k < 16; ++k) {
                        chunkAccess.setBlockState(mutableBlockPos.set(j, i, k), blockState, false);
                        heightmap.update(j, i, k, blockState);
                        heightmap2.update(j, i, k, blockState);
                    }
                }
            }
        }

    }

    public int getBaseHeight(int i, int j, Heightmap.Types types) {
        BlockState[] blockStates = this.settings.getLayers();

        for(int k = blockStates.length - 1; k >= 0; --k) {
            BlockState blockState = blockStates[k];
            if (blockState != null && types.isOpaque().test(blockState)) {
                return k + 1;
            }
        }

        return 0;
    }

    public BlockGetter getBaseColumn(int i, int j) {
        return new NoiseColumn((BlockState[])Arrays.stream(this.settings.getLayers()).map((blockState) -> {
            return blockState == null ? Blocks.AIR.defaultBlockState() : blockState;
        }).toArray((ix) -> {
            return new BlockState[ix];
        }));
    }

    public void tickCustomSpawners(ServerLevel serverLevel, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(serverLevel, bl, bl2);
        this.catSpawner.tick(serverLevel, bl, bl2);
    }

    public boolean isBiomeValidStartForStructure(Biome biome, StructureFeature<? extends FeatureConfiguration> structureFeature) {
        return this.biomeWrapper.isValidStart(structureFeature);
    }

    @Nullable
    public <C extends FeatureConfiguration> C getStructureConfiguration(Biome biome, StructureFeature<C> structureFeature) {
        return this.biomeWrapper.getStructureConfiguration(structureFeature);
    }

    @Nullable
    public BlockPos findNearestMapFeature(ServerLevel serverLevel, String string, BlockPos blockPos, int i, boolean bl) {
        return !this.settings.getStructuresOptions().keySet().contains(string.toLowerCase(Locale.ROOT)) ? null : super.findNearestMapFeature(serverLevel, string, blockPos, i, bl);
    }

    class FlatLevelBiomeWrapper extends Biome {
        protected FlatLevelBiomeWrapper(ConfiguredSurfaceBuilder<?> configuredSurfaceBuilder, Biome.Precipitation precipitation, Biome.BiomeCategory biomeCategory, float f, float g, float h, float i, BiomeSpecialEffects biomeSpecialEffects, String string) {
            super((new Biome.BiomeBuilder()).surfaceBuilder(configuredSurfaceBuilder).precipitation(precipitation).biomeCategory(biomeCategory).depth(f).scale(g).temperature(h).downfall(i).specialEffects(biomeSpecialEffects).parent(string));
        }
    }
}

