package net.minecraft.world.level.levelgen.flat;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.util.Codecs;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeDefaultFeatures;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.LayerConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.ChanceDecoratorConfiguration;
import net.minecraft.world.level.levelgen.placement.FeatureDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlatLevelGeneratorSettings {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Codec<FlatLevelGeneratorSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        RecordCodecBuilder var10001 = StructureSettings.CODEC.fieldOf("structures").forGetter(FlatLevelGeneratorSettings::structureSettings);
        RecordCodecBuilder var10002 = FlatLayerInfo.CODEC.listOf().fieldOf("layers").forGetter(FlatLevelGeneratorSettings::getLayersInfo);
        RecordCodecBuilder var10003 = Codec.BOOL.fieldOf("lakes").withDefault((Object)false).forGetter((flatLevelGeneratorSettings) -> {
            return flatLevelGeneratorSettings.addLakes;
        });
        RecordCodecBuilder var10004 = Codec.BOOL.fieldOf("features").withDefault((Object)false).forGetter((flatLevelGeneratorSettings) -> {
            return flatLevelGeneratorSettings.decoration;
        });
        MapCodec var10005 = Registry.BIOME.fieldOf("biome");
        Logger var10007 = LOGGER;
        var10007.getClass();
        return instance.group(var10001, var10002, var10003, var10004, Codecs.withDefault(var10005, Util.prefix("Unknown biome, defaulting to plains", var10007::error), () -> {
            return Biomes.PLAINS;
        }).forGetter((flatLevelGeneratorSettings) -> {
            return flatLevelGeneratorSettings.biome;
        })).apply(instance, (Function5)(FlatLevelGeneratorSettings::new));
    }).stable();
    private static final ConfiguredFeature<?, ?> WATER_LAKE_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ?> LAVA_LAKE_COMPOSITE_FEATURE;
    private static final Map<StructureFeature<?>, ConfiguredStructureFeature<?, ?>> STRUCTURE_FEATURES;
    private final StructureSettings structureSettings;
    private final List<FlatLayerInfo> layersInfo;
    private Biome biome;
    private final BlockState[] layers;
    private boolean voidGen;
    private boolean decoration;
    private boolean addLakes;

    public FlatLevelGeneratorSettings(StructureSettings structureSettings, List<FlatLayerInfo> list, boolean bl, boolean bl2, Biome biome) {
        this(structureSettings);
        if (bl) {
            this.setAddLakes();
        }

        if (bl2) {
            this.setDecoration();
        }

        this.layersInfo.addAll(list);
        this.updateLayers();
        this.biome = biome;
    }

    public FlatLevelGeneratorSettings(StructureSettings structureSettings) {
        this.layersInfo = Lists.newArrayList();
        this.layers = new BlockState[256];
        this.decoration = false;
        this.addLakes = false;
        this.structureSettings = structureSettings;
    }

    @Environment(EnvType.CLIENT)
    public FlatLevelGeneratorSettings withStructureSettings(StructureSettings structureSettings) {
        return this.withLayers(this.layersInfo, structureSettings);
    }

    @Environment(EnvType.CLIENT)
    public FlatLevelGeneratorSettings withLayers(List<FlatLayerInfo> list, StructureSettings structureSettings) {
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(structureSettings);
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            FlatLayerInfo flatLayerInfo = (FlatLayerInfo)var4.next();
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
        Biome biome2 = new Biome((new Biome.BiomeBuilder()).surfaceBuilder(biome.getSurfaceBuilder()).precipitation(biome.getPrecipitation()).biomeCategory(biome.getBiomeCategory()).depth(biome.getDepth()).scale(biome.getScale()).temperature(biome.getTemperature()).downfall(biome.getDownfall()).specialEffects(biome.getSpecialEffects()).parent(biome.getParent())) {
        };
        if (this.addLakes) {
            biome2.addFeature(GenerationStep.Decoration.LAKES, WATER_LAKE_COMPOSITE_FEATURE);
            biome2.addFeature(GenerationStep.Decoration.LAKES, LAVA_LAKE_COMPOSITE_FEATURE);
        }

        Iterator var3 = this.structureSettings.structureConfig().entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<StructureFeature<?>, StructureFeatureConfiguration> entry = (Map.Entry)var3.next();
            biome2.addStructureStart(biome.withBiomeConfig((ConfiguredStructureFeature)STRUCTURE_FEATURES.get(entry.getKey())));
        }

        boolean bl = (!this.voidGen || biome == Biomes.THE_VOID) && this.decoration;
        if (bl) {
            List<GenerationStep.Decoration> list = Lists.newArrayList();
            list.add(GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            list.add(GenerationStep.Decoration.SURFACE_STRUCTURES);
            GenerationStep.Decoration[] var5 = GenerationStep.Decoration.values();
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                GenerationStep.Decoration decoration = var5[var7];
                if (!list.contains(decoration)) {
                    Iterator var9 = biome.getFeaturesForStep(decoration).iterator();

                    while(var9.hasNext()) {
                        ConfiguredFeature<?, ?> configuredFeature = (ConfiguredFeature)var9.next();
                        biome2.addFeature(decoration, configuredFeature);
                    }
                }
            }
        }

        BlockState[] blockStates = this.getLayers();

        for(int i = 0; i < blockStates.length; ++i) {
            BlockState blockState = blockStates[i];
            if (blockState != null && !Heightmap.Types.MOTION_BLOCKING.isOpaque().test(blockState)) {
                this.layers[i] = null;
                biome2.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, Feature.FILL_LAYER.configured(new LayerConfiguration(i, blockState)));
            }
        }

        return biome2;
    }

    public StructureSettings structureSettings() {
        return this.structureSettings;
    }

    public Biome getBiome() {
        return this.biome;
    }

    public void setBiome(Biome biome) {
        this.biome = biome;
    }

    public List<FlatLayerInfo> getLayersInfo() {
        return this.layersInfo;
    }

    public BlockState[] getLayers() {
        return this.layers;
    }

    public void updateLayers() {
        Arrays.fill(this.layers, 0, this.layers.length, (Object)null);
        int i = 0;

        FlatLayerInfo flatLayerInfo;
        for(Iterator var2 = this.layersInfo.iterator(); var2.hasNext(); i += flatLayerInfo.getHeight()) {
            flatLayerInfo = (FlatLayerInfo)var2.next();
            flatLayerInfo.setStart(i);
        }

        this.voidGen = true;
        Iterator var5 = this.layersInfo.iterator();

        while(var5.hasNext()) {
            FlatLayerInfo flatLayerInfo2 = (FlatLayerInfo)var5.next();

            for(int j = flatLayerInfo2.getStart(); j < flatLayerInfo2.getStart() + flatLayerInfo2.getHeight(); ++j) {
                BlockState blockState = flatLayerInfo2.getBlockState();
                if (!blockState.is(Blocks.AIR)) {
                    this.voidGen = false;
                    this.layers[j] = blockState;
                }
            }
        }

    }

    public static FlatLevelGeneratorSettings getDefault() {
        StructureSettings structureSettings = new StructureSettings(Optional.of(StructureSettings.DEFAULT_STRONGHOLD), Maps.newHashMap(ImmutableMap.of(StructureFeature.VILLAGE, StructureSettings.DEFAULTS.get(StructureFeature.VILLAGE))));
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(structureSettings);
        flatLevelGeneratorSettings.setBiome(Biomes.PLAINS);
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        flatLevelGeneratorSettings.updateLayers();
        return flatLevelGeneratorSettings;
    }

    static {
        WATER_LAKE_COMPOSITE_FEATURE = Feature.LAKE.configured(new BlockStateConfiguration(Blocks.WATER.defaultBlockState())).decorated(FeatureDecorator.WATER_LAKE.configured(new ChanceDecoratorConfiguration(4)));
        LAVA_LAKE_COMPOSITE_FEATURE = Feature.LAKE.configured(new BlockStateConfiguration(Blocks.LAVA.defaultBlockState())).decorated(FeatureDecorator.LAVA_LAKE.configured(new ChanceDecoratorConfiguration(80)));
        STRUCTURE_FEATURES = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
            hashMap.put(StructureFeature.MINESHAFT, BiomeDefaultFeatures.MINESHAFT);
            hashMap.put(StructureFeature.VILLAGE, BiomeDefaultFeatures.VILLAGE_PLAINS);
            hashMap.put(StructureFeature.STRONGHOLD, BiomeDefaultFeatures.STRONGHOLD);
            hashMap.put(StructureFeature.SWAMP_HUT, BiomeDefaultFeatures.SWAMP_HUT);
            hashMap.put(StructureFeature.DESERT_PYRAMID, BiomeDefaultFeatures.DESERT_PYRAMID);
            hashMap.put(StructureFeature.JUNGLE_TEMPLE, BiomeDefaultFeatures.JUNGLE_TEMPLE);
            hashMap.put(StructureFeature.IGLOO, BiomeDefaultFeatures.IGLOO);
            hashMap.put(StructureFeature.OCEAN_RUIN, BiomeDefaultFeatures.OCEAN_RUIN_COLD);
            hashMap.put(StructureFeature.SHIPWRECK, BiomeDefaultFeatures.SHIPWRECK);
            hashMap.put(StructureFeature.OCEAN_MONUMENT, BiomeDefaultFeatures.OCEAN_MONUMENT);
            hashMap.put(StructureFeature.END_CITY, BiomeDefaultFeatures.END_CITY);
            hashMap.put(StructureFeature.WOODLAND_MANSION, BiomeDefaultFeatures.WOODLAND_MANSION);
            hashMap.put(StructureFeature.NETHER_BRIDGE, BiomeDefaultFeatures.NETHER_BRIDGE);
            hashMap.put(StructureFeature.PILLAGER_OUTPOST, BiomeDefaultFeatures.PILLAGER_OUTPOST);
            hashMap.put(StructureFeature.RUINED_PORTAL, BiomeDefaultFeatures.RUINED_PORTAL_STANDARD);
            hashMap.put(StructureFeature.BASTION_REMNANT, BiomeDefaultFeatures.BASTION_REMNANT);
        });
    }
}

