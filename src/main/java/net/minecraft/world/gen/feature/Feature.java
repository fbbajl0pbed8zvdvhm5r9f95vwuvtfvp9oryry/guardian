package net.minecraft.world.gen.feature;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Dynamic;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BerryBushBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_00684922;
import net.minecraft.unmapped.C_02496452;
import net.minecraft.unmapped.C_03355248;
import net.minecraft.unmapped.C_04375631;
import net.minecraft.unmapped.C_09995215;
import net.minecraft.unmapped.C_17256484;
import net.minecraft.unmapped.C_24859560;
import net.minecraft.unmapped.C_36155486;
import net.minecraft.unmapped.C_49209036;
import net.minecraft.unmapped.C_58481516;
import net.minecraft.unmapped.C_72373046;
import net.minecraft.unmapped.C_74685066;
import net.minecraft.unmapped.C_92943935;
import net.minecraft.unmapped.C_96969832;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.ModifiableWorld;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.decorator.EndIslandDecorator;
import net.minecraft.world.gen.feature.decorator.NoiseCountDecoratorConfiguration;
import net.minecraft.world.gen.structure.BuriedTreasureConfiguration;
import net.minecraft.world.gen.structure.BuriedTreasureStructure;
import net.minecraft.world.gen.structure.DesertTempleStructure;
import net.minecraft.world.gen.structure.EndCityStructure;
import net.minecraft.world.gen.structure.FortressStructure;
import net.minecraft.world.gen.structure.IglooStructure;
import net.minecraft.world.gen.structure.JungleTempleStructure;
import net.minecraft.world.gen.structure.MansionStructure;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.structure.ShipwreckStructure;
import net.minecraft.world.gen.structure.StrongholdStructure;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillageStructure;
import net.minecraft.world.gen.structure.WithHutStructure;

