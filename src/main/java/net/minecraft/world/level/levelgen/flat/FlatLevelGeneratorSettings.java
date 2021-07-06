package net.minecraft.world.level.levelgen.flat;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.Features;
import net.minecraft.data.worldgen.StructureFeatures;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlatLevelGeneratorSettings {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Codec<FlatLevelGeneratorSettings> CODEC = RecordCodecBuilder.<FlatLevelGeneratorSettings>create(
            instance -> instance.group(
                    RegistryLookupCodec.create(Registry.BIOME_REGISTRY).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.biomes),
                    StructureSettings.CODEC.fieldOf("structures").forGetter(FlatLevelGeneratorSettings::structureSettings),
                    FlatLayerInfo.CODEC.listOf().fieldOf("layers").forGetter(FlatLevelGeneratorSettings::getLayersInfo),
                    Codec.BOOL.fieldOf("lakes").orElse(false).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.addLakes),
                    Codec.BOOL.fieldOf("features").orElse(false).forGetter(flatLevelGeneratorSettings -> flatLevelGeneratorSettings.decoration),
                    Biome.CODEC
                        .optionalFieldOf("biome")
                        .orElseGet(Optional::empty)
                        .forGetter(flatLevelGeneratorSettings -> Optional.of(flatLevelGeneratorSettings.biome))
                )
                .apply(instance, FlatLevelGeneratorSettings::new)
        )
        .comapFlatMap(FlatLevelGeneratorSettings::validateHeight, Function.identity())
        .stable();
    private static final Map<StructureFeature<?>, ConfiguredStructureFeature<?, ?>> STRUCTURE_FEATURES = Util.make(Maps.newHashMap(), structureFeatures -> {
        structureFeatures.put(StructureFeature.MINESHAFT, StructureFeatures.MINESHAFT);
        structureFeatures.put(StructureFeature.VILLAGE, StructureFeatures.VILLAGE_PLAINS);
        structureFeatures.put(StructureFeature.STRONGHOLD, StructureFeatures.STRONGHOLD);
        structureFeatures.put(StructureFeature.SWAMP_HUT, StructureFeatures.SWAMP_HUT);
        structureFeatures.put(StructureFeature.DESERT_PYRAMID, StructureFeatures.DESERT_PYRAMID);
        structureFeatures.put(StructureFeature.JUNGLE_TEMPLE, StructureFeatures.JUNGLE_TEMPLE);
        structureFeatures.put(StructureFeature.IGLOO, StructureFeatures.IGLOO);
        structureFeatures.put(StructureFeature.OCEAN_RUIN, StructureFeatures.OCEAN_RUIN_COLD);
        structureFeatures.put(StructureFeature.SHIPWRECK, StructureFeatures.SHIPWRECK);
        structureFeatures.put(StructureFeature.OCEAN_MONUMENT, StructureFeatures.OCEAN_MONUMENT);
        structureFeatures.put(StructureFeature.END_CITY, StructureFeatures.END_CITY);
        structureFeatures.put(StructureFeature.WOODLAND_MANSION, StructureFeatures.WOODLAND_MANSION);
        structureFeatures.put(StructureFeature.NETHER_BRIDGE, StructureFeatures.NETHER_BRIDGE);
        structureFeatures.put(StructureFeature.PILLAGER_OUTPOST, StructureFeatures.PILLAGER_OUTPOST);
        structureFeatures.put(StructureFeature.RUINED_PORTAL, StructureFeatures.RUINED_PORTAL_STANDARD);
        structureFeatures.put(StructureFeature.BASTION_REMNANT, StructureFeatures.BASTION_REMNANT);
    });
    private final Registry<Biome> biomes;
    private final StructureSettings structureSettings;
    private final List<FlatLayerInfo> layersInfo = Lists.newArrayList();
    private Supplier<Biome> biome;
    private final List<BlockState> layers;
    private boolean voidGen;
    private boolean decoration;
    private boolean addLakes;

    private static DataResult<FlatLevelGeneratorSettings> validateHeight(FlatLevelGeneratorSettings flatSettings) {
        int i = flatSettings.layersInfo.stream().mapToInt(FlatLayerInfo::getHeight).sum();
        return i > DimensionType.Y_SIZE
            ? DataResult.error("Sum of layer heights is > " + DimensionType.Y_SIZE, flatSettings)
            : DataResult.success(flatSettings);
    }

    private FlatLevelGeneratorSettings(
        Registry<Biome> biomes,
        StructureSettings structureSettings,
        List<FlatLayerInfo> layersInfo,
        boolean addLakes,
        boolean decoration,
        Optional<Supplier<Biome>> biome
    ) {
        this(structureSettings, biomes);
        if (addLakes) {
            this.setAddLakes();
        }

        if (decoration) {
            this.setDecoration();
        }

        this.layersInfo.addAll(layersInfo);
        this.updateLayers();
        if (!biome.isPresent()) {
            LOGGER.error("Unknown biome, defaulting to plains");
            this.biome = () -> biomes.getOrThrow(Biomes.PLAINS);
        } else {
            this.biome = biome.get();
        }
    }

    public FlatLevelGeneratorSettings(StructureSettings structureSettings, Registry<Biome> biomes) {
        this.biomes = biomes;
        this.structureSettings = structureSettings;
        this.biome = () -> biomes.getOrThrow(Biomes.PLAINS);
        this.layers = Lists.newArrayList();
    }

    /**
     * @return A new {@code FlatLevelGeneratorSettings} populated from this one, but with the provided structure settings.
     */
    public FlatLevelGeneratorSettings withStructureSettings(StructureSettings structureSettings) {
        return this.withLayers(this.layersInfo, structureSettings);
    }

    /**
     * @return A new {@code FlatLevelGeneratorSettings} populated from this one, but with the provided layers and structure settings.
     */
    public FlatLevelGeneratorSettings withLayers(List<FlatLayerInfo> layersInfo, StructureSettings structureSettings) {
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(structureSettings, this.biomes);

        for (FlatLayerInfo flatLayerInfo : layersInfo) {
            flatLevelGeneratorSettings.layersInfo.add(new FlatLayerInfo(flatLayerInfo.getHeight(), flatLayerInfo.getBlockState().getBlock()));
            flatLevelGeneratorSettings.updateLayers();
        }

        flatLevelGeneratorSettings.setBiome(this.biome);
        if (this.decoration) {
            flatLevelGeneratorSettings.setDecoration();
        }

        if (this.addLakes) {
            flatLevelGeneratorSettings.setAddLakes();
        }

        return flatLevelGeneratorSettings;
    }

    public void setDecoration() {
        this.decoration = true;
    }

    public void setAddLakes() {
        this.addLakes = true;
    }

    public Biome getBiomeFromSettings() {
        Biome biome = this.getBiome();
        BiomeGenerationSettings biomeGenerationSettings = biome.getGenerationSettings();
        BiomeGenerationSettings.Builder builder = new BiomeGenerationSettings.Builder().surfaceBuilder(biomeGenerationSettings.getSurfaceBuilder());
        if (this.addLakes) {
            builder.addFeature(GenerationStep.Decoration.LAKES, Features.LAKE_WATER);
            builder.addFeature(GenerationStep.Decoration.LAKES, Features.LAKE_LAVA);
        }

        for (Entry<StructureFeature<?>, StructureFeatureConfiguration> entry : this.structureSettings.structureConfig().entrySet()) {
            builder.addStructureStart(biomeGenerationSettings.withBiomeConfig(STRUCTURE_FEATURES.get(entry.getKey())));
        }

        boolean bl = (!this.voidGen || this.biomes.getResourceKey(biome).equals(Optional.of(Biomes.THE_VOID))) && this.decoration;
        if (bl) {
            List<List<Supplier<ConfiguredFeature<?, ?>>>> list = biomeGenerationSettings.features();

            for (int i = 0; i < list.size(); i++) {
                if (i != GenerationStep.Decoration.UNDERGROUND_STRUCTURES.ordinal() && i != GenerationStep.Decoration.SURFACE_STRUCTURES.ordinal()) {
                    for (Supplier<ConfiguredFeature<?, ?>> supplier : list.get(i)) {
                        builder.addFeature(i, supplier);
                    }
                }
            }
        }

        List<BlockState> list3 = this.getLayers();

        for (int j = 0; j < list3.size(); j++) {
            BlockState blockState = list3.get(j);
            if (!Heightmap.Types.MOTION_BLOCKING.isOpaque().test(blockState)) {
                list3.set(j, null);
                builder.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, Feature.FILL_LAYER.configured(new LayerConfiguration(j, blockState)));
            }
        }

        return new Biome.BiomeBuilder()
            .precipitation(biome.getPrecipitation())
            .biomeCategory(biome.getBiomeCategory())
            .depth(biome.getDepth())
            .scale(biome.getScale())
            .temperature(biome.getBaseTemperature())
            .downfall(biome.getDownfall())
            .specialEffects(biome.getSpecialEffects())
            .generationSettings(builder.build())
            .mobSpawnSettings(biome.getMobSettings())
            .build();
    }

    public StructureSettings structureSettings() {
        return this.structureSettings;
    }

    /**
     * Return the biome used on this preset.
     */
    public Biome getBiome() {
        return this.biome.get();
    }

    public void setBiome(Supplier<Biome> biome) {
        this.biome = biome;
    }

    /**
     * Return the list of layers on this preset.
     */
    public List<FlatLayerInfo> getLayersInfo() {
        return this.layersInfo;
    }

    public List<BlockState> getLayers() {
        return this.layers;
    }

    public void updateLayers() {
        this.layers.clear();

        for (FlatLayerInfo flatLayerInfo : this.layersInfo) {
            for (int i = 0; i < flatLayerInfo.getHeight(); i++) {
                this.layers.add(flatLayerInfo.getBlockState());
            }
        }

        this.voidGen = this.layers.stream().allMatch(state -> state.is(Blocks.AIR));
    }

    public static FlatLevelGeneratorSettings getDefault(Registry<Biome> biomes) {
        StructureSettings structureSettings = new StructureSettings(
            Optional.of(StructureSettings.DEFAULT_STRONGHOLD),
            Maps.newHashMap(ImmutableMap.of(StructureFeature.VILLAGE, StructureSettings.DEFAULTS.get(StructureFeature.VILLAGE)))
        );
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(structureSettings, biomes);
        flatLevelGeneratorSettings.biome = () -> biomes.getOrThrow(Biomes.PLAINS);
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        flatLevelGeneratorSettings.updateLayers();
        return flatLevelGeneratorSettings;
    }
}

