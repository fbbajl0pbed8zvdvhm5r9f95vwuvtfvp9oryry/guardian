package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.DoublePlantFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.SwampTreeFeature;
import net.minecraft.world.gen.feature.TallPlantFeature;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Biome {
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final BlockState STONE = Blocks.STONE.defaultState();
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState BEDROCK = Blocks.BEDROCK.defaultState();
    protected static final BlockState GRAVEL = Blocks.GRAVEL.defaultState();
    protected static final BlockState RED_SANDSTONE = Blocks.RED_SANDSTONE.defaultState();
    protected static final BlockState SANDSTONE = Blocks.SANDSTONE.defaultState();
    protected static final BlockState ICE = Blocks.ICE.defaultState();
    protected static final BlockState WATER = Blocks.WATER.defaultState();
    protected static final Biome.Height DEFAULT_HEIGHT = new Biome.Height(0.1F, 0.2F);
    protected static final Biome.Height RIVER_HEIGHT = new Biome.Height(-0.5F, 0.0F);
    protected static final Biome.Height OCEAN_HEIGHT = new Biome.Height(-1.0F, 0.1F);
    protected static final Biome.Height DEEP_OCEAN_HEIGHT = new Biome.Height(-1.8F, 0.1F);
    protected static final Biome.Height PLAINS_HEIGHT = new Biome.Height(0.125F, 0.05F);
    protected static final Biome.Height TAIGA_HEIGHT = new Biome.Height(0.2F, 0.2F);
    protected static final Biome.Height HILLS_HEIGHT = new Biome.Height(0.45F, 0.3F);
    protected static final Biome.Height PLATEAU_HEIGHT = new Biome.Height(1.5F, 0.025F);
    protected static final Biome.Height EXTREME_HILLS_HEIGHT = new Biome.Height(1.0F, 0.5F);
    protected static final Biome.Height MUSHROOM_SHORE_HEIGHT = new Biome.Height(0.0F, 0.025F);
    protected static final Biome.Height STONE_BEACH_HEIGHT = new Biome.Height(0.1F, 0.8F);
    protected static final Biome.Height MUSHROOM_HEIGHT = new Biome.Height(0.2F, 0.3F);
    protected static final Biome.Height SWAMP_HEIGHT = new Biome.Height(-0.2F, 0.1F);
    private static final Biome[] BY_ID = new Biome[256];
    public static final Set<Biome> EXPLORABLE = Sets.newHashSet();
    public static final Map<String, Biome> BY_NAME = Maps.newHashMap();
    public static final Biome OCEAN = new OceanBiome(0).setColor(112).setName("Ocean").setHeight(OCEAN_HEIGHT);
    public static final Biome PLAINS = new PlainsBiome(1).setColor(9286496).setName("Plains");
    public static final Biome DESERT = new DesertBiome(2)
        .setColor(16421912)
        .setName("Desert")
        .disableRain()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .setHeight(PLAINS_HEIGHT);
    public static final Biome EXTREME_HILLS = new ExtremeHillsBiome(3, false)
        .setColor(6316128)
        .setName("Extreme Hills")
        .setHeight(EXTREME_HILLS_HEIGHT)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome FOREST = new ForestBiome(4, 0).setColor(353825).setName("Forest");
    public static final Biome TAIGA = new TaigaBiome(5, 0)
        .setColor(747097)
        .setName("Taiga")
        .setMutatedColor(5159473)
        .setTemperatureAndDownfall(0.25F, 0.8F)
        .setHeight(TAIGA_HEIGHT);
    public static final Biome SWAMPLAND = new SwampBiome(6)
        .setColor(522674)
        .setName("Swampland")
        .setMutatedColor(9154376)
        .setHeight(SWAMP_HEIGHT)
        .setTemperatureAndDownfall(0.8F, 0.9F);
    public static final Biome RIVER = new RiverBiome(7).setColor(255).setName("River").setHeight(RIVER_HEIGHT);
    public static final Biome HELL = new HellBiome(8).setColor(16711680).setName("Hell").disableRain().setTemperatureAndDownfall(2.0F, 0.0F);
    public static final Biome THE_END = new TheEndBiome(9).setColor(8421631).setName("The End").disableRain();
    public static final Biome FROZEN_OCEAN = new OceanBiome(10)
        .setColor(9474208)
        .setName("FrozenOcean")
        .setSnowy()
        .setHeight(OCEAN_HEIGHT)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome FROZEN_RIVER = new RiverBiome(11)
        .setColor(10526975)
        .setName("FrozenRiver")
        .setSnowy()
        .setHeight(RIVER_HEIGHT)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome ICE_PLAINS = new IceBiome(12, false)
        .setColor(16777215)
        .setName("Ice Plains")
        .setSnowy()
        .setTemperatureAndDownfall(0.0F, 0.5F)
        .setHeight(PLAINS_HEIGHT);
    public static final Biome ICE_MOUNTAINS = new IceBiome(13, false)
        .setColor(10526880)
        .setName("Ice Mountains")
        .setSnowy()
        .setHeight(HILLS_HEIGHT)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome MUSHROOM_ISLAND = new MushroomBiome(14)
        .setColor(16711935)
        .setName("MushroomIsland")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .setHeight(MUSHROOM_HEIGHT);
    public static final Biome MUSHROOM_ISLAND_SHORE = new MushroomBiome(15)
        .setColor(10486015)
        .setName("MushroomIslandShore")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .setHeight(MUSHROOM_SHORE_HEIGHT);
    public static final Biome BEACH = new BeachBiome(16)
        .setColor(16440917)
        .setName("Beach")
        .setTemperatureAndDownfall(0.8F, 0.4F)
        .setHeight(MUSHROOM_SHORE_HEIGHT);
    public static final Biome DESERT_HILLS = new DesertBiome(17)
        .setColor(13786898)
        .setName("DesertHills")
        .disableRain()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .setHeight(HILLS_HEIGHT);
    public static final Biome FOREST_HILLS = new ForestBiome(18, 0).setColor(2250012).setName("ForestHills").setHeight(HILLS_HEIGHT);
    public static final Biome TAIGA_HILLS = new TaigaBiome(19, 0)
        .setColor(1456435)
        .setName("TaigaHills")
        .setMutatedColor(5159473)
        .setTemperatureAndDownfall(0.25F, 0.8F)
        .setHeight(HILLS_HEIGHT);
    public static final Biome EXTREME_HILLS_EDGE = new ExtremeHillsBiome(20, true)
        .setColor(7501978)
        .setName("Extreme Hills Edge")
        .setHeight(EXTREME_HILLS_HEIGHT.diminish())
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome JUNGLE = new JungleBiome(21, false)
        .setColor(5470985)
        .setName("Jungle")
        .setMutatedColor(5470985)
        .setTemperatureAndDownfall(0.95F, 0.9F);
    public static final Biome JUNGLE_HILLS = new JungleBiome(22, false)
        .setColor(2900485)
        .setName("JungleHills")
        .setMutatedColor(5470985)
        .setTemperatureAndDownfall(0.95F, 0.9F)
        .setHeight(HILLS_HEIGHT);
    public static final Biome JUNGLE_EDGE = new JungleBiome(23, true)
        .setColor(6458135)
        .setName("JungleEdge")
        .setMutatedColor(5470985)
        .setTemperatureAndDownfall(0.95F, 0.8F);
    public static final Biome DEEP_OCEAN = new OceanBiome(24).setColor(48).setName("Deep Ocean").setHeight(DEEP_OCEAN_HEIGHT);
    public static final Biome STONE_BEACH = new StoneBeachBiome(25)
        .setColor(10658436)
        .setName("Stone Beach")
        .setTemperatureAndDownfall(0.2F, 0.3F)
        .setHeight(STONE_BEACH_HEIGHT);
    public static final Biome COLD_BEACH = new BeachBiome(26)
        .setColor(16445632)
        .setName("Cold Beach")
        .setTemperatureAndDownfall(0.05F, 0.3F)
        .setHeight(MUSHROOM_SHORE_HEIGHT)
        .setSnowy();
    public static final Biome BIRCH_FOREST = new ForestBiome(27, 2).setName("Birch Forest").setColor(3175492);
    public static final Biome BIRCH_FOREST_HILLS = new ForestBiome(28, 2).setName("Birch Forest Hills").setColor(2055986).setHeight(HILLS_HEIGHT);
    public static final Biome ROOFED_FOREST = new ForestBiome(29, 3).setColor(4215066).setName("Roofed Forest");
    public static final Biome COLD_TAIGA = new TaigaBiome(30, 0)
        .setColor(3233098)
        .setName("Cold Taiga")
        .setMutatedColor(5159473)
        .setSnowy()
        .setTemperatureAndDownfall(-0.5F, 0.4F)
        .setHeight(TAIGA_HEIGHT)
        .setBaseColor(16777215);
    public static final Biome COLD_TAIGA_HILLS = new TaigaBiome(31, 0)
        .setColor(2375478)
        .setName("Cold Taiga Hills")
        .setMutatedColor(5159473)
        .setSnowy()
        .setTemperatureAndDownfall(-0.5F, 0.4F)
        .setHeight(HILLS_HEIGHT)
        .setBaseColor(16777215);
    public static final Biome MEGA_TAIGA = new TaigaBiome(32, 1)
        .setColor(5858897)
        .setName("Mega Taiga")
        .setMutatedColor(5159473)
        .setTemperatureAndDownfall(0.3F, 0.8F)
        .setHeight(TAIGA_HEIGHT);
    public static final Biome MEGA_TAIGA_HILLS = new TaigaBiome(33, 1)
        .setColor(4542270)
        .setName("Mega Taiga Hills")
        .setMutatedColor(5159473)
        .setTemperatureAndDownfall(0.3F, 0.8F)
        .setHeight(HILLS_HEIGHT);
    public static final Biome EXTREME_HILLS_PLUS = new ExtremeHillsBiome(34, true)
        .setColor(5271632)
        .setName("Extreme Hills+")
        .setHeight(EXTREME_HILLS_HEIGHT)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome SAVANNA = new SavannaBiome(35)
        .setColor(12431967)
        .setName("Savanna")
        .setTemperatureAndDownfall(1.2F, 0.0F)
        .disableRain()
        .setHeight(PLAINS_HEIGHT);
    public static final Biome SAVANNA_PLATEAU = new SavannaBiome(36)
        .setColor(10984804)
        .setName("Savanna Plateau")
        .setTemperatureAndDownfall(1.0F, 0.0F)
        .disableRain()
        .setHeight(PLATEAU_HEIGHT);
    public static final Biome MESA = new MesaBiome(37, false, false).setColor(14238997).setName("Mesa");
    public static final Biome MESA_PLATEAU_F = new MesaBiome(38, false, true).setColor(11573093).setName("Mesa Plateau F").setHeight(PLATEAU_HEIGHT);
    public static final Biome MESA_PLATEAU = new MesaBiome(39, false, false).setColor(13274213).setName("Mesa Plateau").setHeight(PLATEAU_HEIGHT);
    public static final Biome VOID = new VoidBiome(127).setColor(0).setName("The Void").disableRain();
    public static final Biome DEFAULT = OCEAN;
    protected static final PerlinSimplexNoise TEMPERATURE_NOISE;
    protected static final PerlinSimplexNoise FOLIAGE_NOISE;
    protected static final DoublePlantFeature DOUBLE_PLANT;
    public String name;
    public int biomeColor;
    public int baseColor;
    public BlockState surfaceBlock = Blocks.GRASS.defaultState();
    public BlockState subsurfaceBlock = Blocks.DIRT.defaultState();
    public int mutatedColor = 5169201;
    public float baseHeight;
    public float heightVariation;
    public float temperature;
    public float downfall;
    public int waterFogColor;
    public FeatureDecorator decorator;
    protected List<Biome.SpawnEntry> monsterEntries;
    protected List<Biome.SpawnEntry> passiveEntries;
    protected List<Biome.SpawnEntry> waterEntries;
    protected List<Biome.SpawnEntry> ambientEntries;
    protected boolean snowy;
    protected boolean rainy;
    public final int id;
    protected TreeFeature tree;
    protected LargeOakTreeFeature largeTree;
    protected SwampTreeFeature swampTree;

    protected Biome(int i) {
        this.baseHeight = DEFAULT_HEIGHT.baseHeight;
        this.heightVariation = DEFAULT_HEIGHT.heightModifier;
        this.temperature = 0.5F;
        this.downfall = 0.5F;
        this.waterFogColor = 16777215;
        this.monsterEntries = Lists.newArrayList();
        this.passiveEntries = Lists.newArrayList();
        this.waterEntries = Lists.newArrayList();
        this.ambientEntries = Lists.newArrayList();
        this.rainy = true;
        this.tree = new TreeFeature(false);
        this.largeTree = new LargeOakTreeFeature(false);
        this.swampTree = new SwampTreeFeature();
        this.id = i;
        BY_ID[i] = this;
        this.decorator = this.createDecorator();
        this.passiveEntries.add(new Biome.SpawnEntry(SheepEntity.class, 12, 4, 4));
        this.passiveEntries.add(new Biome.SpawnEntry(RabbitEntity.class, 10, 3, 3));
        this.passiveEntries.add(new Biome.SpawnEntry(PigEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome.SpawnEntry(ChickenEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome.SpawnEntry(CowEntity.class, 8, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(SpiderEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(ZombieEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(SkeletonEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(CreeperEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(SlimeEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(EndermanEntity.class, 10, 1, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(WitchEntity.class, 5, 1, 1));
        this.waterEntries.add(new Biome.SpawnEntry(SquidEntity.class, 10, 4, 4));
        this.ambientEntries.add(new Biome.SpawnEntry(BatEntity.class, 10, 8, 8));
    }

    protected FeatureDecorator createDecorator() {
        return new FeatureDecorator();
    }

    protected Biome setTemperatureAndDownfall(float f, float g) {
        if (f > 0.1F && f < 0.2F) {
            throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
        }

        this.temperature = f;
        this.downfall = g;
        return this;
    }

    protected final Biome setHeight(Biome.Height height) {
        this.baseHeight = height.baseHeight;
        this.heightVariation = height.heightModifier;
        return this;
    }

    protected Biome disableRain() {
        this.rainy = false;
        return this;
    }

    public AbstractTreeFeature pickTree(Random random) {
        return random.nextInt(10) == 0 ? this.largeTree : this.tree;
    }

    public Feature pickPlant(Random random) {
        return new TallPlantFeature(TallPlantBlock.Type.GRASS);
    }

    public FlowerBlock.Type getRandomFlower(Random random, BlockPos blockPos) {
        return random.nextInt(3) > 0 ? FlowerBlock.Type.DANDELION : FlowerBlock.Type.POPPY;
    }

    protected Biome setSnowy() {
        this.snowy = true;
        return this;
    }

    protected Biome setName(String string) {
        this.name = string;
        return this;
    }

    protected Biome setMutatedColor(int i) {
        this.mutatedColor = i;
        return this;
    }

    protected Biome setColor(int i) {
        this.setColor(i, false);
        return this;
    }

    protected Biome setBaseColor(int i) {
        this.baseColor = i;
        return this;
    }

    protected Biome setColor(int i, boolean bl) {
        this.biomeColor = i;
        if (bl) {
            this.baseColor = (i & 16711422) >> 1;
        } else {
            this.baseColor = i;
        }

        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor(float f) {
        f /= 3.0F;
        f = MathHelper.clamp(f, -1.0F, 1.0F);
        return MathHelper.toRgb(0.62222224F - f * 0.05F, 0.5F + f * 0.1F, 1.0F);
    }

    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory) {
        switch (mobCategory) {
            case MONSTER:
                return this.monsterEntries;
            case CREATURE:
                return this.passiveEntries;
            case WATER_CREATURE:
                return this.waterEntries;
            case AMBIENT:
                return this.ambientEntries;
            default:
                return Collections.emptyList();
        }
    }

    public boolean isSnowy() {
        return this.isCold();
    }

    public boolean isRainy() {
        return this.isCold() ? false : this.rainy;
    }

    public boolean isHumid() {
        return this.downfall > 0.85F;
    }

    public float getAnimalSpawnChance() {
        return 0.1F;
    }

    public final int getScaledDownfall() {
        return (int)(this.downfall * 65536.0F);
    }

    @Environment(EnvType.CLIENT)
    public final float getDownfall() {
        return this.downfall;
    }

    public final float getTemperature(BlockPos blockPos) {
        if (blockPos.getY() > 64) {
            float f = (float)(TEMPERATURE_NOISE.getValue(blockPos.getX() * 1.0 / 8.0, blockPos.getZ() * 1.0 / 8.0) * 4.0);
            return this.temperature - (f + blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.temperature;
        }
    }

    public void decorate(World world, Random random, BlockPos blockPos) {
        this.decorator.decorate(world, random, this, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor(BlockPos blockPos) {
        double d = MathHelper.clamp(this.getTemperature(blockPos), 0.0F, 1.0F);
        double e = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return GrassColors.getColor(d, e);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor(BlockPos blockPos) {
        double d = MathHelper.clamp(this.getTemperature(blockPos), 0.0F, 1.0F);
        double e = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return FoliageColors.get(d, e);
    }

    public boolean isCold() {
        return this.snowy;
    }

    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        this.buildSurfaces(world, random, blockStateStorage, i, j, d);
    }

    public final void buildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        int k = world.getSeaLevel();
        BlockState blockState = this.surfaceBlock;
        BlockState blockState2 = this.subsurfaceBlock;
        int l = -1;
        int m = (int)(d / 3.0 + 3.0 + random.nextDouble() * 0.25);
        int n = i & 15;
        int o = j & 15;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int p = 255; p >= 0; p--) {
            if (p <= random.nextInt(5)) {
                blockStateStorage.set(o, p, n, BEDROCK);
            } else {
                BlockState blockState3 = blockStateStorage.get(o, p, n);
                if (blockState3.getMaterial() == Material.AIR) {
                    l = -1;
                } else if (blockState3.getBlock() == Blocks.STONE) {
                    if (l == -1) {
                        if (m <= 0) {
                            blockState = AIR;
                            blockState2 = STONE;
                        } else if (p >= k - 4 && p <= k + 1) {
                            blockState = this.surfaceBlock;
                            blockState2 = this.subsurfaceBlock;
                        }

                        if (p < k && (blockState == null || blockState.getMaterial() == Material.AIR)) {
                            if (this.getTemperature(mutable.set(i, p, j)) < 0.15F) {
                                blockState = ICE;
                            } else {
                                blockState = WATER;
                            }
                        }

                        l = m;
                        if (p >= k - 1) {
                            blockStateStorage.set(o, p, n, blockState);
                        } else if (p < k - 7 - m) {
                            blockState = AIR;
                            blockState2 = STONE;
                            blockStateStorage.set(o, p, n, GRAVEL);
                        } else {
                            blockStateStorage.set(o, p, n, blockState2);
                        }
                    } else if (l > 0) {
                        l--;
                        blockStateStorage.set(o, p, n, blockState2);
                        if (l == 0 && blockState2.getBlock() == Blocks.SAND) {
                            l = random.nextInt(4) + Math.max(0, p - 63);
                            blockState2 = blockState2.get(SandBlock.VARIANT) == SandBlock.Variant.RED_SAND ? RED_SANDSTONE : SANDSTONE;
                        }
                    }
                }
            }
        }
    }

    protected Biome mutate() {
        return this.mutate(this.id + 128);
    }

    protected Biome mutate(int i) {
        return new MutatedBiome(i, this);
    }

    public Class<? extends Biome> getType() {
        return (Class<? extends Biome>)this.getClass();
    }

    public boolean is(Biome biome) {
        if (biome == this) {
            return true;
        } else {
            return biome == null ? false : this.getType() == biome.getType();
        }
    }

    public Biome.TemperatureCategory getTemperatureCategory() {
        if (this.temperature < 0.2) {
            return Biome.TemperatureCategory.COLD;
        } else {
            return this.temperature < 1.0 ? Biome.TemperatureCategory.MEDIUM : Biome.TemperatureCategory.WARM;
        }
    }

    public static Biome[] getAll() {
        return BY_ID;
    }

    public static Biome byId(int i) {
        return byId(i, null);
    }

    public static Biome byId(int i, Biome biome) {
        if (i >= 0 && i <= BY_ID.length) {
            Biome biome2 = BY_ID[i];
            return biome2 == null ? biome : biome2;
        } else {
            LOGGER.warn("Biome ID is out of bounds: " + i + ", defaulting to 0 (Ocean)");
            return OCEAN;
        }
    }

    public boolean isValidSpawnBiome() {
        return false;
    }

    static {
        PLAINS.mutate();
        DESERT.mutate();
        FOREST.mutate();
        TAIGA.mutate();
        SWAMPLAND.mutate();
        ICE_PLAINS.mutate();
        JUNGLE.mutate();
        JUNGLE_EDGE.mutate();
        COLD_TAIGA.mutate();
        SAVANNA.mutate();
        SAVANNA_PLATEAU.mutate();
        MESA.mutate();
        MESA_PLATEAU_F.mutate();
        MESA_PLATEAU.mutate();
        BIRCH_FOREST.mutate();
        BIRCH_FOREST_HILLS.mutate();
        ROOFED_FOREST.mutate();
        MEGA_TAIGA.mutate();
        EXTREME_HILLS.mutate();
        EXTREME_HILLS_PLUS.mutate();
        MEGA_TAIGA.mutate(MEGA_TAIGA_HILLS.id + 128).setName("Redwood Taiga Hills M");

        for (Biome biome : BY_ID) {
            if (biome != null) {
                if (BY_NAME.containsKey(biome.name)) {
                    throw new Error("Biome \"" + biome.name + "\" is defined as both ID " + BY_NAME.get(biome.name).id + " and " + biome.id);
                }

                BY_NAME.put(biome.name, biome);
                if (biome.id < 128) {
                    EXPLORABLE.add(biome);
                }
            }
        }

        EXPLORABLE.remove(HELL);
        EXPLORABLE.remove(THE_END);
        EXPLORABLE.remove(FROZEN_OCEAN);
        EXPLORABLE.remove(EXTREME_HILLS_EDGE);
        EXPLORABLE.remove(VOID);
        TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(1234L), 1);
        FOLIAGE_NOISE = new PerlinSimplexNoise(new Random(2345L), 1);
        DOUBLE_PLANT = new DoublePlantFeature();
    }

    public static class Height {
        public float baseHeight;
        public float heightModifier;

        public Height(float f, float g) {
            this.baseHeight = f;
            this.heightModifier = g;
        }

        public Biome.Height diminish() {
            return new Biome.Height(this.baseHeight * 0.8F, this.heightModifier * 0.6F);
        }
    }

    public static class SpawnEntry extends WeightedPicker.Entry {
        public Class<? extends MobEntity> type;
        public int minGroupSize;
        public int maxGroupSize;

        public SpawnEntry(Class<? extends MobEntity> class_, int i, int j, int k) {
            super(i);
            this.type = class_;
            this.minGroupSize = j;
            this.maxGroupSize = k;
        }

        @Override
        public String toString() {
            return this.type.getSimpleName() + "*(" + this.minGroupSize + "-" + this.maxGroupSize + "):" + this.weight;
        }
    }

    public enum TemperatureCategory {
        OCEAN,
        COLD,
        MEDIUM,
        WARM;
    }
}

