package net.minecraft.world.biome;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.mob.MobCategory;
import net.minecraft.entity.mob.ambient.BatEntity;
import net.minecraft.entity.mob.monster.CreeperEntity;
import net.minecraft.entity.mob.monster.EndermanEntity;
import net.minecraft.entity.mob.monster.SkeletonEntity;
import net.minecraft.entity.mob.monster.SlimeEntity;
import net.minecraft.entity.mob.monster.SpiderEntity;
import net.minecraft.entity.mob.monster.ZombieEntity;
import net.minecraft.entity.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.mob.passive.animal.CowEntity;
import net.minecraft.entity.mob.passive.animal.PigEntity;
import net.minecraft.entity.mob.passive.animal.SheepEntity;
import net.minecraft.entity.mob.water.SquidEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.LargeOakTreeFeature;
import net.minecraft.world.gen.feature.SwampTreeFeature;
import net.minecraft.world.gen.feature.TallPlantFeature;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;

public abstract class Biome {
    public static final Biome[] BY_ID = new Biome[256];
    public static final Biome OCEAN = new OceanBiome(0).setBaseColor(112).setName("Ocean").setHeight(-1.0F, 0.4F);
    public static final Biome PLAINS = new StoneBeachBiome(1).setBaseColor(9286496).setName("Plains").setTemperatureAndDownfall(0.8F, 0.4F);
    public static final Biome DESERT = new DesertBiome(2)
        .setBaseColor(16421912)
        .setName("Desert")
        .disableRain()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .setHeight(0.1F, 0.2F);
    public static final Biome EXTREME_HILLS = new ExtremeHillsBiome(3)
        .setBaseColor(6316128)
        .setName("Extreme Hills")
        .setHeight(0.3F, 1.5F)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome FOREST = new ForestBiome(4).setBaseColor(353825).setName("Forest").setMutatedColor(5159473).setTemperatureAndDownfall(0.7F, 0.8F);
    public static final Biome TAIGA = new TaigaBiome(5)
        .setBaseColor(747097)
        .setName("Taiga")
        .setMutatedColor(5159473)
        .setSnowy()
        .setTemperatureAndDownfall(0.05F, 0.8F)
        .setHeight(0.1F, 0.4F);
    public static final Biome SWAMPLAND = new SwampBiome(6)
        .setBaseColor(522674)
        .setName("Swampland")
        .setMutatedColor(9154376)
        .setHeight(-0.2F, 0.1F)
        .setTemperatureAndDownfall(0.8F, 0.9F);
    public static final Biome RIVER = new RiverBiome(7).setBaseColor(255).setName("River").setHeight(-0.5F, 0.0F);
    public static final Biome HELL = new HellBiome(8).setBaseColor(16711680).setName("Hell").disableRain().setTemperatureAndDownfall(2.0F, 0.0F);
    public static final Biome THE_END = new TheEndBiome(9).setBaseColor(8421631).setName("Sky").disableRain();
    public static final Biome FROZEN_OCEAN = new OceanBiome(10)
        .setBaseColor(9474208)
        .setName("FrozenOcean")
        .setSnowy()
        .setHeight(-1.0F, 0.5F)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome FROZEN_RIVER = new RiverBiome(11)
        .setBaseColor(10526975)
        .setName("FrozenRiver")
        .setSnowy()
        .setHeight(-0.5F, 0.0F)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome ICE_PLAINS = new IceBiome(12).setBaseColor(16777215).setName("Ice Plains").setSnowy().setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome ICE_MOUNTAINS = new IceBiome(13)
        .setBaseColor(10526880)
        .setName("Ice Mountains")
        .setSnowy()
        .setHeight(0.3F, 1.3F)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome MUSHROOM_ISLAND = new MushroomBiome(14)
        .setBaseColor(16711935)
        .setName("MushroomIsland")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .setHeight(0.2F, 1.0F);
    public static final Biome MUSHROOM_ISLAND_SHORE = new MushroomBiome(15)
        .setBaseColor(10486015)
        .setName("MushroomIslandShore")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .setHeight(-1.0F, 0.1F);
    public static final Biome BEACH = new BeachBiome(16).setBaseColor(16440917).setName("Beach").setTemperatureAndDownfall(0.8F, 0.4F).setHeight(0.0F, 0.1F);
    public static final Biome DESERT_HILLS = new DesertBiome(17)
        .setBaseColor(13786898)
        .setName("DesertHills")
        .disableRain()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .setHeight(0.3F, 0.8F);
    public static final Biome FOREST_HILLS = new ForestBiome(18)
        .setBaseColor(2250012)
        .setName("ForestHills")
        .setMutatedColor(5159473)
        .setTemperatureAndDownfall(0.7F, 0.8F)
        .setHeight(0.3F, 0.7F);
    public static final Biome TAIGA_HILLS = new TaigaBiome(19)
        .setBaseColor(1456435)
        .setName("TaigaHills")
        .setSnowy()
        .setMutatedColor(5159473)
        .setTemperatureAndDownfall(0.05F, 0.8F)
        .setHeight(0.3F, 0.8F);
    public static final Biome EXTREME_HILLS_EDGE = new ExtremeHillsBiome(20)
        .setBaseColor(7501978)
        .setName("Extreme Hills Edge")
        .setHeight(0.2F, 0.8F)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome JUNGLE = new JungleBiome(21)
        .setBaseColor(5470985)
        .setName("Jungle")
        .setMutatedColor(5470985)
        .setTemperatureAndDownfall(1.2F, 0.9F)
        .setHeight(0.2F, 0.4F);
    public static final Biome JUNGLE_HILLS = new JungleBiome(22)
        .setBaseColor(2900485)
        .setName("JungleHills")
        .setMutatedColor(5470985)
        .setTemperatureAndDownfall(1.2F, 0.9F)
        .setHeight(1.8F, 0.5F);
    public String name;
    public int baseColor;
    public byte surfaceBlock;
    public byte subsurfaceBlock;
    public int mutatedColor;
    public float baseHeight;
    public float heightVariation;
    public float temperature;
    public float downfall;
    public int waterFogColor;
    public FeatureDecorator decorator;
    protected List<Biome__SpawnEntry> monsterEntries;
    protected List<Biome__SpawnEntry> passiveEntries;
    protected List<Biome__SpawnEntry> waterEntries;
    protected List<Biome__SpawnEntry> ambientEntries;
    private boolean snowy;
    private boolean rainy;
    public final int id;
    protected TreeFeature tree;
    protected LargeOakTreeFeature largeTree;
    protected BirchTreeFeature spruceTree;
    protected SwampTreeFeature swampTree;