public abstract class Feature<FC extends Configuration> {
    public static final StructureFeature<VillageConfiguration> VILLAGE = m_38513235("village", new VillageStructure(VillageConfiguration::m_20978433));
    public static final StructureFeature<C_00684922> f_43553886 = m_38513235("pillager_outpost", new C_49209036(C_00684922::m_72331821));
    public static final StructureFeature<MineshaftConfiguration> MINESHAFT = m_38513235("mineshaft", new MineshaftStructure(MineshaftConfiguration::m_32255360));
    public static final StructureFeature<FlowerConfiguration> MANSION = m_38513235("woodland_mansion", new MansionStructure(FlowerConfiguration::m_09962017));
    public static final StructureFeature<FlowerConfiguration> JUNGLE_TEMPLE = m_38513235(
        "jungle_temple", new JungleTempleStructure(FlowerConfiguration::m_09962017)
    );
    public static final StructureFeature<FlowerConfiguration> DESERT_TEMPLE = m_38513235(
        "desert_pyramid", new DesertTempleStructure(FlowerConfiguration::m_09962017)
    );
    public static final StructureFeature<FlowerConfiguration> IGLOO = m_38513235("igloo", new IglooStructure(FlowerConfiguration::m_09962017));
    public static final StructureFeature<ShipwreckConfiguration> SHIPWRECK = m_38513235("shipwreck", new ShipwreckStructure(ShipwreckConfiguration::m_74544139));
    public static final WithHutStructure WITCH_HUT = m_38513235("swamp_hut", new WithHutStructure(FlowerConfiguration::m_09962017));
    public static final StructureFeature<FlowerConfiguration> STRONGHOLD = m_38513235("stronghold", new StrongholdStructure(FlowerConfiguration::m_09962017));
    public static final StructureFeature<FlowerConfiguration> OCEAN_MONUMENT = m_38513235(
        "ocean_monument", new OceanMonumentStructure(FlowerConfiguration::m_09962017)
    );
    public static final StructureFeature<OceanRuinConfiguration> OCEAN_RUIN = m_38513235(
        "ocean_ruin", new OceanRuinStructure(OceanRuinConfiguration::m_95385570)
    );
    public static final StructureFeature<FlowerConfiguration> FORTRESS = m_38513235("nether_bridge", new FortressStructure(FlowerConfiguration::m_09962017));
    public static final StructureFeature<FlowerConfiguration> END_CITY = m_38513235("end_city", new EndCityStructure(FlowerConfiguration::m_09962017));
    public static final StructureFeature<BuriedTreasureConfiguration> BURIED_TREASURE = m_38513235(
        "buried_treasure", new BuriedTreasureStructure(BuriedTreasureConfiguration::m_60693322)
    );
    public static final StructureFeature<C_72373046> f_47228604 = m_38513235("new_village", new C_03355248(C_72373046::m_91934699));
    public static final Feature<FlowerConfiguration> LARGE_OAK_TREE = m_38513235("fancy_tree", new LargeOakTreeFeature(FlowerConfiguration::m_09962017, false));
    public static final Feature<FlowerConfiguration> BIRCH_TREE = m_38513235("birch_tree", new BirchTreeFeature(FlowerConfiguration::m_09962017, false, false));
    public static final Feature<FlowerConfiguration> SUPER_BIRCH_TREE = m_38513235(
        "super_birch_tree", new BirchTreeFeature(FlowerConfiguration::m_09962017, false, true)
    );
    public static final Feature<FlowerConfiguration> JUNGLE_GROUND_BUSH = m_38513235(
        "jungle_ground_bush", new GroundBushFeature(FlowerConfiguration::m_09962017, Blocks.JUNGLE_LOG.defaultState(), Blocks.OAK_LEAVES.defaultState())
    );
    public static final Feature<FlowerConfiguration> JUNGLE_TREE = m_38513235(
        "jungle_tree",
        new JungleTreeFeature(FlowerConfiguration::m_09962017, false, 4, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState(), true)
    );
    public static final Feature<FlowerConfiguration> PINE_TREE = m_38513235("pine_tree", new PineTreeFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> DARK_OAK_TREE = m_38513235("dark_oak_tree", new DarkOakTreeFeature(FlowerConfiguration::m_09962017, false));
    public static final Feature<FlowerConfiguration> ACACIA_TREE = m_38513235("savanna_tree", new AcaciaTreeFeature(FlowerConfiguration::m_09962017, false));
    public static final Feature<FlowerConfiguration> SPRUCE_TREE = m_38513235("spruce_tree", new SpruceTreeFeature(FlowerConfiguration::m_09962017, false));
    public static final Feature<FlowerConfiguration> SWAMP_TREE = m_38513235("swamp_tree", new SwampTreeFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> OAK_TREE = m_38513235("normal_tree", new TreeFeature(FlowerConfiguration::m_09962017, false));
    public static final Feature<FlowerConfiguration> GIANT_JUNGLE_TREE = m_38513235(
        "mega_jungle_tree",
        new GiantJungleTreeFeature(FlowerConfiguration::m_09962017, false, 10, 20, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState())
    );
    public static final Feature<FlowerConfiguration> GIANT_PINE_TREE = m_38513235(
        "mega_pine_tree", new GiantSpruceTreeFeature(FlowerConfiguration::m_09962017, false, false)
    );
    public static final Feature<FlowerConfiguration> GIANT_SPRUCE_TREE = m_38513235(
        "mega_spruce_tree", new GiantSpruceTreeFeature(FlowerConfiguration::m_09962017, false, true)
    );
    public static final FlowerFeature DEFAULT_FLOWER = m_38513235("default_flower", new DefaultFlowerFeature(FlowerConfiguration::m_09962017));
    public static final FlowerFeature FOREST_FLOWER = m_38513235("forest_flower", new ForestFlowerFeature(FlowerConfiguration::m_09962017));
    public static final FlowerFeature PLAIN_FLOWER = m_38513235("plain_flower", new PlainFlowerFeature(FlowerConfiguration::m_09962017));
    public static final FlowerFeature SWAMP_FLOWER = m_38513235("swamp_flower", new SwampFlowerFeature(FlowerConfiguration::m_09962017));
    public static final FlowerFeature f_78858504 = m_38513235("general_forest_flower", new C_92943935(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> JUNGLE_GRASS = m_38513235("jungle_grass", new JungleGrassFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> TAIGA_GRASS = m_38513235("taiga_grass", new TaigaGrassFeature(FlowerConfiguration::m_09962017));
    public static final Feature<GrassConfiguration> GRASS = m_38513235("grass", new GrassFeature(GrassConfiguration::m_62020699));
    public static final Feature<FlowerConfiguration> VOID_START_PLATFORM = m_38513235(
        "void_start_platform", new VoidStartPlatformFeature(FlowerConfiguration::m_09962017)
    );
    public static final Feature<FlowerConfiguration> CACTUS = m_38513235("cactus", new CactusFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> DEAD_BUSH = m_38513235("dead_bush", new DeadBushFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> DESERT_WELL = m_38513235("desert_well", new DesertWellFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> FOSSIL = m_38513235("fossil", new FossilFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> FIRE_PATCH = m_38513235("hell_fire", new FirePatchFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> HUGE_RED_MUSHROOM = m_38513235(
        "huge_red_mushroom", new HugeRedMushroomFeature(FlowerConfiguration::m_09962017)
    );
    public static final Feature<FlowerConfiguration> HUGE_BROWN_MUSHROOM = m_38513235(
        "huge_brown_mushroom", new HugeBrownMushroomFeature(FlowerConfiguration::m_09962017)
    );
    public static final Feature<FlowerConfiguration> ICE_SPIKE = m_38513235("ice_spike", new IceSpikeFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> GLOWSTONE_CLUSTER = m_38513235(
        "glowstone_blob", new GlowstoneClusterFeature(FlowerConfiguration::m_09962017)
    );
    public static final Feature<FlowerConfiguration> MELON_PATCH = m_38513235("melon", new MelonPatchFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> PUMPKIN_PATCH = m_38513235(
        "pumpkin", new PumpkinPatchFeature(FlowerConfiguration::m_09962017, Blocks.PUMPKIN.defaultState())
    );
    public static final Feature<FlowerConfiguration> SUGAR_CANE = m_38513235("reed", new SugarcaneFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> FREEZE_TOP_LAYER = m_38513235(
        "freeze_top_layer", new SnowAndFreezeFeature(FlowerConfiguration::m_09962017)
    );
    public static final Feature<FlowerConfiguration> VINES = m_38513235("vines", new VinesFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> LILY_PAD = m_38513235("waterlily", new LilyPadFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> DUNGEON = m_38513235("monster_room", new DungeonFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> BLUE_ICE = m_38513235("blue_ice", new BlueIceFeature(FlowerConfiguration::m_09962017));
    public static final Feature<IcebergConfiguration> ICEBERG = m_38513235("iceberg", new IcebergFeature(IcebergConfiguration::m_32390919));
    public static final Feature<BlockVeinConfiguration> FOREST_ROCK = m_38513235("forest_rock", new BlockVeinFeature(BlockVeinConfiguration::m_18974468));
    public static final Feature<FlowerConfiguration> HAY_PILE = m_38513235("hay_pile", new C_17256484(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> SNOW_PILE = m_38513235("snow_pile", new C_58481516(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> ICE_PILE = m_38513235("ice_pile", new C_96969832(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> MELON_PILE = m_38513235("melon_pile", new C_74685066(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> PUMPKIN_PILE = m_38513235("pumpkin_pile", new C_36155486(FlowerConfiguration::m_09962017));
    public static final Feature<BushConfiguration> BUSH = m_38513235("bush", new BushFeature(BushConfiguration::m_24116224));
    public static final Feature<DiskConfiguration> DISK = m_38513235("disk", new DiskReplaceFeature(DiskConfiguration::m_43689114));
    public static final Feature<DoublePlantConfiguration> DOUBLE_PLANT = m_38513235(
        "double_plant", new DoublePlantFeature(DoublePlantConfiguration::m_99798422)
    );
    public static final Feature<LiquidPocketConfiguration> LIQUID_POCKET = m_38513235(
        "nether_spring", new LiquidPocketFeature(LiquidPocketConfiguration::m_19137693)
    );
    public static final Feature<IcePatchConfiguration> ICE_PATCH = m_38513235("ice_patch", new IcePatchFeature(IcePatchConfiguration::m_74188060));
    public static final Feature<LakeConfiguration> LAKE = m_38513235("lake", new LakeFeature(LakeConfiguration::m_25004300));
    public static final Feature<VeinConfiguration> ORE_VEIN = m_38513235("ore", new VeinFeature(VeinConfiguration::m_89518825));
    public static final Feature<RandomRandomSelectorConfiguration> RANDOM_RANDOM_SELECTOR = m_38513235(
        "random_random_selector", new RandomRandomSelectorFeature(RandomRandomSelectorConfiguration::m_45175019)
    );
    public static final Feature<RandomSelectorConfiguration> RANDOM_SELECTOR = m_38513235(
        "random_selector", new RandomSelectorFeature(RandomSelectorConfiguration::m_24821495)
    );
    public static final Feature<SimpleRandomSelectorConfiguration> SIMPLE_RANDOM_SELECTOR = m_38513235(
        "simple_random_selector", new SimpleRandomSelectorFeature(SimpleRandomSelectorConfiguration::m_53912737)
    );
    public static final Feature<RandomBooleanSelectorConfiguration> RANDOM_BOOLEAN_SELECTOR = m_38513235(
        "random_boolean_selector", new RandomBooleanSelectorFeature(RandomBooleanSelectorConfiguration::m_61081964)
    );
    public static final Feature<ReplaceBlockConfiguration> EMERALD_ORE = m_38513235(
        "emerald_ore", new ReplaceBlockFeature(ReplaceBlockConfiguration::m_43782931)
    );
    public static final Feature<LiquidFallConfiguration> LIQUID_FALL = m_38513235("spring_feature", new LiquidFallFeature(LiquidFallConfiguration::m_29179169));
    public static final Feature<C_24859560> END_ISLAND = m_38513235("end_spike", new EndIslandDecorator(C_24859560::m_72886508));
    public static final Feature<FlowerConfiguration> END_PILLAR = m_38513235("end_island", new EndIslandFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> CHORUS_PLANT = m_38513235("chorus_plant", new ChorusPlantFeature(FlowerConfiguration::m_09962017));
    public static final Feature<EndGatewayConfiguration> END_GATEWAY = m_38513235("end_gateway", new EndGatewayFeature(EndGatewayConfiguration::m_73333532));
    public static final Feature<NoiseCountDecoratorConfiguration> SEA_GRASS = m_38513235(
        "seagrass", new SeaGrassFeature(NoiseCountDecoratorConfiguration::m_28052830)
    );
    public static final Feature<FlowerConfiguration> KELP = m_38513235("kelp", new KelpFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> CORAL_TREE = m_38513235("coral_tree", new CoralTreeFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> CORAL_MUSHROOM = m_38513235("coral_mushroom", new CoralMushroomFeature(FlowerConfiguration::m_09962017));
    public static final Feature<FlowerConfiguration> CORAL_CLAW = m_38513235("coral_claw", new CoralClawFeature(FlowerConfiguration::m_09962017));
    public static final Feature<SeaPicleConfiguration> SEA_PICKLE = m_38513235("sea_pickle", new SeaPicleFeature(SeaPicleConfiguration::m_64642886));
    public static final Feature<SimpleBlockConfiguration> SIMPLE_BLOCK = m_38513235(
        "simple_block", new SimpleBlockFeature(SimpleBlockConfiguration::m_26750314)
    );
    public static final Feature<ProbabilityFeatureConfiguration> BAMBOO = m_38513235("bamboo", new C_02496452(ProbabilityFeatureConfiguration::m_03790762));
    public static final Feature<ConfiguredFeature> DECORATED = m_38513235("decorated", new C_04375631(ConfiguredFeature::m_94258540));
    public static final Feature<ConfiguredFeature> STRUCTURES = m_38513235("decorated_flower", new C_09995215(ConfiguredFeature::m_94258540));
    public static final Feature<FlowerConfiguration> SWEET_BERRY_BUSH = m_38513235(
        "sweet_berry_bush", new PumpkinPatchFeature(FlowerConfiguration::m_09962017, Blocks.SWEET_BERRY_BUSH.defaultState().set(BerryBushBlock.AGE, 3))
    );
    public static final BonusChestFeature f_51636534 = m_38513235("bonus_chest", new BonusChestFeature(FlowerConfiguration::m_09962017));
    public static final BiMap<String, StructureFeature<?>> DEFAULT_SPAWN_ENTRIES = Utils.make(HashBiMap.create(), hashBiMap -> {
        hashBiMap.put("Village".toLowerCase(Locale.ROOT), VILLAGE);
        hashBiMap.put("Pillager_Outpost".toLowerCase(Locale.ROOT), f_43553886);
        hashBiMap.put("Mineshaft".toLowerCase(Locale.ROOT), MINESHAFT);
        hashBiMap.put("Mansion".toLowerCase(Locale.ROOT), MANSION);
        hashBiMap.put("Jungle_Pyramid".toLowerCase(Locale.ROOT), JUNGLE_TEMPLE);
        hashBiMap.put("Desert_Pyramid".toLowerCase(Locale.ROOT), DESERT_TEMPLE);
        hashBiMap.put("Igloo".toLowerCase(Locale.ROOT), IGLOO);
        hashBiMap.put("Shipwreck".toLowerCase(Locale.ROOT), SHIPWRECK);
        hashBiMap.put("Swamp_Hut".toLowerCase(Locale.ROOT), WITCH_HUT);
        hashBiMap.put("Stronghold".toLowerCase(Locale.ROOT), STRONGHOLD);
        hashBiMap.put("Monument".toLowerCase(Locale.ROOT), OCEAN_MONUMENT);
        hashBiMap.put("Ocean_Ruin".toLowerCase(Locale.ROOT), OCEAN_RUIN);
        hashBiMap.put("Fortress".toLowerCase(Locale.ROOT), FORTRESS);
        hashBiMap.put("EndCity".toLowerCase(Locale.ROOT), END_CITY);
        hashBiMap.put("Buried_Treasure".toLowerCase(Locale.ROOT), BURIED_TREASURE);
        hashBiMap.put("New_Village".toLowerCase(Locale.ROOT), f_47228604);
    });
    public static final List<StructureFeature<?>> f_79740750 = ImmutableList.of(f_43553886, f_47228604);
    private final Function<Dynamic<?>, ? extends FC> f_67703789;
    protected final boolean notifyNeighbors;

    private static <C extends Configuration, F extends Feature<C>> F m_38513235(String string, F feature) {
        return Registry.register(Registry.FEATURE, string, feature);
    }

    public Feature(Function<Dynamic<?>, ? extends FC> function) {
        this.f_67703789 = function;
        this.notifyNeighbors = false;
    }

    public Feature(Function<Dynamic<?>, ? extends FC> function, boolean bl) {
        this.f_67703789 = function;
        this.notifyNeighbors = bl;
    }

    public FC m_60356506(Dynamic<?> dynamic) {
        return (FC)this.f_67703789.apply(dynamic);
    }

    protected void setBlockState(ModifiableWorld modifiableWorld, BlockPos blockPos, BlockState blockState) {
        if (this.notifyNeighbors) {
            modifiableWorld.setBlockState(blockPos, blockState, 3);
        } else {
            modifiableWorld.setBlockState(blockPos, blockState, 2);
        }
    }

    public abstract boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FC configuration
    );

    public List<Biome.SpawnEntry> getSpawnEntries() {
        return Collections.emptyList();
    }

    public List<Biome.SpawnEntry> m_87927497() {
        return Collections.emptyList();
    }
}

