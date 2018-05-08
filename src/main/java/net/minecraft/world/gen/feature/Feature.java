package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.structure.BuriedTreasureConfiguration;
import net.minecraft.world.gen.structure.BuriedTreasureStructure;
import net.minecraft.world.gen.structure.DesertTempleConfiguration;
import net.minecraft.world.gen.structure.DesertTempleStructure;
import net.minecraft.world.gen.structure.EndCityConfiguration;
import net.minecraft.world.gen.structure.EndCityStructure;
import net.minecraft.world.gen.structure.FortressConfiguration;
import net.minecraft.world.gen.structure.FortressStructure;
import net.minecraft.world.gen.structure.IglooConfiguration;
import net.minecraft.world.gen.structure.IglooStructure;
import net.minecraft.world.gen.structure.JungleTempleConfiguration;
import net.minecraft.world.gen.structure.JungleTempleStructure;
import net.minecraft.world.gen.structure.MansionConfiguration;
import net.minecraft.world.gen.structure.MansionStructure;
import net.minecraft.world.gen.structure.MineshaftConfiguration;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentConfiguration;
import net.minecraft.world.gen.structure.OceanMonumentStructure;
import net.minecraft.world.gen.structure.OceanRuinConfiguration;
import net.minecraft.world.gen.structure.OceanRuinStructure;
import net.minecraft.world.gen.structure.ShipwreckConfiguration;
import net.minecraft.world.gen.structure.ShipwreckStructure;
import net.minecraft.world.gen.structure.StrongholdConfiguration;
import net.minecraft.world.gen.structure.StrongholdStructure;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.VillageConfiguration;
import net.minecraft.world.gen.structure.VillageStructure;
import net.minecraft.world.gen.structure.WitchHutConfiguration;
import net.minecraft.world.gen.structure.WithHutStructure;

