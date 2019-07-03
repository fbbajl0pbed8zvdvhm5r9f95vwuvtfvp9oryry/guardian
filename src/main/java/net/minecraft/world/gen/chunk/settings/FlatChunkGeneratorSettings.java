package net.minecraft.world.gen.chunk.settings;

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
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_3146632;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.unmapped.C_8814697;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.FlatWorldLayer;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlatChunkGeneratorSettings extends BaseChunkGeneratorSettings {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final C_3152949<?> MINESHAFT = Biome.configureFeature(
        Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> VILLAGE = Biome.configureFeature(
        Feature.VILLAGE, new C_3146632("village/plains/town_centers", 6), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> STRONGHOLD = Biome.configureFeature(
        Feature.STRONGHOLD, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> WITH_HUT = Biome.configureFeature(
        Feature.WITCH_HUT, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> DESERT_TEMPLE = Biome.configureFeature(
        Feature.DESERT_TEMPLE, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> JUNGLE_TEMPLE = Biome.configureFeature(
        Feature.JUNGLE_TEMPLE, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> IGLOO = Biome.configureFeature(Feature.IGLOO, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE);
    private static final C_3152949<?> SHIPWRECK = Biome.configureFeature(
        Feature.SHIPWRECK, new ShipwreckConfiguration(false), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> OCEAN_MONUMENT = Biome.configureFeature(
        Feature.OCEAN_MONUMENT, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> WATER_LAKE = Biome.configureFeature(
        Feature.LAKE, new LakeConfiguration(Blocks.WATER.defaultState()), FeatureDecorator.f_8273670, new LakeChanceDecoratorConfiguration(4)
    );
    private static final C_3152949<?> LAVA_LAKE = Biome.configureFeature(
        Feature.LAKE, new LakeConfiguration(Blocks.LAVA.defaultState()), FeatureDecorator.f_9202305, new LakeChanceDecoratorConfiguration(80)
    );
    private static final C_3152949<?> END_CITY = Biome.configureFeature(
        Feature.END_CITY, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> MANSION = Biome.configureFeature(
        Feature.MANSION, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> FORTRESS = Biome.configureFeature(
        Feature.FORTRESS, Configuration.NONE, FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> OCEAN_RUIN = Biome.configureFeature(
        Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.1F), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    private static final C_3152949<?> f_5782989 = Biome.configureFeature(
        Feature.f_1389645, new C_8814697(0.004), FeatureDecorator.f_7270920, DecoratorConfiguration.NONE
    );
    public static final Map<C_3152949<?>, GenerationStep.Decoration> STRUCTURES_GENERATION_STEP = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(MINESHAFT, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        hashMap.put(VILLAGE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(STRONGHOLD, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        hashMap.put(WITH_HUT, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(DESERT_TEMPLE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(JUNGLE_TEMPLE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(IGLOO, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(SHIPWRECK, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(OCEAN_RUIN, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(WATER_LAKE, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        hashMap.put(LAVA_LAKE, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        hashMap.put(END_CITY, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(MANSION, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(FORTRESS, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        hashMap.put(OCEAN_MONUMENT, GenerationStep.Decoration.SURFACE_STRUCTURES);
        hashMap.put(f_5782989, GenerationStep.Decoration.SURFACE_STRUCTURES);
    });
    public static final Map<String, C_3152949<?>[]> STRUCTURES = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("mineshaft", new C_3152949[]{MINESHAFT});
        hashMap.put("village", new C_3152949[]{VILLAGE});
        hashMap.put("stronghold", new C_3152949[]{STRONGHOLD});
        hashMap.put("biome_1", new C_3152949[]{WITH_HUT, DESERT_TEMPLE, JUNGLE_TEMPLE, IGLOO, OCEAN_RUIN, SHIPWRECK});
        hashMap.put("oceanmonument", new C_3152949[]{OCEAN_MONUMENT});
        hashMap.put("lake", new C_3152949[]{WATER_LAKE});
        hashMap.put("lava_lake", new C_3152949[]{LAVA_LAKE});
        hashMap.put("endcity", new C_3152949[]{END_CITY});
        hashMap.put("mansion", new C_3152949[]{MANSION});
        hashMap.put("fortress", new C_3152949[]{FORTRESS});
        hashMap.put("pillager_outpost", new C_3152949[]{f_5782989});
    });
    public static final Map<C_3152949<?>, Configuration> STRUCTURE_CONFIGURATIONS = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        hashMap.put(VILLAGE, new C_3146632("village/plains/town_centers", 6));
        hashMap.put(STRONGHOLD, Configuration.NONE);
        hashMap.put(WITH_HUT, Configuration.NONE);
        hashMap.put(DESERT_TEMPLE, Configuration.NONE);
        hashMap.put(JUNGLE_TEMPLE, Configuration.NONE);
        hashMap.put(IGLOO, Configuration.NONE);
        hashMap.put(OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F));
        hashMap.put(SHIPWRECK, new ShipwreckConfiguration(false));
        hashMap.put(OCEAN_MONUMENT, Configuration.NONE);
        hashMap.put(END_CITY, Configuration.NONE);
        hashMap.put(MANSION, Configuration.NONE);
        hashMap.put(FORTRESS, Configuration.NONE);
        hashMap.put(f_5782989, new C_8814697(0.004));
    });
    private final List<FlatWorldLayer> layers = Lists.newArrayList();
    private final Map<String, Map<String, String>> features = Maps.newHashMap();
    private Biome biome;
    private final BlockState[] blocks = new BlockState[256];
    private boolean voidPlatform;
    private int seaLevel;

    @Nullable
    public static Block getBlock(String string) {
        try {
            Identifier identifier = new Identifier(string);
            return Registry.BLOCK.m_6375686(identifier).orElse(null);
        } catch (IllegalArgumentException illegalArgumentException) {
            LOGGER.warn("Invalid blockstate: {}", string, illegalArgumentException);
            return null;
        }
    }

    public Biome getBiome() {
        return this.biome;
    }

    public void setBiome(Biome biome) {
        this.biome = biome;
    }

    public Map<String, Map<String, String>> getFeatures() {
        return this.features;
    }

    public List<FlatWorldLayer> getLayers() {
        return this.layers;
    }

    public void processLayers() {
        int i = 0;

        for (FlatWorldLayer flatWorldLayer : this.layers) {
            flatWorldLayer.setY(i);
            i += flatWorldLayer.getSize();
        }

        this.seaLevel = 0;
        this.voidPlatform = true;
        i = 0;

        for (FlatWorldLayer flatWorldLayer2 : this.layers) {
            for (int k = flatWorldLayer2.getY(); k < flatWorldLayer2.getY() + flatWorldLayer2.getSize(); k++) {
                BlockState blockState = flatWorldLayer2.getBlockState();
                if (blockState.getBlock() != Blocks.AIR) {
                    this.voidPlatform = false;
                    this.blocks[k] = blockState;
                }
            }

            if (flatWorldLayer2.getBlockState().getBlock() == Blocks.AIR) {
                i += flatWorldLayer2.getSize();
            } else {
                this.seaLevel = this.seaLevel + flatWorldLayer2.getSize() + i;
                i = 0;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < this.layers.size(); i++) {
            if (i > 0) {
                stringBuilder.append(",");
            }

            stringBuilder.append(this.layers.get(i));
        }

        stringBuilder.append(";");
        stringBuilder.append(Registry.BIOME.getKey(this.biome));
        stringBuilder.append(";");
        if (!this.features.isEmpty()) {
            int j = 0;

            for (Entry<String, Map<String, String>> entry : this.features.entrySet()) {
                if (j++ > 0) {
                    stringBuilder.append(",");
                }

                stringBuilder.append(entry.getKey().toLowerCase(Locale.ROOT));
                Map<String, String> map = entry.getValue();
                if (!map.isEmpty()) {
                    stringBuilder.append("(");
                    int k = 0;

                    for (Entry<String, String> entry2 : map.entrySet()) {
                        if (k++ > 0) {
                            stringBuilder.append(" ");
                        }

                        stringBuilder.append(entry2.getKey());
                        stringBuilder.append("=");
                        stringBuilder.append(entry2.getValue());
                    }

                    stringBuilder.append(")");
                }
            }
        }

        return stringBuilder.toString();
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    private static FlatWorldLayer parseLayer(String string, int i) {
        String[] strings = string.split("\\*", 2);
        int j;
        if (strings.length == 2) {
            try {
                j = Math.max(Integer.parseInt(strings[0]), 0);
            } catch (NumberFormatException numberFormatException) {
                LOGGER.error("Error while parsing flat world string => {}", numberFormatException.getMessage());
                return null;
            }
        } else {
            j = 1;
        }

        int l = Math.min(i + j, 256);
        int m = l - i;

        Block block;
        try {
            block = getBlock(strings[strings.length - 1]);
        } catch (Exception exception) {
            LOGGER.error("Error while parsing flat world string => {}", exception.getMessage());
            return null;
        }

        if (block == null) {
            LOGGER.error("Error while parsing flat world string => Unknown block, {}", strings[strings.length - 1]);
            return null;
        } else {
            FlatWorldLayer flatWorldLayer = new FlatWorldLayer(m, block);
            flatWorldLayer.setY(i);
            return flatWorldLayer;
        }
    }

    @Environment(EnvType.CLIENT)
    private static List<FlatWorldLayer> getLayers(String string) {
        List<FlatWorldLayer> list = Lists.newArrayList();
        String[] strings = string.split(",");
        int i = 0;

        for (String string2 : strings) {
            FlatWorldLayer flatWorldLayer = parseLayer(string2, i);
            if (flatWorldLayer == null) {
                return Collections.emptyList();
            }

            list.add(flatWorldLayer);
            i += flatWorldLayer.getSize();
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public <T> Dynamic<T> m_2578461(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(
            this.layers
                .stream()
                .map(
                    flatWorldLayer -> dynamicOps.createMap(
                        ImmutableMap.of(
                            dynamicOps.createString("height"),
                            dynamicOps.createInt(flatWorldLayer.getSize()),
                            dynamicOps.createString("block"),
                            dynamicOps.createString(Registry.BLOCK.getKey(flatWorldLayer.getBlockState().getBlock()).toString())
                        )
                    )
                )
        );
        T object2 = dynamicOps.createMap(
            this.features
                .entrySet()
                .stream()
                .map(
                    entry -> Pair.of(
                        dynamicOps.createString(entry.getKey().toLowerCase(Locale.ROOT)),
                        dynamicOps.createMap(
                            entry.getValue()
                                .entrySet()
                                .stream()
                                .map(entryx -> Pair.of(dynamicOps.createString((String)entryx.getKey()), dynamicOps.createString((String)entryx.getValue())))
                                .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
                        )
                    )
                )
                .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
        );
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("layers"),
                    object,
                    dynamicOps.createString("biome"),
                    dynamicOps.createString(Registry.BIOME.getKey(this.biome).toString()),
                    dynamicOps.createString("structures"),
                    object2
                )
            )
        );
    }

    public static FlatChunkGeneratorSettings m_0132433(Dynamic<?> dynamic) {
        FlatChunkGeneratorSettings flatChunkGeneratorSettings = ChunkGeneratorType.FLAT.createSettings();
        List<Pair<Integer, Block>> list = dynamic.get("layers")
            .asList(dynamicx -> Pair.of(dynamicx.get("height").asInt(1), getBlock(dynamicx.get("block").asString(""))));
        if (list.stream().anyMatch(pair -> pair.getSecond() == null)) {
            return ofDefault();
        }

        List<FlatWorldLayer> list2 = list.stream().map(pair -> new FlatWorldLayer(pair.getFirst(), pair.getSecond())).collect(Collectors.toList());
        if (list2.isEmpty()) {
            return ofDefault();
        }

        flatChunkGeneratorSettings.getLayers().addAll(list2);
        flatChunkGeneratorSettings.processLayers();
        flatChunkGeneratorSettings.setBiome(Registry.BIOME.getOrDefault(new Identifier(dynamic.get("biome").asString(""))));
        dynamic.get("structures")
            .flatMap(Dynamic::getMapValues)
            .ifPresent(
                map -> map.keySet()
                    .forEach(dynamicx -> dynamicx.asString().map(string -> flatChunkGeneratorSettings.getFeatures().put(string, Maps.newHashMap())))
            );
        return flatChunkGeneratorSettings;
    }

    public static FlatChunkGeneratorSettings ofDefault() {
        FlatChunkGeneratorSettings flatChunkGeneratorSettings = ChunkGeneratorType.FLAT.createSettings();
        flatChunkGeneratorSettings.setBiome(Biomes.PLAINS);
        flatChunkGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.BEDROCK));
        flatChunkGeneratorSettings.getLayers().add(new FlatWorldLayer(2, Blocks.DIRT));
        flatChunkGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.GRASS_BLOCK));
        flatChunkGeneratorSettings.processLayers();
        flatChunkGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
        return flatChunkGeneratorSettings;
    }

    @Environment(EnvType.CLIENT)
    public static FlatChunkGeneratorSettings of(String string) {
        Iterator<String> iterator = Splitter.on(';').split(string).iterator();
        if (!iterator.hasNext()) {
            return ofDefault();
        }

        FlatChunkGeneratorSettings flatChunkGeneratorSettings = ChunkGeneratorType.FLAT.createSettings();
        List<FlatWorldLayer> list = getLayers(iterator.next());
        if (list.isEmpty()) {
            return ofDefault();
        }

        flatChunkGeneratorSettings.getLayers().addAll(list);
        flatChunkGeneratorSettings.processLayers();
        Biome biome = iterator.hasNext() ? Registry.BIOME.getOrDefault(new Identifier(iterator.next())) : null;
        flatChunkGeneratorSettings.setBiome(biome == null ? Biomes.PLAINS : biome);
        if (iterator.hasNext()) {
            String[] strings = iterator.next().toLowerCase(Locale.ROOT).split(",");

            for (String string2 : strings) {
                String[] strings2 = string2.split("\\(", 2);
                if (!strings2[0].isEmpty()) {
                    flatChunkGeneratorSettings.addStructure(strings2[0]);
                    if (strings2.length > 1 && strings2[1].endsWith(")") && strings2[1].length() > 1) {
                        String[] strings3 = strings2[1].substring(0, strings2[1].length() - 1).split(" ");

                        for (String string3 : strings3) {
                            String[] strings4 = string3.split("=", 2);
                            if (strings4.length == 2) {
                                flatChunkGeneratorSettings.addStructureOption(strings2[0], strings4[0], strings4[1]);
                            }
                        }
                    }
                }
            }
        } else {
            flatChunkGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
        }

        return flatChunkGeneratorSettings;
    }

    @Environment(EnvType.CLIENT)
    private void addStructure(String string) {
        Map<String, String> map = Maps.newHashMap();
        this.features.put(string, map);
    }

    @Environment(EnvType.CLIENT)
    private void addStructureOption(String string, String string2, String string3) {
        this.features.get(string).put(string2, string3);
        if ("village".equals(string) && "distance".equals(string2)) {
            this.villagesSpacing = MathHelper.parseInt(string3, this.villagesSpacing, 9);
        }

        if ("biome_1".equals(string) && "distance".equals(string2)) {
            this.templesSpacing = MathHelper.parseInt(string3, this.templesSpacing, 9);
        }

        if ("stronghold".equals(string)) {
            if ("distance".equals(string2)) {
                this.strongholdsDistance = MathHelper.parseInt(string3, this.strongholdsDistance, 1);
            } else if ("count".equals(string2)) {
                this.strongholdsCount = MathHelper.parseInt(string3, this.strongholdsCount, 1);
            } else if ("spread".equals(string2)) {
                this.strongholdsSpread = MathHelper.parseInt(string3, this.strongholdsSpread, 1);
            }
        }

        if ("oceanmonument".equals(string)) {
            if ("separation".equals(string2)) {
                this.monumentsSeparation = MathHelper.parseInt(string3, this.monumentsSeparation, 1);
            } else if ("spacing".equals(string2)) {
                this.monumentsSpacing = MathHelper.parseInt(string3, this.monumentsSpacing, 1);
            }
        }

        if ("endcity".equals(string) && "distance".equals(string2)) {
            this.endCitySpacing = MathHelper.parseInt(string3, this.endCitySpacing, 1);
        }

        if ("mansion".equals(string) && "distance".equals(string2)) {
            this.woodlandMansionSpacing = MathHelper.parseInt(string3, this.woodlandMansionSpacing, 1);
        }
    }

    public boolean hasVoidPlatform() {
        return this.voidPlatform;
    }

    public BlockState[] getBlocks() {
        return this.blocks;
    }

    public void m_7195432(int i) {
        this.blocks[i] = null;
    }
}

