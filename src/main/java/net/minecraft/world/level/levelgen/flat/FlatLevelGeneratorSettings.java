package net.minecraft.world.level.levelgen.flat;

import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGeneratorType;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.BastionPieces;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.MineshaftFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MineshaftConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MultiJigsawConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OceanRuinConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RuinedPortalConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ShipwreckConfiguration;
import net.minecraft.world.level.levelgen.placement.ChanceDecoratorConfiguration;
import net.minecraft.world.level.levelgen.placement.FeatureDecorator;
import net.minecraft.world.level.levelgen.structure.OceanRuinFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlatLevelGeneratorSettings extends ChunkGeneratorSettings {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> MINESHAFT_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> VILLAGE_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> STRONGHOLD_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> SWAMPHUT_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> DESERT_PYRAMID_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> JUNGLE_PYRAMID_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> IGLOO_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> SHIPWRECK_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> OCEAN_MONUMENT_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> ENDCITY_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> WOOLAND_MANSION_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> FORTRESS_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> RUINED_PORTAL_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> OCEAN_RUIN_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> PILLAGER_OUTPOST_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ? extends StructureFeature<?>> BASTION_REMNANT_COMMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ?> WATER_LAKE_COMPOSITE_FEATURE;
    private static final ConfiguredFeature<?, ?> LAVA_LAKE_COMPOSITE_FEATURE;
    public static final Map<ConfiguredFeature<?, ?>, GenerationStep.Decoration> STRUCTURE_FEATURES_STEP;
    public static final Map<String, ConfiguredFeature<?, ?>[]> STRUCTURE_FEATURES;
    public static final Map<ConfiguredFeature<?, ? extends StructureFeature<?>>, FeatureConfiguration> STRUCTURE_FEATURES_DEFAULT;
    private final List<FlatLayerInfo> layersInfo = Lists.newArrayList();
    private final Map<String, Map<String, String>> structuresOptions = Maps.newHashMap();
    private Biome biome;
    private final BlockState[] layers = new BlockState[256];
    private boolean voidGen;
    private int seaLevel;

    @Nullable
    public static Block byString(String string) {
        try {
            ResourceLocation resourceLocation = new ResourceLocation(string);
            return (Block)Registry.BLOCK.getOptional(resourceLocation).orElse((Object)null);
        } catch (IllegalArgumentException var2) {
            LOGGER.warn((String)"Invalid blockstate: {}", (Object)string, (Object)var2);
            return null;
        }
    }

    public Biome getBiome() {
        return this.biome;
    }

    public void setBiome(Biome biome) {
        this.biome = biome;
    }

    public Map<String, Map<String, String>> getStructuresOptions() {
        return this.structuresOptions;
    }

    public List<FlatLayerInfo> getLayersInfo() {
        return this.layersInfo;
    }

    public void updateLayers() {
        int j = 0;

        Iterator var2;
        FlatLayerInfo flatLayerInfo2;
        for(var2 = this.layersInfo.iterator(); var2.hasNext(); j += flatLayerInfo2.getHeight()) {
            flatLayerInfo2 = (FlatLayerInfo)var2.next();
            flatLayerInfo2.setStart(j);
        }

        this.seaLevel = 0;
        this.voidGen = true;
        j = 0;
        var2 = this.layersInfo.iterator();

        while(var2.hasNext()) {
            flatLayerInfo2 = (FlatLayerInfo)var2.next();

            for(int k = flatLayerInfo2.getStart(); k < flatLayerInfo2.getStart() + flatLayerInfo2.getHeight(); ++k) {
                BlockState blockState = flatLayerInfo2.getBlockState();
                if (!blockState.is(Blocks.AIR)) {
                    this.voidGen = false;
                    this.layers[k] = blockState;
                }
            }

            if (flatLayerInfo2.getBlockState().is(Blocks.AIR)) {
                j += flatLayerInfo2.getHeight();
            } else {
                this.seaLevel += flatLayerInfo2.getHeight() + j;
                j = 0;
            }
        }

    }

    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();

        int j;
        for(j = 0; j < this.layersInfo.size(); ++j) {
            if (j > 0) {
                stringBuilder.append(",");
            }

            stringBuilder.append(this.layersInfo.get(j));
        }

        stringBuilder.append(";");
        stringBuilder.append(Registry.BIOME.getKey(this.biome));
        stringBuilder.append(";");
        if (!this.structuresOptions.isEmpty()) {
            j = 0;
            Iterator var3 = this.structuresOptions.entrySet().iterator();

            while(true) {
                Map map;
                do {
                    if (!var3.hasNext()) {
                        return stringBuilder.toString();
                    }

                    Map.Entry<String, Map<String, String>> entry = (Map.Entry)var3.next();
                    if (j++ > 0) {
                        stringBuilder.append(",");
                    }

                    stringBuilder.append(((String)entry.getKey()).toLowerCase(Locale.ROOT));
                    map = (Map)entry.getValue();
                } while(map.isEmpty());

                stringBuilder.append("(");
                int k = 0;
                Iterator var7 = map.entrySet().iterator();

                while(var7.hasNext()) {
                    Map.Entry<String, String> entry2 = (Map.Entry)var7.next();
                    if (k++ > 0) {
                        stringBuilder.append(" ");
                    }

                    stringBuilder.append((String)entry2.getKey());
                    stringBuilder.append("=");
                    stringBuilder.append((String)entry2.getValue());
                }

                stringBuilder.append(")");
            }
        } else {
            return stringBuilder.toString();
        }
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    private static FlatLayerInfo getLayerInfoFromString(String string, int i) {
        String[] strings = string.split("\\*", 2);
        int k;
        if (strings.length == 2) {
            try {
                k = Math.max(Integer.parseInt(strings[0]), 0);
            } catch (NumberFormatException var9) {
                LOGGER.error((String)"Error while parsing flat world string => {}", (Object)var9.getMessage());
                return null;
            }
        } else {
            k = 1;
        }

        int l = Math.min(i + k, 256);
        int m = l - i;

        Block block2;
        try {
            block2 = byString(strings[strings.length - 1]);
        } catch (Exception var8) {
            LOGGER.error((String)"Error while parsing flat world string => {}", (Object)var8.getMessage());
            return null;
        }

        if (block2 == null) {
            LOGGER.error((String)"Error while parsing flat world string => Unknown block, {}", (Object)strings[strings.length - 1]);
            return null;
        } else {
            FlatLayerInfo flatLayerInfo = new FlatLayerInfo(m, block2);
            flatLayerInfo.setStart(i);
            return flatLayerInfo;
        }
    }

    @Environment(EnvType.CLIENT)
    private static List<FlatLayerInfo> getLayersInfoFromString(String string) {
        List<FlatLayerInfo> list = Lists.newArrayList();
        String[] strings = string.split(",");
        int i = 0;
        String[] var4 = strings;
        int var5 = strings.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            String string2 = var4[var6];
            FlatLayerInfo flatLayerInfo = getLayerInfoFromString(string2, i);
            if (flatLayerInfo == null) {
                return Collections.emptyList();
            }

            list.add(flatLayerInfo);
            i += flatLayerInfo.getHeight();
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public <T> Dynamic<T> toObject(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.layersInfo.stream().map((flatLayerInfo) -> {
            return dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("height"), dynamicOps.createInt(flatLayerInfo.getHeight()), dynamicOps.createString("block"), dynamicOps.createString(Registry.BLOCK.getKey(flatLayerInfo.getBlockState().getBlock()).toString())));
        }));
        T object2 = dynamicOps.createMap((Map)this.structuresOptions.entrySet().stream().map((entry) -> {
            return Pair.of(dynamicOps.createString(((String)entry.getKey()).toLowerCase(Locale.ROOT)), dynamicOps.createMap((Map)((Map)entry.getValue()).entrySet().stream().map((entryx) -> {
                return Pair.of(dynamicOps.createString((String)entryx.getKey()), dynamicOps.createString((String)entryx.getValue()));
            }).collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))));
        }).collect(Collectors.toMap(Pair::getFirst, Pair::getSecond)));
        return new Dynamic(dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("layers"), object, dynamicOps.createString("biome"), dynamicOps.createString(Registry.BIOME.getKey(this.biome).toString()), dynamicOps.createString("structures"), object2)));
    }

    public static FlatLevelGeneratorSettings fromObject(Dynamic<?> dynamic) {
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = (FlatLevelGeneratorSettings)ChunkGeneratorType.FLAT.createSettings();
        List<Pair<Integer, Block>> list = dynamic.get("layers").asList((dynamicx) -> {
            return Pair.of(dynamicx.get("height").asInt(1), byString(dynamicx.get("block").asString("")));
        });
        if (list.stream().anyMatch((pair) -> {
            return pair.getSecond() == null;
        })) {
            return getDefault();
        } else {
            List<FlatLayerInfo> list2 = (List)list.stream().map((pair) -> {
                return new FlatLayerInfo((Integer)pair.getFirst(), (Block)pair.getSecond());
            }).collect(Collectors.toList());
            if (list2.isEmpty()) {
                return getDefault();
            } else {
                flatLevelGeneratorSettings.getLayersInfo().addAll(list2);
                flatLevelGeneratorSettings.updateLayers();
                flatLevelGeneratorSettings.setBiome((Biome)Registry.BIOME.get(new ResourceLocation(dynamic.get("biome").asString(""))));
                dynamic.get("structures").flatMap(Dynamic::getMapValues).ifPresent((map) -> {
                    map.keySet().forEach((dynamic) -> {
                        dynamic.asString().map((string) -> {
                            return (Map)flatLevelGeneratorSettings.getStructuresOptions().put(string, Maps.newHashMap());
                        });
                    });
                });
                return flatLevelGeneratorSettings;
            }
        }
    }

    public static FlatLevelGeneratorSettings getDefault() {
        FlatLevelGeneratorSettings flatLevelGeneratorSettings = (FlatLevelGeneratorSettings)ChunkGeneratorType.FLAT.createSettings();
        flatLevelGeneratorSettings.setBiome(Biomes.PLAINS);
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
        flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
        flatLevelGeneratorSettings.updateLayers();
        flatLevelGeneratorSettings.getStructuresOptions().put("village", Maps.newHashMap());
        return flatLevelGeneratorSettings;
    }

    @Environment(EnvType.CLIENT)
    public static FlatLevelGeneratorSettings fromString(String string) {
        Iterator<String> iterator = Splitter.on(';').split(string).iterator();
        if (!iterator.hasNext()) {
            return getDefault();
        } else {
            FlatLevelGeneratorSettings flatLevelGeneratorSettings = (FlatLevelGeneratorSettings)ChunkGeneratorType.FLAT.createSettings();
            List<FlatLayerInfo> list = getLayersInfoFromString((String)iterator.next());
            if (list.isEmpty()) {
                return getDefault();
            } else {
                flatLevelGeneratorSettings.getLayersInfo().addAll(list);
                flatLevelGeneratorSettings.updateLayers();
                Biome biome = Biomes.PLAINS;
                if (iterator.hasNext()) {
                    try {
                        ResourceLocation resourceLocation = new ResourceLocation((String)iterator.next());
                        biome = (Biome)Registry.BIOME.getOptional(resourceLocation).orElseThrow(() -> {
                            return new IllegalArgumentException("Invalid Biome: " + resourceLocation);
                        });
                    } catch (Exception var17) {
                        LOGGER.error((String)"Error while parsing flat world string => {}", (Object)var17.getMessage());
                    }
                }

                flatLevelGeneratorSettings.setBiome(biome);
                if (iterator.hasNext()) {
                    String[] strings = ((String)iterator.next()).toLowerCase(Locale.ROOT).split(",");
                    String[] var6 = strings;
                    int var7 = strings.length;

                    for(int var8 = 0; var8 < var7; ++var8) {
                        String string2 = var6[var8];
                        String[] strings2 = string2.split("\\(", 2);
                        if (!strings2[0].isEmpty()) {
                            flatLevelGeneratorSettings.addStructure(strings2[0]);
                            if (strings2.length > 1 && strings2[1].endsWith(")") && strings2[1].length() > 1) {
                                String[] strings3 = strings2[1].substring(0, strings2[1].length() - 1).split(" ");
                                String[] var12 = strings3;
                                int var13 = strings3.length;

                                for(int var14 = 0; var14 < var13; ++var14) {
                                    String string3 = var12[var14];
                                    String[] strings4 = string3.split("=", 2);
                                    if (strings4.length == 2) {
                                        flatLevelGeneratorSettings.addStructureOption(strings2[0], strings4[0], strings4[1]);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    flatLevelGeneratorSettings.getStructuresOptions().put("village", Maps.newHashMap());
                }

                return flatLevelGeneratorSettings;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    private void addStructure(String string) {
        Map<String, String> map = Maps.newHashMap();
        this.structuresOptions.put(string, map);
    }

    @Environment(EnvType.CLIENT)
    private void addStructureOption(String string, String string2, String string3) {
        ((Map)this.structuresOptions.get(string)).put(string2, string3);
        if ("village".equals(string) && "distance".equals(string2)) {
            this.villagesSpacing = Mth.getInt(string3, this.villagesSpacing, 9);
        }

        if ("biome_1".equals(string) && "distance".equals(string2)) {
            this.templesSpacing = Mth.getInt(string3, this.templesSpacing, 9);
        }

        if ("stronghold".equals(string)) {
            if ("distance".equals(string2)) {
                this.strongholdsDistance = Mth.getInt(string3, this.strongholdsDistance, 1);
            } else if ("count".equals(string2)) {
                this.strongholdsCount = Mth.getInt(string3, this.strongholdsCount, 1);
            } else if ("spread".equals(string2)) {
                this.strongholdsSpread = Mth.getInt(string3, this.strongholdsSpread, 1);
            }
        }

        if ("oceanmonument".equals(string)) {
            if ("separation".equals(string2)) {
                this.monumentsSeparation = Mth.getInt(string3, this.monumentsSeparation, 1);
            } else if ("spacing".equals(string2)) {
                this.monumentsSpacing = Mth.getInt(string3, this.monumentsSpacing, 1);
            }
        }

        if ("endcity".equals(string) && "distance".equals(string2)) {
            this.endCitySpacing = Mth.getInt(string3, this.endCitySpacing, 1);
        }

        if ("mansion".equals(string) && "distance".equals(string2)) {
            this.woodlandMansionSpacing = Mth.getInt(string3, this.woodlandMansionSpacing, 1);
        }

    }

    public boolean isVoidGen() {
        return this.voidGen;
    }

    public BlockState[] getLayers() {
        return this.layers;
    }

    public void deleteLayer(int i) {
        this.layers[i] = null;
    }

    static {
        MINESHAFT_COMPOSITE_FEATURE = Feature.MINESHAFT.configured(new MineshaftConfiguration(0.004, MineshaftFeature.Type.NORMAL));
        VILLAGE_COMPOSITE_FEATURE = Feature.VILLAGE.configured(new JigsawConfiguration("village/plains/town_centers", 6));
        STRONGHOLD_COMPOSITE_FEATURE = Feature.STRONGHOLD.configured(FeatureConfiguration.NONE);
        SWAMPHUT_COMPOSITE_FEATURE = Feature.SWAMP_HUT.configured(FeatureConfiguration.NONE);
        DESERT_PYRAMID_COMPOSITE_FEATURE = Feature.DESERT_PYRAMID.configured(FeatureConfiguration.NONE);
        JUNGLE_PYRAMID_COMPOSITE_FEATURE = Feature.JUNGLE_TEMPLE.configured(FeatureConfiguration.NONE);
        IGLOO_COMPOSITE_FEATURE = Feature.IGLOO.configured(FeatureConfiguration.NONE);
        SHIPWRECK_COMPOSITE_FEATURE = Feature.SHIPWRECK.configured(new ShipwreckConfiguration(false));
        OCEAN_MONUMENT_COMPOSITE_FEATURE = Feature.OCEAN_MONUMENT.configured(FeatureConfiguration.NONE);
        ENDCITY_COMPOSITE_FEATURE = Feature.END_CITY.configured(FeatureConfiguration.NONE);
        WOOLAND_MANSION_COMPOSITE_FEATURE = Feature.WOODLAND_MANSION.configured(FeatureConfiguration.NONE);
        FORTRESS_COMPOSITE_FEATURE = Feature.NETHER_BRIDGE.configured(FeatureConfiguration.NONE);
        RUINED_PORTAL_COMPOSITE_FEATURE = Feature.RUINED_PORTAL.configured(new RuinedPortalConfiguration());
        OCEAN_RUIN_COMPOSITE_FEATURE = Feature.OCEAN_RUIN.configured(new OceanRuinConfiguration(OceanRuinFeature.Type.COLD, 0.3F, 0.1F));
        PILLAGER_OUTPOST_COMPOSITE_FEATURE = Feature.PILLAGER_OUTPOST.configured(FeatureConfiguration.NONE);
        BASTION_REMNANT_COMMPOSITE_FEATURE = Feature.BASTION_REMNANT.configured(new MultiJigsawConfiguration(BastionPieces.POOLS));
        WATER_LAKE_COMPOSITE_FEATURE = Feature.LAKE.configured(new BlockStateConfiguration(Blocks.WATER.defaultBlockState())).decorated(FeatureDecorator.WATER_LAKE.configured(new ChanceDecoratorConfiguration(4)));
        LAVA_LAKE_COMPOSITE_FEATURE = Feature.LAKE.configured(new BlockStateConfiguration(Blocks.LAVA.defaultBlockState())).decorated(FeatureDecorator.LAVA_LAKE.configured(new ChanceDecoratorConfiguration(80)));
        STRUCTURE_FEATURES_STEP = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
            hashMap.put(MINESHAFT_COMPOSITE_FEATURE, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            hashMap.put(VILLAGE_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(STRONGHOLD_COMPOSITE_FEATURE, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            hashMap.put(SWAMPHUT_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(DESERT_PYRAMID_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(JUNGLE_PYRAMID_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(IGLOO_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(RUINED_PORTAL_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(SHIPWRECK_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(OCEAN_RUIN_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(WATER_LAKE_COMPOSITE_FEATURE, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
            hashMap.put(LAVA_LAKE_COMPOSITE_FEATURE, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
            hashMap.put(ENDCITY_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(WOOLAND_MANSION_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(FORTRESS_COMPOSITE_FEATURE, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
            hashMap.put(OCEAN_MONUMENT_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(PILLAGER_OUTPOST_COMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
            hashMap.put(BASTION_REMNANT_COMMPOSITE_FEATURE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        });
        STRUCTURE_FEATURES = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
            hashMap.put("mineshaft", new ConfiguredFeature[]{MINESHAFT_COMPOSITE_FEATURE});
            hashMap.put("village", new ConfiguredFeature[]{VILLAGE_COMPOSITE_FEATURE});
            hashMap.put("stronghold", new ConfiguredFeature[]{STRONGHOLD_COMPOSITE_FEATURE});
            hashMap.put("biome_1", new ConfiguredFeature[]{SWAMPHUT_COMPOSITE_FEATURE, DESERT_PYRAMID_COMPOSITE_FEATURE, JUNGLE_PYRAMID_COMPOSITE_FEATURE, IGLOO_COMPOSITE_FEATURE, OCEAN_RUIN_COMPOSITE_FEATURE, SHIPWRECK_COMPOSITE_FEATURE});
            hashMap.put("oceanmonument", new ConfiguredFeature[]{OCEAN_MONUMENT_COMPOSITE_FEATURE});
            hashMap.put("lake", new ConfiguredFeature[]{WATER_LAKE_COMPOSITE_FEATURE});
            hashMap.put("lava_lake", new ConfiguredFeature[]{LAVA_LAKE_COMPOSITE_FEATURE});
            hashMap.put("endcity", new ConfiguredFeature[]{ENDCITY_COMPOSITE_FEATURE});
            hashMap.put("mansion", new ConfiguredFeature[]{WOOLAND_MANSION_COMPOSITE_FEATURE});
            hashMap.put("fortress", new ConfiguredFeature[]{FORTRESS_COMPOSITE_FEATURE});
            hashMap.put("pillager_outpost", new ConfiguredFeature[]{PILLAGER_OUTPOST_COMPOSITE_FEATURE});
            hashMap.put("ruined_portal", new ConfiguredFeature[]{RUINED_PORTAL_COMPOSITE_FEATURE});
            hashMap.put("bastion_remnant", new ConfiguredFeature[]{BASTION_REMNANT_COMMPOSITE_FEATURE});
        });
        STRUCTURE_FEATURES_DEFAULT = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
            hashMap.put(MINESHAFT_COMPOSITE_FEATURE, new MineshaftConfiguration(0.004, MineshaftFeature.Type.NORMAL));
            hashMap.put(VILLAGE_COMPOSITE_FEATURE, new JigsawConfiguration("village/plains/town_centers", 6));
            hashMap.put(STRONGHOLD_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(SWAMPHUT_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(DESERT_PYRAMID_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(JUNGLE_PYRAMID_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(IGLOO_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(OCEAN_RUIN_COMPOSITE_FEATURE, new OceanRuinConfiguration(OceanRuinFeature.Type.COLD, 0.3F, 0.9F));
            hashMap.put(SHIPWRECK_COMPOSITE_FEATURE, new ShipwreckConfiguration(false));
            hashMap.put(OCEAN_MONUMENT_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(ENDCITY_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(WOOLAND_MANSION_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(FORTRESS_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(PILLAGER_OUTPOST_COMPOSITE_FEATURE, FeatureConfiguration.NONE);
            hashMap.put(BASTION_REMNANT_COMMPOSITE_FEATURE, new MultiJigsawConfiguration(BastionPieces.POOLS));
        });
    }
}

