package net.minecraft.world.biome;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BigTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.OakTreeFeature;
import net.minecraft.world.gen.feature.TallGrassFeature;

public abstract class Biome {
    public static final Biome[] BIOMES = new Biome[256];
    public static final Biome OCEAN = new OceanBiome(0).method_3827(112).setName("Ocean").method_3826(-1.0F, 0.4F);
    public static final Biome PLAINS = new PlainsBiome(1).method_3827(9286496).setName("Plains").setTemperatureAndDownfall(0.8F, 0.4F);
    public static final Biome DESERT = new DesertBiome(2)
        .method_3827(16421912)
        .setName("Desert")
        .method_3839()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .method_3826(0.1F, 0.2F);
    public static final Biome EXTREME_HILLS = new ExtremeHillsBiome(3)
        .method_3827(6316128)
        .setName("Extreme Hills")
        .method_3826(0.3F, 1.5F)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome FOREST = new ForestBiome(4).method_3827(353825).setName("Forest").method_3820(5159473).setTemperatureAndDownfall(0.7F, 0.8F);
    public static final Biome TAIGA = new TaigaBiome(5)
        .method_3827(747097)
        .setName("Taiga")
        .method_3820(5159473)
        .setMutated()
        .setTemperatureAndDownfall(0.05F, 0.8F)
        .method_3826(0.1F, 0.4F);
    public static final Biome SWAMPLAND = new SwampBiome(6)
        .method_3827(522674)
        .setName("Swampland")
        .method_3820(9154376)
        .method_3826(-0.2F, 0.1F)
        .setTemperatureAndDownfall(0.8F, 0.9F);
    public static final Biome RIVER = new RiverBiome(7).method_3827(255).setName("River").method_3826(-0.5F, 0.0F);
    public static final Biome HELL = new NetherBiome(8).method_3827(16711680).setName("Hell").method_3839().setTemperatureAndDownfall(2.0F, 0.0F);
    public static final Biome THE_END = new EndBiome(9).method_3827(8421631).setName("Sky").method_3839();
    public static final Biome FROZEN_OCEAN = new OceanBiome(10)
        .method_3827(9474208)
        .setName("FrozenOcean")
        .setMutated()
        .method_3826(-1.0F, 0.5F)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome FROZEN_RIVER = new RiverBiome(11)
        .method_3827(10526975)
        .setName("FrozenRiver")
        .setMutated()
        .method_3826(-0.5F, 0.0F)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome ICE_PLAINS = new IceBiome(12).method_3827(16777215).setName("Ice Plains").setMutated().setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome ICE_MOUNTAINS = new IceBiome(13)
        .method_3827(10526880)
        .setName("Ice Mountains")
        .setMutated()
        .method_3826(0.3F, 1.3F)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome MUSHROOM_ISLAND = new MushroomBiome(14)
        .method_3827(16711935)
        .setName("MushroomIsland")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .method_3826(0.2F, 1.0F);
    public static final Biome MUSHROOM_ISLAND_SHORE = new MushroomBiome(15)
        .method_3827(10486015)
        .setName("MushroomIslandShore")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .method_3826(-1.0F, 0.1F);
    public static final Biome BEACH = new BeachBiome(16).method_3827(16440917).setName("Beach").setTemperatureAndDownfall(0.8F, 0.4F).method_3826(0.0F, 0.1F);
    public static final Biome DESERT_HILLS = new DesertBiome(17)
        .method_3827(13786898)
        .setName("DesertHills")
        .method_3839()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .method_3826(0.3F, 0.8F);
    public static final Biome FOREST_HILLS = new ForestBiome(18)
        .method_3827(2250012)
        .setName("ForestHills")
        .method_3820(5159473)
        .setTemperatureAndDownfall(0.7F, 0.8F)
        .method_3826(0.3F, 0.7F);
    public static final Biome TAIGA_HILLS = new TaigaBiome(19)
        .method_3827(1456435)
        .setName("TaigaHills")
        .setMutated()
        .method_3820(5159473)
        .setTemperatureAndDownfall(0.05F, 0.8F)
        .method_3826(0.3F, 0.8F);
    public static final Biome EXTREME_HILLS_EDGE = new ExtremeHillsBiome(20)
        .method_3827(7501978)
        .setName("Extreme Hills Edge")
        .method_3826(0.2F, 0.8F)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome JUNGLE = new JungleBiome(21)
        .method_3827(5470985)
        .setName("Jungle")
        .method_3820(5470985)
        .setTemperatureAndDownfall(1.2F, 0.9F)
        .method_3826(0.2F, 0.4F);
    public static final Biome JUNGLE_HILLS = new JungleBiome(22)
        .method_3827(2900485)
        .setName("JungleHills")
        .method_3820(5470985)
        .setTemperatureAndDownfall(1.2F, 0.9F)
        .method_3826(1.8F, 0.5F);
    public String name;
    public int field_4661;
    public byte field_4617;
    public byte field_4618;
    public int field_4619;
    public float depth;
    public float variationModifier;
    public float temperature;
    public float downfall;
    public int waterColor;
    public BiomeDecorator biomeDecorator;
    protected List monsterEntries;
    protected List passiveEntries;
    protected List waterEntries;
    protected List flyingEntries;
    private boolean mutated;
    private boolean field_4635;
    public final int id;
    protected JungleTreeFeature JUNGLE_TREE_FEATURE;
    protected BigTreeFeature field_4631;
    protected BirchTreeFeature field_4632;
    protected OakTreeFeature OAK_TREE_FEATURE;

