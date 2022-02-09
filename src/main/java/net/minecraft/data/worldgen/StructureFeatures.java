package net.minecraft.data.worldgen;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.MineshaftFeature;
import net.minecraft.world.level.levelgen.feature.RuinedPortalFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MineshaftConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OceanRuinConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RangeConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RuinedPortalConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ShipwreckConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.structure.OceanRuinFeature;

public class StructureFeatures {
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> PILLAGER_OUTPOST;
    private static final Holder<ConfiguredStructureFeature<MineshaftConfiguration, ?>> MINESHAFT;
    private static final Holder<ConfiguredStructureFeature<MineshaftConfiguration, ?>> MINESHAFT_MESA;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> WOODLAND_MANSION;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> JUNGLE_TEMPLE;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> DESERT_PYRAMID;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> IGLOO;
    private static final Holder<ConfiguredStructureFeature<ShipwreckConfiguration, ?>> SHIPWRECK;
    private static final Holder<ConfiguredStructureFeature<ShipwreckConfiguration, ?>> SHIPWRECK_BEACHED;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> SWAMP_HUT;
    public static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> STRONGHOLD;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> OCEAN_MONUMENT;
    private static final Holder<ConfiguredStructureFeature<OceanRuinConfiguration, ?>> OCEAN_RUIN_COLD;
    private static final Holder<ConfiguredStructureFeature<OceanRuinConfiguration, ?>> OCEAN_RUIN_WARM;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> NETHER_BRIDGE;
    private static final Holder<ConfiguredStructureFeature<RangeConfiguration, ?>> NETHER_FOSSIL;
    private static final Holder<ConfiguredStructureFeature<NoneFeatureConfiguration, ?>> END_CITY;
    private static final Holder<ConfiguredStructureFeature<ProbabilityFeatureConfiguration, ?>> BURIED_TREASURE;
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> BASTION_REMNANT;
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> VILLAGE_PLAINS;
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> VILLAGE_DESERT;
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> VILLAGE_SAVANNA;
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> VILLAGE_SNOWY;
    private static final Holder<ConfiguredStructureFeature<JigsawConfiguration, ?>> VILLAGE_TAIGA;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_STANDARD;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_DESERT;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_JUNGLE;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_SWAMP;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_MOUNTAIN;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_OCEAN;
    private static final Holder<ConfiguredStructureFeature<RuinedPortalConfiguration, ?>> RUINED_PORTAL_NETHER;

    public static Holder<? extends ConfiguredStructureFeature<?, ?>> bootstrap() {
        return MINESHAFT;
    }

    private static <FC extends FeatureConfiguration, F extends StructureFeature<FC>> Holder<ConfiguredStructureFeature<FC, ?>> register(String string, ConfiguredStructureFeature<FC, F> configuredStructureFeature) {
        return BuiltinRegistries.registerExact(BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE, string, configuredStructureFeature);
    }

    private static void register(StructureConfigConsumer structureConfigConsumer, Holder<? extends ConfiguredStructureFeature<?, ?>> holder, Set<ResourceKey<Biome>> set) {
        set.forEach((resourceKey) -> {
            register(structureConfigConsumer, holder, resourceKey);
        });
    }

    private static void register(StructureConfigConsumer structureConfigConsumer, Holder<? extends ConfiguredStructureFeature<?, ?>> holder, ResourceKey<Biome> resourceKey) {
        Holder<ConfiguredStructureFeature<?, ?>> holder2 = Holder.hackyErase(holder);
        structureConfigConsumer.accept(((ConfiguredStructureFeature)holder2.value()).feature, (ResourceKey)holder2.unwrapKey().orElseThrow(), resourceKey);
    }