public abstract class Feature<C extends Configuration> {
    public static final List<Biome.SpawnEntry> DEFAULT_SPAWN_ENTRIES = Lists.newArrayList();
    public static final StructureFeature<VillageConfiguration> VILLAGE = new VillageStructure();
    public static final StructureFeature<MineshaftConfiguration> MINESHAFT = new MineshaftStructure();
    public static final StructureFeature<MansionConfiguration> MANSION = new MansionStructure();
    public static final StructureFeature<JungleTempleConfiguration> JUNGLE_TEMPLE = new JungleTempleStructure();
    public static final StructureFeature<DesertTempleConfiguration> DESERT_TEMPLE = new DesertTempleStructure();
    public static final StructureFeature<IglooConfiguration> IGLOO = new IglooStructure();
    public static final StructureFeature<ShipwreckConfiguration> SHIPWRECK = new ShipwreckStructure();
    public static final StructureFeature<WitchHutConfiguration> WITCH_HUT = new WithHutStructure();
    public static final StructureFeature<StrongholdConfiguration> STRONGHOLD = new StrongholdStructure();
    public static final StructureFeature<OceanMonumentConfiguration> OCEAN_MONUMENT = new OceanMonumentStructure();
    public static final StructureFeature<OceanRuinConfiguration> OCEAN_RUIN = new OceanRuinStructure();
    public static final StructureFeature<FortressConfiguration> FORTRESS = new FortressStructure();
    public static final StructureFeature<EndCityConfiguration> END_CITY = new EndCityStructure();
    public static final StructureFeature<BuriedTreasureConfiguration> BURIED_TREASURE = new BuriedTreasureStructure();
    public static final AbstractTreeFeature<FeatureConfiguration> LARGE_OAK_TREE = new LargeOakTreeFeature(false);
    public static final AbstractTreeFeature<FeatureConfiguration> BIRCH_TREE = new BirchTreeFeature(false, false);
    public static final AbstractTreeFeature<FeatureConfiguration> SUPER_BIRCH_TREE = new BirchTreeFeature(false, true);
    public static final AbstractTreeFeature<FeatureConfiguration> JUNGLE_GROUND_BUSH = new GroundBushFeature(
        Blocks.JUNGLE_LOG.defaultState(), Blocks.OAK_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false)
    );
    public static final AbstractTreeFeature<FeatureConfiguration> JUNGLE_TREE = new JungleTreeFeature(
        false, 4, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false), true
    );
    public static final AbstractTreeFeature<FeatureConfiguration> PINE_TREE = new PineTreeFeature();
    public static final AbstractTreeFeature<FeatureConfiguration> DARK_OAK_TREE = new DarkOakTreeFeature(false);
    public static final AbstractTreeFeature<FeatureConfiguration> ACACIA_TREE = new AcaciaTreeFeature(false);
    public static final AbstractTreeFeature<FeatureConfiguration> SPRUCE_TREE = new SpruceTreeFeature(false);
    public static final AbstractTreeFeature<FeatureConfiguration> SWAMP_TREE = new SwampTreeFeature();
    public static final AbstractTreeFeature<FeatureConfiguration> OAK_TREE = new TreeFeature(false);
    public static final GiantTreeFeature<FeatureConfiguration> GIANT_JUNGLE_TREE = new GiantJungleTreeFeature(
        false, 10, 20, Blocks.JUNGLE_LOG.defaultState(), Blocks.JUNGLE_LEAVES.defaultState().set(LeavesBlock.CHECK_DECAY, false)
    );
    public static final GiantTreeFeature<FeatureConfiguration> GIANT_PINE_TREE = new GiantSpruceTreeFeature(false, false);
    public static final GiantTreeFeature<FeatureConfiguration> GIANT_SPRUCE_TREE = new GiantSpruceTreeFeature(false, true);
    public static final FlowerFeature DEFAULT_FLOWER = new DefaultFlowerFeature();
    public static final FlowerFeature FOREST_FLOWER = new ForestFlowerFeature();
    public static final FlowerFeature PLAIN_FLOWER = new PlainFlowerFeature();
    public static final FlowerFeature SWAMP_FLOWER = new SwampFlowerFeature();
    public static final Feature<FeatureConfiguration> JUNGLE_GRASS = new JungleGrassFeature();
    public static final Feature<FeatureConfiguration> TAIGA_GRASS = new TaigaGrassFeature();
    public static final Feature<GrassConfiguration> GRASS = new GrassFeature();
    public static final Feature<FeatureConfiguration> VOID_START_PLATFORM = new VoidStartPlatformFeature();
    public static final Feature<FeatureConfiguration> CACTUS = new CactusFeature();
    public static final Feature<FeatureConfiguration> DEAD_BUSH = new DeadBushFeature();
    public static final Feature<FeatureConfiguration> DESERT_WELL = new DesertWellFeature();
    public static final Feature<FeatureConfiguration> FOSSIL = new FossilFeature();
    public static final Feature<FeatureConfiguration> FIRE_PATCH = new FirePatchFeature();
    public static final Feature<FeatureConfiguration> HUGE_RED_MUSHROOM = new HugeRedMushroomFeature();
    public static final Feature<FeatureConfiguration> HUGE_BROWN_MUSHROOM = new HugeBrownMushroomFeature();
    public static final Feature<FeatureConfiguration> ICE_SPIKE = new IceSpikeFeature();
    public static final Feature<FeatureConfiguration> GLOWSTONE_CLUSTER = new GlowstoneClusterFeature();
    public static final Feature<FeatureConfiguration> MELON_PATCH = new MelonPatchFeature();
    public static final Feature<FeatureConfiguration> PUMPKIN_PATCH = new PumpkinPatchFeature();
    public static final Feature<FeatureConfiguration> SUGAR_CANE = new SugarcaneFeature();
    public static final Feature<FeatureConfiguration> FREEZE_TOP_LAYER = new SnowAndFreezeFeature();
    public static final Feature<FeatureConfiguration> VINES = new VinesFeature();
    public static final Feature<FeatureConfiguration> LILY_PAD = new LilyPadFeature();
    public static final Feature<FeatureConfiguration> DUNGEON = new DungeonFeature();
    public static final Feature<FeatureConfiguration> BLUE_ICE = new BlueIceFeature();
    public static final Feature<IcebergConfiguration> ICEBERG = new IcebergFeature();
    public static final Feature<BlockVeinConfiguration> FOREST_ROCK = new BlockVeinFeature();
    public static final Feature<BushConfiguration> BUSH = new BushFeature();
    public static final Feature<DiskConfiguration> DISK = new DiskReplaceFeature();
    public static final Feature<DoublePlantConfiguration> DOUBLE_PLANT = new DoublePlantFeature();
    public static final Feature<LiquidPocketConfiguration> LIQUID_POCKET = new LiquidPocketFeature();
    public static final Feature<IcePatchConfiguration> ICE_PATCH = new IcePatchFeature();
    public static final Feature<LakeConfiguration> LAKE = new LakeFeature();
    public static final Feature<VeinConfiguration> ORE_VEIN = new VeinFeature();
    public static final Feature<RandomRandomSelectorConfiguration> RANDOM_RANDOM_SELECTOR = new RandomRandomSelectorFeature();
    public static final Feature<RandomSelectorConfiguration> RANDOM_SELECTOR = new RandomSelectorFeature();
    public static final Feature<SimpleRandomSelectorConfiguration> SIMPLE_RANDOM_SELECTOR = new SimpleRandomSelectorFeature();
    public static final Feature<RandomBooleanSelectorConfiguration> RANDOM_BOOLEAN_SELECTOR = new RandomBooleanSelectorFeature();
    public static final Feature<ReplaceBlockConfiguration> EMERALD_ORE = new ReplaceBlockFeature();
    public static final Feature<LiquidFallConfiguration> LIQUID_FALL = new LiquidFallFeature();
    public static final Feature<FeatureConfiguration> END_PILLAR = new EndPillarFeature();
    public static final Feature<FeatureConfiguration> END_ISLAND = new EndIslandFeature();
    public static final Feature<FeatureConfiguration> CHORUS_PLANT = new ChorusPlantFeature();
    public static final Feature<FeatureConfiguration> END_GATEWAY = new EndGatewayFeature();
    public static final Feature<SeaGrassConfiguration> SEA_GRASS = new SeaGrassFeature();
    public static final Feature<FeatureConfiguration> KELP = new KelpFeature();
    public static final Feature<FeatureConfiguration> CORAL_TREE = new CoralTreeFeature();
    public static final Feature<FeatureConfiguration> CORAL_MUSHROOM = new CoralMushroomFeature();
    public static final Feature<FeatureConfiguration> CORAL_CLAW = new CoralClawFeature();
    public static final Feature<SeaPicleConfiguration> SEA_PICKLE = new SeaPicleFeature();
    public static final Feature<SimpleBlockConfiguration> SIMPLE_BLOCK = new SimpleBlockFeature();
    public static final Map<String, StructureFeature<?>> STRUCTURES = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("Village".toLowerCase(Locale.ROOT), VILLAGE);
        hashMap.put("Mineshaft".toLowerCase(Locale.ROOT), MINESHAFT);
        hashMap.put("Mansion".toLowerCase(Locale.ROOT), MANSION);
        hashMap.put("Jungle_Pyramid".toLowerCase(Locale.ROOT), JUNGLE_TEMPLE);
        hashMap.put("Desert_Pyramid".toLowerCase(Locale.ROOT), DESERT_TEMPLE);
        hashMap.put("Igloo".toLowerCase(Locale.ROOT), IGLOO);
        hashMap.put("Shipwreck".toLowerCase(Locale.ROOT), SHIPWRECK);
        hashMap.put("Swamp_Hut".toLowerCase(Locale.ROOT), WITCH_HUT);
        hashMap.put("Stronghold".toLowerCase(Locale.ROOT), STRONGHOLD);
        hashMap.put("Monument".toLowerCase(Locale.ROOT), OCEAN_MONUMENT);
        hashMap.put("Ocean_Ruin".toLowerCase(Locale.ROOT), OCEAN_RUIN);
        hashMap.put("Fortress".toLowerCase(Locale.ROOT), FORTRESS);
        hashMap.put("EndCity".toLowerCase(Locale.ROOT), END_CITY);
        hashMap.put("Buried_Treasure".toLowerCase(Locale.ROOT), BURIED_TREASURE);
    });
    private final boolean notifyNeighbors;

    public Feature() {
        this(false);
    }

    public Feature(boolean bl) {
        this.notifyNeighbors = bl;
    }

    public abstract boolean place(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, C configuration
    );

    protected void setBlockState(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (this.notifyNeighbors) {
            worldAccess.setBlockState(blockPos, blockState, 3);
        } else {
            worldAccess.setBlockState(blockPos, blockState, 2);
        }
    }

    public List<Biome.SpawnEntry> getSpawnEntries() {
        return DEFAULT_SPAWN_ENTRIES;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "@" + Integer.toHexString(this.hashCode());
    }

    public static boolean isStructureValid(WorldAccess worldAccess, String string, BlockPos blockPos) {
        return STRUCTURES.get(string.toLowerCase(Locale.ROOT)).isValid(worldAccess, blockPos);
    }
}

