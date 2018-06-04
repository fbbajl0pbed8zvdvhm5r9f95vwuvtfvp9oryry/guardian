package net.minecraft.world.gen.chunk.settings;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.FlatWorldLayer;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LakeConfiguration;
import net.minecraft.world.gen.feature.decorator.DecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.LakeChanceDecoratorConfiguration;
import net.minecraft.world.gen.feature.decorator.NoneDecoratorConfiguration;
import net.minecraft.world.gen.structure.DesertTempleConfiguration;
import net.minecraft.world.gen.structure.EndCityConfiguration;
import net.minecraft.world.gen.structure.FortressConfiguration;
import net.minecraft.world.gen.structure.IglooConfiguration;
import net.minecraft.world.gen.structure.JungleTempleConfiguration;
import net.minecraft.world.gen.structure.MansionConfiguration;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentConfiguration;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.structure.StrongholdConfiguration;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillagePieces;
import net.minecraft.world.gen.structure.WitchHutConfiguration;

public class FlatChunkGeneratorSettings extends BaseChunkGeneratorSettings {
    public static final Map<String, ConfiguredFeature<?, ?>[]> STRUCTURES = Maps.newHashMap();
    public static final Map<ConfiguredFeature<?, ?>, GenerationStep.Decoration> STRUCTURES_GENERATION_STEP = Maps.newHashMap();
    public static final Map<ConfiguredFeature<?, ?>, Configuration> STRUCTURE_CONFIGURATIONS = Maps.newHashMap();
    private static final ConfiguredFeature<MineshaftConfiguration, NoneDecoratorConfiguration> MINESHAFT = Biome.configureFeature(
        Feature.MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<VillageConfiguration, NoneDecoratorConfiguration> VILLAGE = Biome.configureFeature(
        Feature.VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<StrongholdConfiguration, NoneDecoratorConfiguration> STRONGHOLD = Biome.configureFeature(
        Feature.STRONGHOLD, new StrongholdConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<WitchHutConfiguration, NoneDecoratorConfiguration> WITH_HUT = Biome.configureFeature(
        Feature.WITCH_HUT, new WitchHutConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<DesertTempleConfiguration, NoneDecoratorConfiguration> DESERT_TEMPLE = Biome.configureFeature(
        Feature.DESERT_TEMPLE, new DesertTempleConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<JungleTempleConfiguration, NoneDecoratorConfiguration> JUNGLE_TEMPLE = Biome.configureFeature(
        Feature.JUNGLE_TEMPLE, new JungleTempleConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<IglooConfiguration, NoneDecoratorConfiguration> IGLOO = Biome.configureFeature(
        Feature.IGLOO, new IglooConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<ShipwreckConfiguration, NoneDecoratorConfiguration> SHIPWRECK = Biome.configureFeature(
        Feature.SHIPWRECK, new ShipwreckConfiguration(false), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<OceanMonumentConfiguration, NoneDecoratorConfiguration> OCEAN_MONUMENT = Biome.configureFeature(
        Feature.OCEAN_MONUMENT, new OceanMonumentConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<LakeConfiguration, LakeChanceDecoratorConfiguration> WATER_LAKE = Biome.configureFeature(
        Feature.LAKE, new LakeConfiguration(Blocks.WATER), Biome.WATER_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(4)
    );
    private static final ConfiguredFeature<LakeConfiguration, LakeChanceDecoratorConfiguration> LAVA_LAKE = Biome.configureFeature(
        Feature.LAKE, new LakeConfiguration(Blocks.LAVA), Biome.LAVA_LAKE_DECORATOR, new LakeChanceDecoratorConfiguration(80)
    );
    private static final ConfiguredFeature<EndCityConfiguration, NoneDecoratorConfiguration> END_CITY = Biome.configureFeature(
        Feature.END_CITY, new EndCityConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<MansionConfiguration, NoneDecoratorConfiguration> MANSION = Biome.configureFeature(
        Feature.MANSION, new MansionConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<FortressConfiguration, NoneDecoratorConfiguration> FORTRESS = Biome.configureFeature(
        Feature.FORTRESS, new FortressConfiguration(), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private static final ConfiguredFeature<OceanRuinConfiguration, NoneDecoratorConfiguration> OCEAN_RUIN = Biome.configureFeature(
        Feature.OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.1F), Biome.NOPE_DECORATOR, DecoratorConfiguration.NONE
    );
    private final List<FlatWorldLayer> layers = Lists.newArrayList();
    private final Map<String, Map<String, String>> features = Maps.newHashMap();
    private int biome;
    private final BlockState[] blocks = new BlockState[256];
    private boolean voidPlatform;
    private int seaLevel;

    public int getBiome() {
        return this.biome;
    }

    public void setBiome(int i) {
        this.biome = i;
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
        stringBuilder.append(this.biome);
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

    private static FlatWorldLayer parseLayer(String string, int i) {
        String[] strings = string.split("\\*", 2);
        int j;
        if (strings.length == 2) {
            try {
                j = MathHelper.clamp(Integer.parseInt(strings[0]), 0, 256 - i);
            } catch (NumberFormatException numberFormatException) {
                return null;
            }
        } else {
            j = 1;
        }

        Block block = Block.byKey(strings[strings.length - 1]);
        if (block == null) {
            return null;
        }

        FlatWorldLayer flatWorldLayer = new FlatWorldLayer(j, block);
        flatWorldLayer.setY(i);
        return flatWorldLayer;
    }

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

    public static FlatChunkGeneratorSettings m_64506989(JsonElement jsonElement) {
        return of(
            jsonElement.getAsJsonObject().has("flat_world_options") ? jsonElement.getAsJsonObject().getAsJsonPrimitive("flat_world_options").getAsString() : ""
        );
    }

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
        int i = Biome.getId(Biomes.PLAINS);
        if (iterator.hasNext()) {
            i = MathHelper.parseInt(iterator.next(), i);
        }

        flatChunkGeneratorSettings.setBiome(i);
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

    private void addStructure(String string) {
        Map<String, String> map = Maps.newHashMap();
        this.features.put(string, map);
    }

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

    public static FlatChunkGeneratorSettings ofDefault() {
        FlatChunkGeneratorSettings flatChunkGeneratorSettings = ChunkGeneratorType.FLAT.createSettings();
        flatChunkGeneratorSettings.setBiome(Biome.getId(Biomes.PLAINS));
        flatChunkGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.BEDROCK));
        flatChunkGeneratorSettings.getLayers().add(new FlatWorldLayer(2, Blocks.DIRT));
        flatChunkGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.GRASS_BLOCK));
        flatChunkGeneratorSettings.processLayers();
        flatChunkGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
        return flatChunkGeneratorSettings;
    }

    public boolean hasVoidPlatform() {
        return this.voidPlatform;
    }

    public BlockState[] getBlocks() {
        return this.blocks;
    }

    static {
        STRUCTURES_GENERATION_STEP.put(MINESHAFT, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(VILLAGE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(STRONGHOLD, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(WITH_HUT, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(DESERT_TEMPLE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(JUNGLE_TEMPLE, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(IGLOO, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(SHIPWRECK, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(OCEAN_RUIN, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(WATER_LAKE, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        STRUCTURES_GENERATION_STEP.put(LAVA_LAKE, GenerationStep.Decoration.LOCAL_MODIFICATIONS);
        STRUCTURES_GENERATION_STEP.put(END_CITY, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(MANSION, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(FORTRESS, GenerationStep.Decoration.UNDERGROUND_STRUCTURES);
        STRUCTURES_GENERATION_STEP.put(OCEAN_MONUMENT, GenerationStep.Decoration.SURFACE_STRUCTURES);
        STRUCTURES.put("mineshaft", new ConfiguredFeature[]{MINESHAFT});
        STRUCTURES.put("village", new ConfiguredFeature[]{VILLAGE});
        STRUCTURES.put("stronghold", new ConfiguredFeature[]{STRONGHOLD});
        STRUCTURES.put("biome_1", new ConfiguredFeature[]{WITH_HUT, DESERT_TEMPLE, JUNGLE_TEMPLE, IGLOO, OCEAN_RUIN, SHIPWRECK});
        STRUCTURES.put("oceanmonument", new ConfiguredFeature[]{OCEAN_MONUMENT});
        STRUCTURES.put("lake", new ConfiguredFeature[]{WATER_LAKE});
        STRUCTURES.put("lava_lake", new ConfiguredFeature[]{LAVA_LAKE});
        STRUCTURES.put("endcity", new ConfiguredFeature[]{END_CITY});
        STRUCTURES.put("mansion", new ConfiguredFeature[]{MANSION});
        STRUCTURES.put("fortress", new ConfiguredFeature[]{FORTRESS});
        STRUCTURE_CONFIGURATIONS.put(MINESHAFT, new MineshaftConfiguration(0.004, MineshaftStructure.Variant.NORMAL));
        STRUCTURE_CONFIGURATIONS.put(VILLAGE, new VillageConfiguration(0, VillagePieces.Variant.OAK));
        STRUCTURE_CONFIGURATIONS.put(STRONGHOLD, new StrongholdConfiguration());
        STRUCTURE_CONFIGURATIONS.put(WITH_HUT, new WitchHutConfiguration());
        STRUCTURE_CONFIGURATIONS.put(DESERT_TEMPLE, new DesertTempleConfiguration());
        STRUCTURE_CONFIGURATIONS.put(JUNGLE_TEMPLE, new JungleTempleConfiguration());
        STRUCTURE_CONFIGURATIONS.put(IGLOO, new IglooConfiguration());
        STRUCTURE_CONFIGURATIONS.put(OCEAN_RUIN, new OceanRuinConfiguration(OceanRuinStructure.Type.COLD, 0.3F, 0.9F));
        STRUCTURE_CONFIGURATIONS.put(SHIPWRECK, new ShipwreckConfiguration(false));
        STRUCTURE_CONFIGURATIONS.put(OCEAN_MONUMENT, new OceanMonumentConfiguration());
        STRUCTURE_CONFIGURATIONS.put(END_CITY, new EndCityConfiguration());
        STRUCTURE_CONFIGURATIONS.put(MANSION, new MansionConfiguration());
        STRUCTURE_CONFIGURATIONS.put(FORTRESS, new FortressConfiguration());
    }
}