    public static void registerStructures(StructureConfigConsumer structureConfigConsumer) {
        Set<ResourceKey<Biome>> set = ImmutableSet.builder().add((Object)Biomes.DEEP_FROZEN_OCEAN).add((Object)Biomes.DEEP_COLD_OCEAN).add((Object)Biomes.DEEP_OCEAN).add((Object)Biomes.DEEP_LUKEWARM_OCEAN).build();
        Set<ResourceKey<Biome>> set2 = ImmutableSet.builder().add((Object)Biomes.FROZEN_OCEAN).add((Object)Biomes.OCEAN).add((Object)Biomes.COLD_OCEAN).add((Object)Biomes.LUKEWARM_OCEAN).add((Object)Biomes.WARM_OCEAN).addAll((Iterable)set).build();
        Set<ResourceKey<Biome>> set3 = ImmutableSet.builder().add((Object)Biomes.BEACH).add((Object)Biomes.SNOWY_BEACH).build();
        Set<ResourceKey<Biome>> set4 = ImmutableSet.builder().add((Object)Biomes.RIVER).add((Object)Biomes.FROZEN_RIVER).build();
        Set<ResourceKey<Biome>> set5 = ImmutableSet.builder().add((Object)Biomes.MEADOW).add((Object)Biomes.FROZEN_PEAKS).add((Object)Biomes.JAGGED_PEAKS).add((Object)Biomes.STONY_PEAKS).add((Object)Biomes.SNOWY_SLOPES).build();
        Set<ResourceKey<Biome>> set6 = ImmutableSet.builder().add((Object)Biomes.BADLANDS).add((Object)Biomes.ERODED_BADLANDS).add((Object)Biomes.WOODED_BADLANDS).build();
        Set<ResourceKey<Biome>> set7 = ImmutableSet.builder().add((Object)Biomes.WINDSWEPT_HILLS).add((Object)Biomes.WINDSWEPT_FOREST).add((Object)Biomes.WINDSWEPT_GRAVELLY_HILLS).build();
        Set<ResourceKey<Biome>> set8 = ImmutableSet.builder().add((Object)Biomes.TAIGA).add((Object)Biomes.SNOWY_TAIGA).add((Object)Biomes.OLD_GROWTH_PINE_TAIGA).add((Object)Biomes.OLD_GROWTH_SPRUCE_TAIGA).build();
        Set<ResourceKey<Biome>> set9 = ImmutableSet.builder().add((Object)Biomes.BAMBOO_JUNGLE).add((Object)Biomes.JUNGLE).add((Object)Biomes.SPARSE_JUNGLE).build();
        Set<ResourceKey<Biome>> set10 = ImmutableSet.builder().add((Object)Biomes.FOREST).add((Object)Biomes.FLOWER_FOREST).add((Object)Biomes.BIRCH_FOREST).add((Object)Biomes.OLD_GROWTH_BIRCH_FOREST).add((Object)Biomes.DARK_FOREST).add((Object)Biomes.GROVE).build();
        Set<ResourceKey<Biome>> set11 = ImmutableSet.builder().add((Object)Biomes.NETHER_WASTES).add((Object)Biomes.BASALT_DELTAS).add((Object)Biomes.SOUL_SAND_VALLEY).add((Object)Biomes.CRIMSON_FOREST).add((Object)Biomes.WARPED_FOREST).build();
        Set<ResourceKey<Biome>> set12 = ImmutableSet.builder().add((Object)Biomes.THE_VOID).add((Object)Biomes.PLAINS).add((Object)Biomes.SUNFLOWER_PLAINS).add((Object)Biomes.SNOWY_PLAINS).add((Object)Biomes.ICE_SPIKES).add((Object)Biomes.DESERT).add((Object)Biomes.FOREST).add((Object)Biomes.FLOWER_FOREST).add((Object)Biomes.BIRCH_FOREST).add((Object)Biomes.DARK_FOREST).add((Object)Biomes.OLD_GROWTH_BIRCH_FOREST).add((Object)Biomes.OLD_GROWTH_PINE_TAIGA).add((Object)Biomes.OLD_GROWTH_SPRUCE_TAIGA).add((Object)Biomes.TAIGA).add((Object)Biomes.SNOWY_TAIGA).add((Object)Biomes.SAVANNA).add((Object)Biomes.SAVANNA_PLATEAU).add((Object)Biomes.WINDSWEPT_HILLS).add((Object)Biomes.WINDSWEPT_GRAVELLY_HILLS).add((Object)Biomes.WINDSWEPT_FOREST).add((Object)Biomes.WINDSWEPT_SAVANNA).add((Object)Biomes.JUNGLE).add((Object)Biomes.SPARSE_JUNGLE).add((Object)Biomes.BAMBOO_JUNGLE).add((Object)Biomes.BADLANDS).add((Object)Biomes.ERODED_BADLANDS).add((Object)Biomes.WOODED_BADLANDS).add((Object)Biomes.MEADOW).add((Object)Biomes.GROVE).add((Object)Biomes.SNOWY_SLOPES).add((Object)Biomes.FROZEN_PEAKS).add((Object)Biomes.JAGGED_PEAKS).add((Object)Biomes.STONY_PEAKS).add((Object)Biomes.MUSHROOM_FIELDS).add((Object)Biomes.DRIPSTONE_CAVES).add((Object)Biomes.LUSH_CAVES).build();
        register(structureConfigConsumer, BURIED_TREASURE, (Set)set3);
        register(structureConfigConsumer, DESERT_PYRAMID, Biomes.DESERT);
        register(structureConfigConsumer, IGLOO, Biomes.SNOWY_TAIGA);
        register(structureConfigConsumer, IGLOO, Biomes.SNOWY_PLAINS);
        register(structureConfigConsumer, IGLOO, Biomes.SNOWY_SLOPES);
        register(structureConfigConsumer, JUNGLE_TEMPLE, Biomes.BAMBOO_JUNGLE);
        register(structureConfigConsumer, JUNGLE_TEMPLE, Biomes.JUNGLE);
        register(structureConfigConsumer, MINESHAFT, (Set)set2);
        register(structureConfigConsumer, MINESHAFT, (Set)set4);
        register(structureConfigConsumer, MINESHAFT, (Set)set3);
        register(structureConfigConsumer, MINESHAFT, Biomes.STONY_SHORE);
        register(structureConfigConsumer, MINESHAFT, (Set)set5);
        register(structureConfigConsumer, MINESHAFT, (Set)set7);
        register(structureConfigConsumer, MINESHAFT, (Set)set8);
        register(structureConfigConsumer, MINESHAFT, (Set)set9);
        register(structureConfigConsumer, MINESHAFT, (Set)set10);
        register(structureConfigConsumer, MINESHAFT, Biomes.MUSHROOM_FIELDS);
        register(structureConfigConsumer, MINESHAFT, Biomes.ICE_SPIKES);
        register(structureConfigConsumer, MINESHAFT, Biomes.WINDSWEPT_SAVANNA);
        register(structureConfigConsumer, MINESHAFT, Biomes.DESERT);
        register(structureConfigConsumer, MINESHAFT, Biomes.SAVANNA);
        register(structureConfigConsumer, MINESHAFT, Biomes.SNOWY_PLAINS);
        register(structureConfigConsumer, MINESHAFT, Biomes.PLAINS);
        register(structureConfigConsumer, MINESHAFT, Biomes.SUNFLOWER_PLAINS);
        register(structureConfigConsumer, MINESHAFT, Biomes.SWAMP);
        register(structureConfigConsumer, MINESHAFT, Biomes.SAVANNA_PLATEAU);
        register(structureConfigConsumer, MINESHAFT, Biomes.DRIPSTONE_CAVES);
        register(structureConfigConsumer, MINESHAFT, Biomes.LUSH_CAVES);
        register(structureConfigConsumer, MINESHAFT_MESA, (Set)set6);
        register(structureConfigConsumer, OCEAN_MONUMENT, (Set)set);
        register(structureConfigConsumer, OCEAN_RUIN_COLD, Biomes.FROZEN_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_COLD, Biomes.COLD_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_COLD, Biomes.OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_COLD, Biomes.DEEP_FROZEN_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_COLD, Biomes.DEEP_COLD_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_COLD, Biomes.DEEP_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_WARM, Biomes.LUKEWARM_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_WARM, Biomes.WARM_OCEAN);
        register(structureConfigConsumer, OCEAN_RUIN_WARM, Biomes.DEEP_LUKEWARM_OCEAN);
        register(structureConfigConsumer, PILLAGER_OUTPOST, Biomes.DESERT);
        register(structureConfigConsumer, PILLAGER_OUTPOST, Biomes.PLAINS);
        register(structureConfigConsumer, PILLAGER_OUTPOST, Biomes.SAVANNA);
        register(structureConfigConsumer, PILLAGER_OUTPOST, Biomes.SNOWY_PLAINS);
        register(structureConfigConsumer, PILLAGER_OUTPOST, Biomes.TAIGA);
        register(structureConfigConsumer, PILLAGER_OUTPOST, (Set)set5);
        register(structureConfigConsumer, PILLAGER_OUTPOST, Biomes.GROVE);
        register(structureConfigConsumer, RUINED_PORTAL_DESERT, Biomes.DESERT);
        register(structureConfigConsumer, RUINED_PORTAL_JUNGLE, (Set)set9);
        register(structureConfigConsumer, RUINED_PORTAL_OCEAN, (Set)set2);
        register(structureConfigConsumer, RUINED_PORTAL_SWAMP, Biomes.SWAMP);
        register(structureConfigConsumer, RUINED_PORTAL_MOUNTAIN, (Set)set6);
        register(structureConfigConsumer, RUINED_PORTAL_MOUNTAIN, (Set)set7);
        register(structureConfigConsumer, RUINED_PORTAL_MOUNTAIN, Biomes.SAVANNA_PLATEAU);
        register(structureConfigConsumer, RUINED_PORTAL_MOUNTAIN, Biomes.WINDSWEPT_SAVANNA);
        register(structureConfigConsumer, RUINED_PORTAL_MOUNTAIN, Biomes.STONY_SHORE);
        register(structureConfigConsumer, RUINED_PORTAL_MOUNTAIN, (Set)set5);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.MUSHROOM_FIELDS);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.ICE_SPIKES);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, (Set)set3);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, (Set)set4);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, (Set)set8);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, (Set)set10);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.DRIPSTONE_CAVES);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.LUSH_CAVES);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.SAVANNA);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.SNOWY_PLAINS);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.PLAINS);
        register(structureConfigConsumer, RUINED_PORTAL_STANDARD, Biomes.SUNFLOWER_PLAINS);
        register(structureConfigConsumer, SHIPWRECK_BEACHED, (Set)set3);
        register(structureConfigConsumer, SHIPWRECK, (Set)set2);
        register(structureConfigConsumer, SWAMP_HUT, Biomes.SWAMP);
        register(structureConfigConsumer, VILLAGE_DESERT, Biomes.DESERT);
        register(structureConfigConsumer, VILLAGE_PLAINS, Biomes.PLAINS);
        register(structureConfigConsumer, VILLAGE_PLAINS, Biomes.MEADOW);
        register(structureConfigConsumer, VILLAGE_SAVANNA, Biomes.SAVANNA);
        register(structureConfigConsumer, VILLAGE_SNOWY, Biomes.SNOWY_PLAINS);
        register(structureConfigConsumer, VILLAGE_TAIGA, Biomes.TAIGA);
        register(structureConfigConsumer, WOODLAND_MANSION, Biomes.DARK_FOREST);
        register(structureConfigConsumer, STRONGHOLD, (Set)set12);
        register(structureConfigConsumer, NETHER_BRIDGE, (Set)set11);
        register(structureConfigConsumer, NETHER_FOSSIL, Biomes.SOUL_SAND_VALLEY);
        register(structureConfigConsumer, BASTION_REMNANT, Biomes.CRIMSON_FOREST);
        register(structureConfigConsumer, BASTION_REMNANT, Biomes.NETHER_WASTES);
        register(structureConfigConsumer, BASTION_REMNANT, Biomes.SOUL_SAND_VALLEY);
        register(structureConfigConsumer, BASTION_REMNANT, Biomes.WARPED_FOREST);
        register(structureConfigConsumer, RUINED_PORTAL_NETHER, (Set)set11);
        register(structureConfigConsumer, END_CITY, Biomes.END_HIGHLANDS);
        register(structureConfigConsumer, END_CITY, Biomes.END_MIDLANDS);
    }

    static {
        PILLAGER_OUTPOST = register("pillager_outpost", StructureFeature.PILLAGER_OUTPOST.configured(new JigsawConfiguration(PillagerOutpostPools.START, 7)));
        MINESHAFT = register("mineshaft", StructureFeature.MINESHAFT.configured(new MineshaftConfiguration(0.004F, MineshaftFeature.Type.NORMAL)));
        MINESHAFT_MESA = register("mineshaft_mesa", StructureFeature.MINESHAFT.configured(new MineshaftConfiguration(0.004F, MineshaftFeature.Type.MESA)));
        WOODLAND_MANSION = register("mansion", StructureFeature.WOODLAND_MANSION.configured(NoneFeatureConfiguration.INSTANCE));
        JUNGLE_TEMPLE = register("jungle_pyramid", StructureFeature.JUNGLE_TEMPLE.configured(NoneFeatureConfiguration.INSTANCE));
        DESERT_PYRAMID = register("desert_pyramid", StructureFeature.DESERT_PYRAMID.configured(NoneFeatureConfiguration.INSTANCE));
        IGLOO = register("igloo", StructureFeature.IGLOO.configured(NoneFeatureConfiguration.INSTANCE));
        SHIPWRECK = register("shipwreck", StructureFeature.SHIPWRECK.configured(new ShipwreckConfiguration(false)));
        SHIPWRECK_BEACHED = register("shipwreck_beached", StructureFeature.SHIPWRECK.configured(new ShipwreckConfiguration(true)));
        SWAMP_HUT = register("swamp_hut", StructureFeature.SWAMP_HUT.configured(NoneFeatureConfiguration.INSTANCE));
        STRONGHOLD = register("stronghold", StructureFeature.STRONGHOLD.configured(NoneFeatureConfiguration.INSTANCE));
        OCEAN_MONUMENT = register("monument", StructureFeature.OCEAN_MONUMENT.configured(NoneFeatureConfiguration.INSTANCE));
        OCEAN_RUIN_COLD = register("ocean_ruin_cold", StructureFeature.OCEAN_RUIN.configured(new OceanRuinConfiguration(OceanRuinFeature.Type.COLD, 0.3F, 0.9F)));
        OCEAN_RUIN_WARM = register("ocean_ruin_warm", StructureFeature.OCEAN_RUIN.configured(new OceanRuinConfiguration(OceanRuinFeature.Type.WARM, 0.3F, 0.9F)));
        NETHER_BRIDGE = register("fortress", StructureFeature.NETHER_BRIDGE.configured(NoneFeatureConfiguration.INSTANCE));
        NETHER_FOSSIL = register("nether_fossil", StructureFeature.NETHER_FOSSIL.configured(new RangeConfiguration(UniformHeight.of(VerticalAnchor.absolute(32), VerticalAnchor.belowTop(2)))));
        END_CITY = register("end_city", StructureFeature.END_CITY.configured(NoneFeatureConfiguration.INSTANCE));
        BURIED_TREASURE = register("buried_treasure", StructureFeature.BURIED_TREASURE.configured(new ProbabilityFeatureConfiguration(0.01F)));
        BASTION_REMNANT = register("bastion_remnant", StructureFeature.BASTION_REMNANT.configured(new JigsawConfiguration(BastionPieces.START, 6)));
        VILLAGE_PLAINS = register("village_plains", StructureFeature.VILLAGE.configured(new JigsawConfiguration(PlainVillagePools.START, 6)));
        VILLAGE_DESERT = register("village_desert", StructureFeature.VILLAGE.configured(new JigsawConfiguration(DesertVillagePools.START, 6)));
        VILLAGE_SAVANNA = register("village_savanna", StructureFeature.VILLAGE.configured(new JigsawConfiguration(SavannaVillagePools.START, 6)));
        VILLAGE_SNOWY = register("village_snowy", StructureFeature.VILLAGE.configured(new JigsawConfiguration(SnowyVillagePools.START, 6)));
        VILLAGE_TAIGA = register("village_taiga", StructureFeature.VILLAGE.configured(new JigsawConfiguration(TaigaVillagePools.START, 6)));
        RUINED_PORTAL_STANDARD = register("ruined_portal", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.STANDARD)));
        RUINED_PORTAL_DESERT = register("ruined_portal_desert", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.DESERT)));
        RUINED_PORTAL_JUNGLE = register("ruined_portal_jungle", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.JUNGLE)));
        RUINED_PORTAL_SWAMP = register("ruined_portal_swamp", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.SWAMP)));
        RUINED_PORTAL_MOUNTAIN = register("ruined_portal_mountain", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.MOUNTAIN)));
        RUINED_PORTAL_OCEAN = register("ruined_portal_ocean", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.OCEAN)));
        RUINED_PORTAL_NETHER = register("ruined_portal_nether", StructureFeature.RUINED_PORTAL.configured(new RuinedPortalConfiguration(RuinedPortalFeature.Type.NETHER)));
    }

    @FunctionalInterface
    public interface StructureConfigConsumer {
        void accept(StructureFeature<?> var1, ResourceKey<ConfiguredStructureFeature<?, ?>> var2, ResourceKey<Biome> var3);
    }
}

