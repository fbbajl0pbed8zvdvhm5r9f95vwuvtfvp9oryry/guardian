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
import net.minecraft.unmapped.C_0170790;
import net.minecraft.unmapped.C_1895429;
import net.minecraft.unmapped.C_2799107;
import net.minecraft.unmapped.C_2961955;
import net.minecraft.unmapped.C_3146632;
import net.minecraft.unmapped.C_4064999;
import net.minecraft.unmapped.C_4541275;
import net.minecraft.unmapped.C_5558078;
import net.minecraft.unmapped.C_5683519;
import net.minecraft.unmapped.C_7751682;
import net.minecraft.unmapped.C_8605372;
import net.minecraft.unmapped.C_8814697;
import net.minecraft.unmapped.C_9040139;
import net.minecraft.unmapped.C_9211513;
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
    public static final StructureFeature<VillageConfiguration> VILLAGE = m_3423227("village", new VillageStructure(VillageConfiguration::m_9197552));
    public static final StructureFeature<C_8814697> f_1389645 = m_3423227("pillager_outpost", new C_9211513(C_8814697::m_7298334));
    public static final StructureFeature<MineshaftConfiguration> MINESHAFT = m_3423227("mineshaft", new MineshaftStructure(MineshaftConfiguration::m_4212176));
    public static final StructureFeature<FlowerConfiguration> MANSION = m_3423227("woodland_mansion", new MansionStructure(FlowerConfiguration::m_4910389));
    public static final StructureFeature<FlowerConfiguration> JUNGLE_TEMPLE = m_3423227(
        "jungle_temple", new JungleTempleStructure(FlowerConfiguration::m_4910389)
    );
    public static final StructureFeature<FlowerConfiguration> DESERT_TEMPLE = m_3423227(
        "desert_pyramid", new DesertTempleStructure(FlowerConfiguration::m_4910389)
    );
    public static final StructureFeature<FlowerConfiguration> IGLOO = m_3423227("igloo", new IglooStructure(FlowerConfiguration::m_4910389));
    public static final StructureFeature<ShipwreckConfiguration> SHIPWRECK = m_3423227("shipwreck", new ShipwreckStructure(ShipwreckConfiguration::m_3086730));
    public static final WithHutStructure WITCH_HUT = m_3423227("swamp_hut", new WithHutStructure(FlowerConfiguration::m_4910389));
    public static final StructureFeature<FlowerConfiguration> STRONGHOLD = m_3423227("stronghold", new StrongholdStructure(FlowerConfiguration::m_4910389));
    public static final StructureFeature<FlowerConfiguration> OCEAN_MONUMENT = m_3423227(
        "ocean_monument", new OceanMonumentStructure(FlowerConfiguration::m_4910389)
    );
    public static final StructureFeature<OceanRuinConfiguration> OCEAN_RUIN = m_3423227("ocean_ruin", new OceanRuinStructure(OceanRuinConfiguration::m_5792798));
    public static final StructureFeature<FlowerConfiguration> FORTRESS = m_3423227("nether_bridge", new FortressStructure(FlowerConfiguration::m_4910389));
    public static final StructureFeature<FlowerConfiguration> END_CITY = m_3423227("end_city", new EndCityStructure(FlowerConfiguration::m_4910389));
    public static final StructureFeature<BuriedTreasureConfiguration> BURIED_TREASURE = m_3423227(
        "buried_treasure", new BuriedTreasureStructure(BuriedTreasureConfiguration::m_2041228)
    );
    public static final StructureFeature<C_3146632> f_3430537 = m_3423227("new_village", new C_4541275(C_3146632::m_3483410));
    public static final Feature<FlowerConfiguration> LARGE_OAK_TREE = m_3423227("fancy_tree", new LargeOakTreeFeature(FlowerConfiguration::m_4910389, false));
    public static final Feature<FlowerConfiguration> BIRCH_TREE = m_3423227("birch_tree", new BirchTreeFeature(FlowerConfiguration::m_4910389, false, false));
    public static final Feature<FlowerConfiguration> SUPER_BIRCH_TREE = m_3423227(
        "super_birch_tree", new BirchTreeFeature(FlowerConfiguration::m_4910389, false, true)
    );
    public static final Feature<FlowerConfiguration> JUNGLE_GROUND_BUSH = m_3423227(
        "jungle_ground_bush", new GroundBushFeature(FlowerConfiguration::m_4910389, Blocks.JUNGLE_LOG.defaultState(), Blocks.OAK_LEAVES.defaultState())
    );
    public static final Feature<FlowerConfiguration> JUNGLE_TREE = m_3423227(
        "jungle_tree",
        new JungleTreeFeature(FlowerConfiguration::m_4910389, false, 4, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState(), true)
    );
    public static final Feature<FlowerConfiguration> PINE_TREE = m_3423227("pine_tree", new PineTreeFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> DARK_OAK_TREE = m_3423227("dark_oak_tree", new DarkOakTreeFeature(FlowerConfiguration::m_4910389, false));
    public static final Feature<FlowerConfiguration> ACACIA_TREE = m_3423227("savanna_tree", new AcaciaTreeFeature(FlowerConfiguration::m_4910389, false));
    public static final Feature<FlowerConfiguration> SPRUCE_TREE = m_3423227("spruce_tree", new SpruceTreeFeature(FlowerConfiguration::m_4910389, false));
    public static final Feature<FlowerConfiguration> SWAMP_TREE = m_3423227("swamp_tree", new SwampTreeFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> OAK_TREE = m_3423227("normal_tree", new TreeFeature(FlowerConfiguration::m_4910389, false));
    public static final Feature<FlowerConfiguration> GIANT_JUNGLE_TREE = m_3423227(
        "mega_jungle_tree",
        new GiantJungleTreeFeature(FlowerConfiguration::m_4910389, false, 10, 20, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState())
    );
    public static final Feature<FlowerConfiguration> GIANT_PINE_TREE = m_3423227(
        "mega_pine_tree", new GiantSpruceTreeFeature(FlowerConfiguration::m_4910389, false, false)
    );
    public static final Feature<FlowerConfiguration> GIANT_SPRUCE_TREE = m_3423227(
        "mega_spruce_tree", new GiantSpruceTreeFeature(FlowerConfiguration::m_4910389, false, true)
    );
    public static final FlowerFeature DEFAULT_FLOWER = m_3423227("default_flower", new DefaultFlowerFeature(FlowerConfiguration::m_4910389));
    public static final FlowerFeature FOREST_FLOWER = m_3423227("forest_flower", new ForestFlowerFeature(FlowerConfiguration::m_4910389));
    public static final FlowerFeature PLAIN_FLOWER = m_3423227("plain_flower", new PlainFlowerFeature(FlowerConfiguration::m_4910389));
    public static final FlowerFeature SWAMP_FLOWER = m_3423227("swamp_flower", new SwampFlowerFeature(FlowerConfiguration::m_4910389));
    public static final FlowerFeature f_1359788 = m_3423227("general_forest_flower", new C_4064999(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> JUNGLE_GRASS = m_3423227("jungle_grass", new JungleGrassFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> TAIGA_GRASS = m_3423227("taiga_grass", new TaigaGrassFeature(FlowerConfiguration::m_4910389));
    public static final Feature<GrassConfiguration> GRASS = m_3423227("grass", new GrassFeature(GrassConfiguration::m_4857094));
    public static final Feature<FlowerConfiguration> VOID_START_PLATFORM = m_3423227(
        "void_start_platform", new VoidStartPlatformFeature(FlowerConfiguration::m_4910389)
    );
    public static final Feature<FlowerConfiguration> CACTUS = m_3423227("cactus", new CactusFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> DEAD_BUSH = m_3423227("dead_bush", new DeadBushFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> DESERT_WELL = m_3423227("desert_well", new DesertWellFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> FOSSIL = m_3423227("fossil", new FossilFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> FIRE_PATCH = m_3423227("hell_fire", new FirePatchFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> HUGE_RED_MUSHROOM = m_3423227(
        "huge_red_mushroom", new HugeRedMushroomFeature(FlowerConfiguration::m_4910389)
    );
    public static final Feature<FlowerConfiguration> HUGE_BROWN_MUSHROOM = m_3423227(
        "huge_brown_mushroom", new HugeBrownMushroomFeature(FlowerConfiguration::m_4910389)
    );
    public static final Feature<FlowerConfiguration> ICE_SPIKE = m_3423227("ice_spike", new IceSpikeFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> GLOWSTONE_CLUSTER = m_3423227(
        "glowstone_blob", new GlowstoneClusterFeature(FlowerConfiguration::m_4910389)
    );
    public static final Feature<FlowerConfiguration> MELON_PATCH = m_3423227("melon", new MelonPatchFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> PUMPKIN_PATCH = m_3423227(
        "pumpkin", new PumpkinPatchFeature(FlowerConfiguration::m_4910389, Blocks.PUMPKIN.defaultState())
    );
    public static final Feature<FlowerConfiguration> SUGAR_CANE = m_3423227("reed", new SugarcaneFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> FREEZE_TOP_LAYER = m_3423227("freeze_top_layer", new SnowAndFreezeFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> VINES = m_3423227("vines", new VinesFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> LILY_PAD = m_3423227("waterlily", new LilyPadFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> DUNGEON = m_3423227("monster_room", new DungeonFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> BLUE_ICE = m_3423227("blue_ice", new BlueIceFeature(FlowerConfiguration::m_4910389));
    public static final Feature<IcebergConfiguration> ICEBERG = m_3423227("iceberg", new IcebergFeature(IcebergConfiguration::m_3467617));
    public static final Feature<BlockVeinConfiguration> FOREST_ROCK = m_3423227("forest_rock", new BlockVeinFeature(BlockVeinConfiguration::m_6436848));
    public static final Feature<FlowerConfiguration> f_8606200 = m_3423227("hay_pile", new C_1895429(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> f_7358084 = m_3423227("snow_pile", new C_0170790(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> f_1894495 = m_3423227("ice_pile", new C_9040139(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> f_1956041 = m_3423227("melon_pile", new C_8605372(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> f_8354984 = m_3423227("pumpkin_pile", new C_7751682(FlowerConfiguration::m_4910389));
    public static final Feature<BushConfiguration> BUSH = m_3423227("bush", new BushFeature(BushConfiguration::m_5882372));
    public static final Feature<DiskConfiguration> DISK = m_3423227("disk", new DiskReplaceFeature(DiskConfiguration::m_9700552));
    public static final Feature<DoublePlantConfiguration> DOUBLE_PLANT = m_3423227("double_plant", new DoublePlantFeature(DoublePlantConfiguration::m_8239264));
    public static final Feature<LiquidPocketConfiguration> LIQUID_POCKET = m_3423227(
        "nether_spring", new LiquidPocketFeature(LiquidPocketConfiguration::m_1453508)
    );
    public static final Feature<IcePatchConfiguration> ICE_PATCH = m_3423227("ice_patch", new IcePatchFeature(IcePatchConfiguration::m_6873574));
    public static final Feature<LakeConfiguration> LAKE = m_3423227("lake", new LakeFeature(LakeConfiguration::m_7537452));
    public static final Feature<VeinConfiguration> ORE_VEIN = m_3423227("ore", new VeinFeature(VeinConfiguration::m_2397128));
    public static final Feature<RandomRandomSelectorConfiguration> RANDOM_RANDOM_SELECTOR = m_3423227(
        "random_random_selector", new RandomRandomSelectorFeature(RandomRandomSelectorConfiguration::m_0079420)
    );
    public static final Feature<RandomSelectorConfiguration> RANDOM_SELECTOR = m_3423227(
        "random_selector", new RandomSelectorFeature(RandomSelectorConfiguration::m_8327655)
    );
    public static final Feature<SimpleRandomSelectorConfiguration> SIMPLE_RANDOM_SELECTOR = m_3423227(
        "simple_random_selector", new SimpleRandomSelectorFeature(SimpleRandomSelectorConfiguration::m_3512420)
    );
    public static final Feature<RandomBooleanSelectorConfiguration> RANDOM_BOOLEAN_SELECTOR = m_3423227(
        "random_boolean_selector", new RandomBooleanSelectorFeature(RandomBooleanSelectorConfiguration::m_5384775)
    );
    public static final Feature<ReplaceBlockConfiguration> EMERALD_ORE = m_3423227("emerald_ore", new ReplaceBlockFeature(ReplaceBlockConfiguration::m_7139059));
    public static final Feature<LiquidFallConfiguration> LIQUID_FALL = m_3423227("spring_feature", new LiquidFallFeature(LiquidFallConfiguration::m_7677759));
    public static final Feature<C_2799107> END_ISLAND = m_3423227("end_spike", new EndIslandDecorator(C_2799107::m_4538967));
    public static final Feature<FlowerConfiguration> END_PILLAR = m_3423227("end_island", new EndIslandFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> CHORUS_PLANT = m_3423227("chorus_plant", new ChorusPlantFeature(FlowerConfiguration::m_4910389));
    public static final Feature<EndGatewayConfiguration> END_GATEWAY = m_3423227("end_gateway", new EndGatewayFeature(EndGatewayConfiguration::m_9627383));
    public static final Feature<NoiseCountDecoratorConfiguration> SEA_GRASS = m_3423227(
        "seagrass", new SeaGrassFeature(NoiseCountDecoratorConfiguration::m_0250089)
    );
    public static final Feature<FlowerConfiguration> KELP = m_3423227("kelp", new KelpFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> CORAL_TREE = m_3423227("coral_tree", new CoralTreeFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> CORAL_MUSHROOM = m_3423227("coral_mushroom", new CoralMushroomFeature(FlowerConfiguration::m_4910389));
    public static final Feature<FlowerConfiguration> CORAL_CLAW = m_3423227("coral_claw", new CoralClawFeature(FlowerConfiguration::m_4910389));
    public static final Feature<SeaPicleConfiguration> SEA_PICKLE = m_3423227("sea_pickle", new SeaPicleFeature(SeaPicleConfiguration::m_0107453));
    public static final Feature<SimpleBlockConfiguration> SIMPLE_BLOCK = m_3423227("simple_block", new SimpleBlockFeature(SimpleBlockConfiguration::m_7727635));
    public static final Feature<ProbabilityFeatureConfiguration> f_9566553 = m_3423227("bamboo", new C_5558078(ProbabilityFeatureConfiguration::m_6741568));
    public static final Feature<ConfiguredFeature> f_7116811 = m_3423227("decorated", new C_5683519(ConfiguredFeature::m_5345039));
    public static final Feature<ConfiguredFeature> STRUCTURES = m_3423227("decorated_flower", new C_2961955(ConfiguredFeature::m_5345039));
    public static final Feature<FlowerConfiguration> f_6261781 = m_3423227(
        "sweet_berry_bush", new PumpkinPatchFeature(FlowerConfiguration::m_4910389, Blocks.SWEET_BERRY_BUSH.defaultState().set(BerryBushBlock.AGE, 3))
    );
    public static final BonusChestFeature f_9129678 = m_3423227("bonus_chest", new BonusChestFeature(FlowerConfiguration::m_4910389));
    public static final BiMap<String, StructureFeature<?>> DEFAULT_SPAWN_ENTRIES = Utils.make(HashBiMap.create(), hashBiMap -> {
        hashBiMap.put("Village".toLowerCase(Locale.ROOT), VILLAGE);
        hashBiMap.put("Pillager_Outpost".toLowerCase(Locale.ROOT), f_1389645);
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
        hashBiMap.put("New_Village".toLowerCase(Locale.ROOT), f_3430537);
    });
    public static final List<StructureFeature<?>> f_8194079 = ImmutableList.of(f_1389645, f_3430537);
    private final Function<Dynamic<?>, ? extends FC> f_7183920;
    protected final boolean notifyNeighbors;

    private static <C extends Configuration, F extends Feature<C>> F m_3423227(String string, F feature) {
        return Registry.register(Registry.f_3193097, string, feature);
    }

    public Feature(Function<Dynamic<?>, ? extends FC> function) {
        this.f_7183920 = function;
        this.notifyNeighbors = false;
    }

    public Feature(Function<Dynamic<?>, ? extends FC> function, boolean bl) {
        this.f_7183920 = function;
        this.notifyNeighbors = bl;
    }

    public FC m_5230417(Dynamic<?> dynamic) {
        return (FC)this.f_7183920.apply(dynamic);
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

    public List<Biome.SpawnEntry> m_9055656() {
        return Collections.emptyList();
    }
}