    protected Biome(int var1) {
        this.field_4617 = (byte)Block.GRASS_BLOCK.id;
        this.field_4618 = (byte)Block.DIRT.id;
        this.field_4619 = 5169201;
        this.depth = 0.1F;
        this.variationModifier = 0.3F;
        this.temperature = 0.5F;
        this.downfall = 0.5F;
        this.waterColor = 16777215;
        this.monsterEntries = new ArrayList();
        this.passiveEntries = new ArrayList();
        this.waterEntries = new ArrayList();
        this.flyingEntries = new ArrayList();
        this.field_4635 = true;
        this.JUNGLE_TREE_FEATURE = new JungleTreeFeature(false);
        this.field_4631 = new BigTreeFeature(false);
        this.field_4632 = new BirchTreeFeature(false);
        this.OAK_TREE_FEATURE = new OakTreeFeature();
        this.id = var1;
        BIOMES[var1] = this;
        this.biomeDecorator = this.createBiomePopulator();
        this.passiveEntries.add(new SpawnEntry(SheepEntity.class, 12, 4, 4));
        this.passiveEntries.add(new SpawnEntry(PigEntity.class, 10, 4, 4));
        this.passiveEntries.add(new SpawnEntry(ChickenEntity.class, 10, 4, 4));
        this.passiveEntries.add(new SpawnEntry(CowEntity.class, 8, 4, 4));
        this.monsterEntries.add(new SpawnEntry(SpiderEntity.class, 10, 4, 4));
        this.monsterEntries.add(new SpawnEntry(ZombieEntity.class, 10, 4, 4));
        this.monsterEntries.add(new SpawnEntry(SkeletonEntity.class, 10, 4, 4));
        this.monsterEntries.add(new SpawnEntry(CreeperEntity.class, 10, 4, 4));
        this.monsterEntries.add(new SpawnEntry(SlimeEntity.class, 10, 4, 4));
        this.monsterEntries.add(new SpawnEntry(EndermanEntity.class, 1, 1, 4));
        this.waterEntries.add(new SpawnEntry(SquidEntity.class, 10, 4, 4));
        this.flyingEntries.add(new SpawnEntry(BatEntity.class, 10, 8, 8));
    }

    protected BiomeDecorator createBiomePopulator() {
        return new BiomeDecorator(this);
    }

    private Biome setTemperatureAndDownfall(float var1, float var2) {
        if (var1 > 0.1F && var1 < 0.2F) {
            throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
        }

        this.temperature = var1;
        this.downfall = var2;
        return this;
    }

    private Biome method_3826(float var1, float var2) {
        this.depth = var1;
        this.variationModifier = var2;
        return this;
    }

    private Biome method_3839() {
        this.field_4635 = false;
        return this;
    }

    public Feature method_3822(Random var1) {
        return var1.nextInt(10) == 0 ? this.field_4631 : this.JUNGLE_TREE_FEATURE;
    }

    public Feature method_3828(Random var1) {
        return new TallGrassFeature(Block.TALLGRASS.id, 1);
    }

    protected Biome setMutated() {
        this.mutated = true;
        return this;
    }

    protected Biome setName(String var1) {
        this.name = var1;
        return this;
    }

    protected Biome method_3820(int var1) {
        this.field_4619 = var1;
        return this;
    }

    protected Biome method_3827(int var1) {
        this.field_4661 = var1;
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

    public List getSpawnEntries(EntityCategory var1) {
        if (var1 == EntityCategory.MONSTER) {
            return this.monsterEntries;
        } else if (var1 == EntityCategory.CREATURE) {
            return this.passiveEntries;
        } else if (var1 == EntityCategory.WATER_CREATURE) {
            return this.waterEntries;
        } else {
            return var1 == EntityCategory.AMBIENT ? this.flyingEntries : null;
        }
    }

    public boolean isMutated() {
        return this.mutated;
    }

    public boolean method_3830() {
        return this.mutated ? false : this.field_4635;
    }

    public boolean hasHighHumidity() {
        return this.downfall > 0.85F;
    }

    public float getMaxSpawnLimit() {
        return 0.1F;
    }

    public final int getDownfall() {
        return (int)(this.downfall * 65536.0F);
    }

    public final int method_3834() {
        return (int)(this.temperature * 65536.0F);
    }

    public final float getTemperatureValue() {
        return this.temperature;
    }

    @Environment(EnvType.CLIENT)
    public final float getRainfall() {
        return this.downfall;
    }

    public void decorate(World var1, Random var2, int var3, int var4) {
        this.biomeDecorator.method_3848(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor() {
        double var1 = MathHelper.clamp(this.getTemperatureValue(), 0.0F, 1.0F);
        double var3 = MathHelper.clamp(this.getRainfall(), 0.0F, 1.0F);
        return GrassColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor() {
        double var1 = MathHelper.clamp(this.getTemperatureValue(), 0.0F, 1.0F);
        double var3 = MathHelper.clamp(this.getRainfall(), 0.0F, 1.0F);
        return FoliageColors.getColor(var1, var3);
    }
}

