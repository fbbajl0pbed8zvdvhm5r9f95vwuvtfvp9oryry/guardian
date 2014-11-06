package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.awt.Color;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.block.SandBlock;
import net.minecraft.block.SandBlock__Variant;
import net.minecraft.block.TallPlantBlock__Type;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.living.mob.MobCategory;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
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
    protected static final Biome__Height DEFAULT_HEIGHT = new Biome__Height(0.1F, 0.2F);
    protected static final Biome__Height RIVER_HEIGHT = new Biome__Height(-0.5F, 0.0F);
    protected static final Biome__Height OCEAN_HEIGHT = new Biome__Height(-1.0F, 0.1F);
    protected static final Biome__Height DEEP_OCEAN_HEIGHT = new Biome__Height(-1.8F, 0.1F);
    protected static final Biome__Height PLAINS_HEIGHT = new Biome__Height(0.125F, 0.05F);
    protected static final Biome__Height TAIGA_HEIGHT = new Biome__Height(0.2F, 0.2F);
    protected static final Biome__Height HILLS_HEIGHT = new Biome__Height(0.45F, 0.3F);
    protected static final Biome__Height PLATEAU_HEIGHT = new Biome__Height(1.5F, 0.025F);
    protected static final Biome__Height EXTREME_HILLS_HEIGHT = new Biome__Height(1.0F, 0.5F);
    protected static final Biome__Height MUSHROOM_SHORE_HEIGHT = new Biome__Height(0.0F, 0.025F);
    protected static final Biome__Height STONE_BEACH_HEIGHT = new Biome__Height(0.1F, 0.8F);
    protected static final Biome__Height MUSHROOM_HEIGHT = new Biome__Height(0.2F, 0.3F);
    protected static final Biome__Height SWAMP_HEIGHT = new Biome__Height(-0.2F, 0.1F);
    private static final Biome[] BY_ID = new Biome[256];
    public static final Set EXPLORABLE = Sets.newHashSet();
    public static final Map BY_NAME = Maps.newHashMap();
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
    protected List monsterEntries;
    protected List passiveEntries;
    protected List waterEntries;
    protected List ambientEntries;
    protected boolean snowy;
    protected boolean rainy;
    public final int id;
    protected TreeFeature tree;
    protected LargeOakTreeFeature largeTree;
    protected SwampTreeFeature swampTree;

    protected Biome(int var1) {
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
        this.id = var1;
        BY_ID[var1] = this;
        this.decorator = this.createDecorator();
        this.passiveEntries.add(new Biome__SpawnEntry(SheepEntity.class, 12, 4, 4));
        this.passiveEntries.add(new Biome__SpawnEntry(RabbitEntity.class, 10, 3, 3));
        this.passiveEntries.add(new Biome__SpawnEntry(PigEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome__SpawnEntry(ChickenEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome__SpawnEntry(CowEntity.class, 8, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(SpiderEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(ZombieEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(SkeletonEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(CreeperEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(SlimeEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(EndermanEntity.class, 10, 1, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(WitchEntity.class, 5, 1, 1));
        this.waterEntries.add(new Biome__SpawnEntry(SquidEntity.class, 10, 4, 4));
        this.ambientEntries.add(new Biome__SpawnEntry(BatEntity.class, 10, 8, 8));
    }

    protected FeatureDecorator createDecorator() {
        return new FeatureDecorator();
    }

    protected Biome setTemperatureAndDownfall(float var1, float var2) {
        if (var1 > 0.1F && var1 < 0.2F) {
            throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
        }

        this.temperature = var1;
        this.downfall = var2;
        return this;
    }

    protected final Biome setHeight(Biome__Height var1) {
        this.baseHeight = var1.baseHeight;
        this.heightVariation = var1.heightModifier;
        return this;
    }

    protected Biome disableRain() {
        this.rainy = false;
        return this;
    }

    public AbstractTreeFeature pickTree(Random var1) {
        return var1.nextInt(10) == 0 ? this.largeTree : this.tree;
    }

    public Feature pickPlant(Random var1) {
        return new TallPlantFeature(TallPlantBlock__Type.GRASS);
    }

    public FlowerBlock__Type getRandomFlower(Random var1, BlockPos var2) {
        return var1.nextInt(3) > 0 ? FlowerBlock__Type.DANDELION : FlowerBlock__Type.POPPY;
    }

    protected Biome setSnowy() {
        this.snowy = true;
        return this;
    }

    protected Biome setName(String var1) {
        this.name = var1;
        return this;
    }

    protected Biome setMutatedColor(int var1) {
        this.mutatedColor = var1;
        return this;
    }

    protected Biome setColor(int var1) {
        this.setColor(var1, false);
        return this;
    }

    protected Biome setBaseColor(int var1) {
        this.baseColor = var1;
        return this;
    }

    protected Biome setColor(int var1, boolean var2) {
        this.biomeColor = var1;
        if (var2) {
            this.baseColor = (var1 & 16711422) >> 1;
        } else {
            this.baseColor = var1;
        }

        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor(float var1) {
        var1 /= 3.0F;
        var1 = MathHelper.clamp(var1, -1.0F, 1.0F);
        return Color.getHSBColor(0.62222224F - var1 * 0.05F, 0.5F + var1 * 0.1F, 1.0F).getRGB();
    }

    public List getSpawnEntries(MobCategory var1) {
        switch (var1) {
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

    public final float getTemperature(BlockPos var1) {
        if (var1.getY() > 64) {
            float var2 = (float)(TEMPERATURE_NOISE.getValue(var1.getX() * 1.0 / 8.0, var1.getZ() * 1.0 / 8.0) * 4.0);
            return this.temperature - (var2 + var1.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.temperature;
        }
    }

    public void decorate(World var1, Random var2, BlockPos var3) {
        this.decorator.decorate(var1, var2, this, var3);
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor(BlockPos var1) {
        double var2 = MathHelper.clamp(this.getTemperature(var1), 0.0F, 1.0F);
        double var4 = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return GrassColors.getColor(var2, var4);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor(BlockPos var1) {
        double var2 = MathHelper.clamp(this.getTemperature(var1), 0.0F, 1.0F);
        double var4 = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return FoliageColors.get(var2, var4);
    }

    public boolean isCold() {
        return this.snowy;
    }

    public void prepareAndBuildSurfaces(World var1, Random var2, BlockStateStorage var3, int var4, int var5, double var6) {
        this.buildSurfaces(var1, var2, var3, var4, var5, var6);
    }

    public final void buildSurfaces(World var1, Random var2, BlockStateStorage var3, int var4, int var5, double var6) {
        byte var8 = 63;
        BlockState var9 = this.surfaceBlock;
        BlockState var10 = this.subsurfaceBlock;
        int var11 = -1;
        int var12 = (int)(var6 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
        int var13 = var4 & 15;
        int var14 = var5 & 15;
        BlockPos__Mutable var15 = new BlockPos__Mutable();

        for (int var16 = 255; var16 >= 0; var16--) {
            if (var16 <= var2.nextInt(5)) {
                var3.set(var14, var16, var13, Blocks.BEDROCK.defaultState());
            } else {
                BlockState var17 = var3.get(var14, var16, var13);
                if (var17.getBlock().getMaterial() == Material.AIR) {
                    var11 = -1;
                } else if (var17.getBlock() == Blocks.STONE) {
                    if (var11 == -1) {
                        if (var12 <= 0) {
                            var9 = null;
                            var10 = Blocks.STONE.defaultState();
                        } else if (var16 >= 59 && var16 <= 64) {
                            var9 = this.surfaceBlock;
                            var10 = this.subsurfaceBlock;
                        }

                        if (var16 < 63 && (var9 == null || var9.getBlock().getMaterial() == Material.AIR)) {
                            if (this.getTemperature(var15.set(var4, var16, var5)) < 0.15F) {
                                var9 = Blocks.ICE.defaultState();
                            } else {
                                var9 = Blocks.WATER.defaultState();
                            }
                        }

                        var11 = var12;
                        if (var16 >= 62) {
                            var3.set(var14, var16, var13, var9);
                        } else if (var16 < 56 - var12) {
                            var9 = null;
                            var10 = Blocks.STONE.defaultState();
                            var3.set(var14, var16, var13, Blocks.GRAVEL.defaultState());
                        } else {
                            var3.set(var14, var16, var13, var10);
                        }
                    } else if (var11 > 0) {
                        var11--;
                        var3.set(var14, var16, var13, var10);
                        if (var11 == 0 && var10.getBlock() == Blocks.SAND) {
                            var11 = var2.nextInt(4) + Math.max(0, var16 - 63);
                            var10 = var10.get(SandBlock.VARIANT) == SandBlock__Variant.RED_SAND
                                ? Blocks.RED_SANDSTONE.defaultState()
                                : Blocks.SANDSTONE.defaultState();
                        }
                    }
                }
            }
        }
    }

    protected Biome mutate() {
        return this.mutate(this.id + 128);
    }

    protected Biome mutate(int var1) {
        return new MutatedBiome(var1, this);
    }

    public Class getType() {
        return this.getClass();
    }

    public boolean is(Biome var1) {
        if (var1 == this) {
            return true;
        } else {
            return var1 == null ? false : this.getType() == var1.getType();
        }
    }

    public Biome__TemperatureCategory getTemperatureCategory() {
        if (this.temperature < 0.2) {
            return Biome__TemperatureCategory.COLD;
        } else {
            return this.temperature < 1.0 ? Biome__TemperatureCategory.MEDIUM : Biome__TemperatureCategory.WARM;
        }
    }

    public static Biome[] getAll() {
        return BY_ID;
    }

    public static Biome byId(int var0) {
        return byId(var0, null);
    }

    public static Biome byId(int var0, Biome var1) {
        if (var0 >= 0 && var0 <= BY_ID.length) {
            Biome var2 = BY_ID[var0];
            return var2 == null ? var1 : var2;
        } else {
            LOGGER.warn("Biome ID is out of bounds: " + var0 + ", defaulting to 0 (Ocean)");
            return OCEAN;
        }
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

        for (Biome var3 : BY_ID) {
            if (var3 != null) {
                if (BY_NAME.containsKey(var3.name)) {
                    throw new Error("Biome \"" + var3.name + "\" is defined as both ID " + ((Biome)BY_NAME.get(var3.name)).id + " and " + var3.id);
                }

                BY_NAME.put(var3.name, var3);
                if (var3.id < 128) {
                    EXPLORABLE.add(var3);
                }
            }
        }

        EXPLORABLE.remove(HELL);
        EXPLORABLE.remove(THE_END);
        EXPLORABLE.remove(FROZEN_OCEAN);
        EXPLORABLE.remove(EXTREME_HILLS_EDGE);
        TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(1234L), 1);
        FOLIAGE_NOISE = new PerlinSimplexNoise(new Random(2345L), 1);
        DOUBLE_PLANT = new DoublePlantFeature();
    }
}