    protected Biome(int var1) {
        this.surfaceBlock = (byte)Block.GRASS.id;
        this.subsurfaceBlock = (byte)Block.DIRT.id;
        this.mutatedColor = 5169201;
        this.baseHeight = 0.1F;
        this.heightVariation = 0.3F;
        this.temperature = 0.5F;
        this.downfall = 0.5F;
        this.waterFogColor = 16777215;
        this.monsterEntries = new ArrayList<>();
        this.passiveEntries = new ArrayList<>();
        this.waterEntries = new ArrayList<>();
        this.ambientEntries = new ArrayList<>();
        this.rainy = true;
        this.tree = new TreeFeature(false);
        this.largeTree = new LargeOakTreeFeature(false);
        this.spruceTree = new BirchTreeFeature(false);
        this.swampTree = new SwampTreeFeature();
        this.id = var1;
        BY_ID[var1] = this;
        this.decorator = this.createDecorator();
        this.passiveEntries.add(new Biome__SpawnEntry(SheepEntity.class, 12, 4, 4));
        this.passiveEntries.add(new Biome__SpawnEntry(PigEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome__SpawnEntry(ChickenEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome__SpawnEntry(CowEntity.class, 8, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(SpiderEntity.class, 10, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(ZombieEntity.class, 10, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(SkeletonEntity.class, 10, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(CreeperEntity.class, 10, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(SlimeEntity.class, 10, 4, 4));
        this.monsterEntries.add(new Biome__SpawnEntry(EndermanEntity.class, 1, 1, 4));
        this.waterEntries.add(new Biome__SpawnEntry(SquidEntity.class, 10, 4, 4));
        this.ambientEntries.add(new Biome__SpawnEntry(BatEntity.class, 10, 8, 8));
    }

    protected FeatureDecorator createDecorator() {
        return new FeatureDecorator(this);
    }

    private Biome setTemperatureAndDownfall(float var1, float var2) {
        if (var1 > 0.1F && var1 < 0.2F) {
            throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
        }

        this.temperature = var1;
        this.downfall = var2;
        return this;
    }

    private Biome setHeight(float var1, float var2) {
        this.baseHeight = var1;
        this.heightVariation = var2;
        return this;
    }

    private Biome disableRain() {
        this.rainy = false;
        return this;
    }

    public Feature pickTree(Random var1) {
        return var1.nextInt(10) == 0 ? this.largeTree : this.tree;
    }

    public Feature pickPlant(Random var1) {
        return new TallPlantFeature(Block.TALLGRASS.id, 1);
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

    protected Biome setBaseColor(int var1) {
        this.baseColor = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor(float var1) {
        var1 /= 3.0F;
        if (var1 < -1.0F) {
            var1 = -1.0F;
        }

        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        return Color.getHSBColor(0.62222224F - var1 * 0.05F, 0.5F + var1 * 0.1F, 1.0F).getRGB();
    }

    public List<Biome__SpawnEntry> getSpawnEntries(MobCategory var1) {
        if (var1 == MobCategory.MONSTER) {
            return this.monsterEntries;
        } else if (var1 == MobCategory.CREATURE) {
            return this.passiveEntries;
        } else if (var1 == MobCategory.WATER_CREATURE) {
            return this.waterEntries;
        } else {
            return var1 == MobCategory.AMBIENT ? this.ambientEntries : null;
        }
    }

    public boolean isSnowy() {
        return this.snowy;
    }

    public boolean isRainy() {
        return this.snowy ? false : this.rainy;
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

    public final int getScaledTemperature() {
        return (int)(this.temperature * 65536.0F);
    }

    public final float getTemperature() {
        return this.temperature;
    }

    @Environment(EnvType.CLIENT)
    public final float getDownfall() {
        return this.downfall;
    }

    public void decorate(World var1, Random var2, int var3, int var4) {
        this.decorator.decorate(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor() {
        double var1 = MathHelper.clamp(this.getTemperature(), 0.0F, 1.0F);
        double var3 = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return GrassColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor() {
        double var1 = MathHelper.clamp(this.getTemperature(), 0.0F, 1.0F);
        double var3 = MathHelper.clamp(this.getDownfall(), 0.0F, 1.0F);
        return FoliageColors.get(var1, var3);
    }
}

