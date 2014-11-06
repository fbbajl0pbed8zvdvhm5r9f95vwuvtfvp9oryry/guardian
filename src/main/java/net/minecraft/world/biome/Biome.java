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
import net.minecraft.class_2185;
import net.minecraft.class_2210;
import net.minecraft.class_2220;
import net.minecraft.class_2553;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.PerlinNoiseGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
import net.minecraft.world.gen.feature.BigTreeFeature;
import net.minecraft.world.gen.feature.DoublePlantFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.OakTreeFeature;
import net.minecraft.world.gen.feature.TallGrassFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Biome {
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final class_1742 field_7197 = new class_1742(0.1F, 0.2F);
    protected static final class_1742 field_7207 = new class_1742(-0.5F, 0.0F);
    protected static final class_1742 field_7208 = new class_1742(-1.0F, 0.1F);
    protected static final class_1742 field_7209 = new class_1742(-1.8F, 0.1F);
    protected static final class_1742 field_7210 = new class_1742(0.125F, 0.05F);
    protected static final class_1742 field_7211 = new class_1742(0.2F, 0.2F);
    protected static final class_1742 field_7212 = new class_1742(0.45F, 0.3F);
    protected static final class_1742 field_7213 = new class_1742(1.5F, 0.025F);
    protected static final class_1742 field_7214 = new class_1742(1.0F, 0.5F);
    protected static final class_1742 field_7215 = new class_1742(0.0F, 0.025F);
    protected static final class_1742 field_7216 = new class_1742(0.1F, 0.8F);
    protected static final class_1742 field_7217 = new class_1742(0.2F, 0.3F);
    protected static final class_1742 field_7218 = new class_1742(-0.2F, 0.1F);
    private static final Biome[] BIOMES = new Biome[256];
    public static final Set BIOMESET = Sets.newHashSet();
    public static final Map MUTATED_BIOMES = Maps.newHashMap();
    public static final Biome OCEAN = new OceanBiome(0).setSeedModifier(112).setName("Ocean").method_6422(field_7208);
    public static final Biome PLAINS = new PlainsBiome(1).setSeedModifier(9286496).setName("Plains");
    public static final Biome DESERT = new DesertBiome(2)
        .setSeedModifier(16421912)
        .setName("Desert")
        .method_3839()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .method_6422(field_7210);
    public static final Biome EXTREME_HILLS = new ExtremeHillsBiome(3, false)
        .setSeedModifier(6316128)
        .setName("Extreme Hills")
        .method_6422(field_7214)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome FOREST = new ForestBiome(4, 0).setSeedModifier(353825).setName("Forest");
    public static final Biome TAIGA = new TaigaBiome(5, 0)
        .setSeedModifier(747097)
        .setName("Taiga")
        .method_3820(5159473)
        .setTemperatureAndDownfall(0.25F, 0.8F)
        .method_6422(field_7211);
    public static final Biome SWAMPLAND = new SwampBiome(6)
        .setSeedModifier(522674)
        .setName("Swampland")
        .method_3820(9154376)
        .method_6422(field_7218)
        .setTemperatureAndDownfall(0.8F, 0.9F);
    public static final Biome RIVER = new RiverBiome(7).setSeedModifier(255).setName("River").method_6422(field_7207);
    public static final Biome HELL = new NetherBiome(8).setSeedModifier(16711680).setName("Hell").method_3839().setTemperatureAndDownfall(2.0F, 0.0F);
    public static final Biome THE_END = new EndBiome(9).setSeedModifier(8421631).setName("The End").method_3839();
    public static final Biome FROZEN_OCEAN = new OceanBiome(10)
        .setSeedModifier(9474208)
        .setName("FrozenOcean")
        .setMutated()
        .method_6422(field_7208)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome FROZEN_RIVER = new RiverBiome(11)
        .setSeedModifier(10526975)
        .setName("FrozenRiver")
        .setMutated()
        .method_6422(field_7207)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome ICE_PLAINS = new IceBiome(12, false)
        .setSeedModifier(16777215)
        .setName("Ice Plains")
        .setMutated()
        .setTemperatureAndDownfall(0.0F, 0.5F)
        .method_6422(field_7210);
    public static final Biome ICE_MOUNTAINS = new IceBiome(13, false)
        .setSeedModifier(10526880)
        .setName("Ice Mountains")
        .setMutated()
        .method_6422(field_7212)
        .setTemperatureAndDownfall(0.0F, 0.5F);
    public static final Biome MUSHROOM_ISLAND = new MushroomBiome(14)
        .setSeedModifier(16711935)
        .setName("MushroomIsland")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .method_6422(field_7217);
    public static final Biome MUSHROOM_ISLAND_SHORE = new MushroomBiome(15)
        .setSeedModifier(10486015)
        .setName("MushroomIslandShore")
        .setTemperatureAndDownfall(0.9F, 1.0F)
        .method_6422(field_7215);
    public static final Biome BEACH = new BeachBiome(16)
        .setSeedModifier(16440917)
        .setName("Beach")
        .setTemperatureAndDownfall(0.8F, 0.4F)
        .method_6422(field_7215);
    public static final Biome DESERT_HILLS = new DesertBiome(17)
        .setSeedModifier(13786898)
        .setName("DesertHills")
        .method_3839()
        .setTemperatureAndDownfall(2.0F, 0.0F)
        .method_6422(field_7212);
    public static final Biome FOREST_HILLS = new ForestBiome(18, 0).setSeedModifier(2250012).setName("ForestHills").method_6422(field_7212);
    public static final Biome TAIGA_HILLS = new TaigaBiome(19, 0)
        .setSeedModifier(1456435)
        .setName("TaigaHills")
        .method_3820(5159473)
        .setTemperatureAndDownfall(0.25F, 0.8F)
        .method_6422(field_7212);
    public static final Biome EXTREME_HILLS_EDGE = new ExtremeHillsBiome(20, true)
        .setSeedModifier(7501978)
        .setName("Extreme Hills Edge")
        .method_6422(field_7214.method_6434())
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome JUNGLE = new JungleBiome(21, false)
        .setSeedModifier(5470985)
        .setName("Jungle")
        .method_3820(5470985)
        .setTemperatureAndDownfall(0.95F, 0.9F);
    public static final Biome JUNGLE_HILLS = new JungleBiome(22, false)
        .setSeedModifier(2900485)
        .setName("JungleHills")
        .method_3820(5470985)
        .setTemperatureAndDownfall(0.95F, 0.9F)
        .method_6422(field_7212);
    public static final Biome JUNGLE_EDGE = new JungleBiome(23, true)
        .setSeedModifier(6458135)
        .setName("JungleEdge")
        .method_3820(5470985)
        .setTemperatureAndDownfall(0.95F, 0.8F);
    public static final Biome DEEP_OCEAN = new OceanBiome(24).setSeedModifier(48).setName("Deep Ocean").method_6422(field_7209);
    public static final Biome STONE_BEACH = new StoneBeachBiome(25)
        .setSeedModifier(10658436)
        .setName("Stone Beach")
        .setTemperatureAndDownfall(0.2F, 0.3F)
        .method_6422(field_7216);
    public static final Biome COLD_BEACH = new BeachBiome(26)
        .setSeedModifier(16445632)
        .setName("Cold Beach")
        .setTemperatureAndDownfall(0.05F, 0.3F)
        .method_6422(field_7215)
        .setMutated();
    public static final Biome BIRCH_FOREST = new ForestBiome(27, 2).setName("Birch Forest").setSeedModifier(3175492);
    public static final Biome BIRCH_FOREST_HILLS = new ForestBiome(28, 2).setName("Birch Forest Hills").setSeedModifier(2055986).method_6422(field_7212);
    public static final Biome ROOFED_FOREST = new ForestBiome(29, 3).setSeedModifier(4215066).setName("Roofed Forest");
    public static final Biome COLD_TAIGA = new TaigaBiome(30, 0)
        .setSeedModifier(3233098)
        .setName("Cold Taiga")
        .method_3820(5159473)
        .setMutated()
        .setTemperatureAndDownfall(-0.5F, 0.4F)
        .method_6422(field_7211)
        .method_3827(16777215);
    public static final Biome COLD_TAIGA_HILLS = new TaigaBiome(31, 0)
        .setSeedModifier(2375478)
        .setName("Cold Taiga Hills")
        .method_3820(5159473)
        .setMutated()
        .setTemperatureAndDownfall(-0.5F, 0.4F)
        .method_6422(field_7212)
        .method_3827(16777215);
    public static final Biome MEGA_TAIGA = new TaigaBiome(32, 1)
        .setSeedModifier(5858897)
        .setName("Mega Taiga")
        .method_3820(5159473)
        .setTemperatureAndDownfall(0.3F, 0.8F)
        .method_6422(field_7211);
    public static final Biome MEGA_TAIGA_HILLS = new TaigaBiome(33, 1)
        .setSeedModifier(4542270)
        .setName("Mega Taiga Hills")
        .method_3820(5159473)
        .setTemperatureAndDownfall(0.3F, 0.8F)
        .method_6422(field_7212);
    public static final Biome EXTREME_HILLS_PLUS = new ExtremeHillsBiome(34, true)
        .setSeedModifier(5271632)
        .setName("Extreme Hills+")
        .method_6422(field_7214)
        .setTemperatureAndDownfall(0.2F, 0.3F);
    public static final Biome SAVANNA = new SavannaBiome(35)
        .setSeedModifier(12431967)
        .setName("Savanna")
        .setTemperatureAndDownfall(1.2F, 0.0F)
        .method_3839()
        .method_6422(field_7210);
    public static final Biome SAVANNA_PLATEAU = new SavannaBiome(36)
        .setSeedModifier(10984804)
        .setName("Savanna Plateau")
        .setTemperatureAndDownfall(1.0F, 0.0F)
        .method_3839()
        .method_6422(field_7213);
    public static final Biome MESA = new MesaBiome(37, false, false).setSeedModifier(14238997).setName("Mesa");
    public static final Biome MESA_PLATEAU_F = new MesaBiome(38, false, true).setSeedModifier(11573093).setName("Mesa Plateau F").method_6422(field_7213);
    public static final Biome MESA_PLATEAU = new MesaBiome(39, false, false).setSeedModifier(13274213).setName("Mesa Plateau").method_6422(field_7213);
    public static final Biome DEFAULT = OCEAN;
    protected static final PerlinNoiseGenerator TEMPERATURE_NOISE;
    protected static final PerlinNoiseGenerator FOLIAGE_NOISE;
    protected static final DoublePlantFeature DOUBLE_PLANT_FEATURE;
    public String name;
    public int field_4661;
    public int field_7203;
    public BlockState topBlock = Blocks.GRASS.getDefaultState();
    public BlockState baseBlock = Blocks.DIRT.getDefaultState();
    public int field_4619 = 5169201;
    public float depth = field_7197.field_7220;
    public float variationModifier = field_7197.field_7221;
    public float temperature = 0.5F;
    public float downfall = 0.5F;
    public int waterColor = 16777215;
    public BiomeDecorator biomeDecorator;
    protected List monsterEntries = Lists.newArrayList();
    protected List passiveEntries = Lists.newArrayList();
    protected List waterEntries = Lists.newArrayList();
    protected List flyingEntries = Lists.newArrayList();
    protected boolean mutated;
    protected boolean field_4635 = true;
    public final int id;
    protected JungleTreeFeature JUNGLE_TREE_FEATURE = new JungleTreeFeature(false);
    protected BigTreeFeature field_4631 = new BigTreeFeature(false);
    protected OakTreeFeature OAK_TREE_FEATURE = new OakTreeFeature();

    protected Biome(int var1) {
        this.id = var1;
        BIOMES[var1] = this;
        this.biomeDecorator = this.createBiomePopulator();
        this.passiveEntries.add(new SpawnEntry(SheepEntity.class, 12, 4, 4));
        this.passiveEntries.add(new SpawnEntry(RabbitEntity.class, 10, 3, 3));
        this.passiveEntries.add(new SpawnEntry(PigEntity.class, 10, 4, 4));
        this.passiveEntries.add(new SpawnEntry(ChickenEntity.class, 10, 4, 4));
        this.passiveEntries.add(new SpawnEntry(CowEntity.class, 8, 4, 4));
        this.monsterEntries.add(new SpawnEntry(SpiderEntity.class, 100, 4, 4));
        this.monsterEntries.add(new SpawnEntry(ZombieEntity.class, 100, 4, 4));
        this.monsterEntries.add(new SpawnEntry(SkeletonEntity.class, 100, 4, 4));
        this.monsterEntries.add(new SpawnEntry(CreeperEntity.class, 100, 4, 4));
        this.monsterEntries.add(new SpawnEntry(SlimeEntity.class, 100, 4, 4));
        this.monsterEntries.add(new SpawnEntry(EndermanEntity.class, 10, 1, 4));
        this.monsterEntries.add(new SpawnEntry(WitchEntity.class, 5, 1, 1));
        this.waterEntries.add(new SpawnEntry(SquidEntity.class, 10, 4, 4));
        this.flyingEntries.add(new SpawnEntry(BatEntity.class, 10, 8, 8));
    }

    protected BiomeDecorator createBiomePopulator() {
        return new BiomeDecorator();
    }

    protected Biome setTemperatureAndDownfall(float var1, float var2) {
        if (var1 > 0.1F && var1 < 0.2F) {
            throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
        }

        this.temperature = var1;
        this.downfall = var2;
        return this;
    }

    protected final Biome method_6422(class_1742 var1) {
        this.depth = var1.field_7220;
        this.variationModifier = var1.field_7221;
        return this;
    }

    protected Biome method_3839() {
        this.field_4635 = false;
        return this;
    }

    public FoliageFeature method_3822(Random var1) {
        return var1.nextInt(10) == 0 ? this.field_4631 : this.JUNGLE_TREE_FEATURE;
    }

    public Feature method_3828(Random var1) {
        return new TallGrassFeature(class_2220.GRASS);
    }

    public class_2185 method_8589(Random var1, BlockPos var2) {
        return var1.nextInt(3) > 0 ? class_2185.DANDELION : class_2185.POPPY;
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

    protected Biome setSeedModifier(int var1) {
        this.seedModifier(var1, false);
        return this;
    }

    protected Biome method_3827(int var1) {
        this.field_7203 = var1;
        return this;
    }

    protected Biome seedModifier(int var1, boolean var2) {
        this.field_4661 = var1;
        if (var2) {
            this.field_7203 = (var1 & 16711422) >> 1;
        } else {
            this.field_7203 = var1;
        }

        return this;
    }

    @Environment(EnvType.CLIENT)
    public int getSkyColor(float var1) {
        var1 /= 3.0F;
        var1 = MathHelper.clamp(var1, -1.0F, 1.0F);
        return Color.getHSBColor(0.62222224F - var1 * 0.05F, 0.5F + var1 * 0.1F, 1.0F).getRGB();
    }

    public List getSpawnEntries(EntityCategory var1) {
        switch (var1) {
            case MONSTER:
                return this.monsterEntries;
            case PASSIVE:
                return this.passiveEntries;
            case AQUATIC:
                return this.waterEntries;
            case AMBIENT:
                return this.flyingEntries;
            default:
                return Collections.emptyList();
        }
    }

    public boolean isMutated() {
        return this.isMutatedBiome();
    }

    public boolean method_3830() {
        return this.isMutatedBiome() ? false : this.field_4635;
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

    @Environment(EnvType.CLIENT)
    public final float getRainfall() {
        return this.downfall;
    }

    public final float getTemperature(BlockPos var1) {
        if (var1.getY() > 64) {
            float var2 = (float)(TEMPERATURE_NOISE.noise(var1.getX() * 1.0 / 8.0, var1.getZ() * 1.0 / 8.0) * 4.0);
            return this.temperature - (var2 + var1.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.temperature;
        }
    }

    public void decorate(World var1, Random var2, BlockPos var3) {
        this.biomeDecorator.decorate(var1, var2, this, var3);
    }

    @Environment(EnvType.CLIENT)
    public int getGrassColor(BlockPos var1) {
        double var2 = MathHelper.clamp(this.getTemperature(var1), 0.0F, 1.0F);
        double var4 = MathHelper.clamp(this.getRainfall(), 0.0F, 1.0F);
        return GrassColors.getColor(var2, var4);
    }

    @Environment(EnvType.CLIENT)
    public int getFoliageColor(BlockPos var1) {
        double var2 = MathHelper.clamp(this.getTemperature(var1), 0.0F, 1.0F);
        double var4 = MathHelper.clamp(this.getRainfall(), 0.0F, 1.0F);
        return FoliageColors.getColor(var2, var4);
    }

    public boolean isMutatedBiome() {
        return this.mutated;
    }

    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        this.method_8590(var1, var2, var3, var4, var5, var6);
    }

    public final void method_8590(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        byte var8 = 63;
        BlockState var9 = this.topBlock;
        BlockState var10 = this.baseBlock;
        int var11 = -1;
        int var12 = (int)(var6 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
        int var13 = var4 & 15;
        int var14 = var5 & 15;
        class_2553 var15 = new class_2553();

        for (int var16 = 255; var16 >= 0; var16--) {
            if (var16 <= var2.nextInt(5)) {
                var3.set(var14, var16, var13, Blocks.BEDROCK.getDefaultState());
            } else {
                BlockState var17 = var3.get(var14, var16, var13);
                if (var17.getBlock().getMaterial() == Material.AIR) {
                    var11 = -1;
                } else if (var17.getBlock() == Blocks.STONE) {
                    if (var11 == -1) {
                        if (var12 <= 0) {
                            var9 = null;
                            var10 = Blocks.STONE.getDefaultState();
                        } else if (var16 >= 59 && var16 <= 64) {
                            var9 = this.topBlock;
                            var10 = this.baseBlock;
                        }

                        if (var16 < 63 && (var9 == null || var9.getBlock().getMaterial() == Material.AIR)) {
                            if (this.getTemperature(var15.method_10512(var4, var16, var5)) < 0.15F) {
                                var9 = Blocks.ICE.getDefaultState();
                            } else {
                                var9 = Blocks.WATER.getDefaultState();
                            }
                        }

                        var11 = var12;
                        if (var16 >= 62) {
                            var3.set(var14, var16, var13, var9);
                        } else if (var16 < 56 - var12) {
                            var9 = null;
                            var10 = Blocks.STONE.getDefaultState();
                            var3.set(var14, var16, var13, Blocks.GRAVEL.getDefaultState());
                        } else {
                            var3.set(var14, var16, var13, var10);
                        }
                    } else if (var11 > 0) {
                        var11--;
                        var3.set(var14, var16, var13, var10);
                        if (var11 == 0 && var10.getBlock() == Blocks.SAND) {
                            var11 = var2.nextInt(4) + Math.max(0, var16 - 63);
                            var10 = var10.get(SandBlock.sandType) == class_2210.RED_SAND
                                ? Blocks.RED_SANDSTONE.getDefaultState()
                                : Blocks.SANDSTONE.getDefaultState();
                        }
                    }
                }
            }
        }
    }

    protected Biome getMutatedVariant() {
        return this.getMutatedVariant(this.id + 128);
    }

    protected Biome getMutatedVariant(int var1) {
        return new MutatedBiome(var1, this);
    }

    public Class asClass() {
        return this.getClass();
    }

    public boolean method_6421(Biome var1) {
        if (var1 == this) {
            return true;
        } else {
            return var1 == null ? false : this.asClass() == var1.asClass();
        }
    }

    public class_1743 method_6432() {
        if (this.temperature < 0.2) {
            return class_1743.COLD;
        } else {
            return this.temperature < 1.0 ? class_1743.MEDIUM : class_1743.WARM;
        }
    }

    public static Biome[] getBiomes() {
        return BIOMES;
    }

    public static Biome byId(int var0) {
        return getBiomeById(var0, null);
    }

    public static Biome getBiomeById(int var0, Biome var1) {
        if (var0 >= 0 && var0 <= BIOMES.length) {
            Biome var2 = BIOMES[var0];
            return var2 == null ? var1 : var2;
        } else {
            LOGGER.warn("Biome ID is out of bounds: " + var0 + ", defaulting to 0 (Ocean)");
            return OCEAN;
        }
    }

    static {
        PLAINS.getMutatedVariant();
        DESERT.getMutatedVariant();
        FOREST.getMutatedVariant();
        TAIGA.getMutatedVariant();
        SWAMPLAND.getMutatedVariant();
        ICE_PLAINS.getMutatedVariant();
        JUNGLE.getMutatedVariant();
        JUNGLE_EDGE.getMutatedVariant();
        COLD_TAIGA.getMutatedVariant();
        SAVANNA.getMutatedVariant();
        SAVANNA_PLATEAU.getMutatedVariant();
        MESA.getMutatedVariant();
        MESA_PLATEAU_F.getMutatedVariant();
        MESA_PLATEAU.getMutatedVariant();
        BIRCH_FOREST.getMutatedVariant();
        BIRCH_FOREST_HILLS.getMutatedVariant();
        ROOFED_FOREST.getMutatedVariant();
        MEGA_TAIGA.getMutatedVariant();
        EXTREME_HILLS.getMutatedVariant();
        EXTREME_HILLS_PLUS.getMutatedVariant();
        MEGA_TAIGA.getMutatedVariant(MEGA_TAIGA_HILLS.id + 128).setName("Redwood Taiga Hills M");

        for (Biome var3 : BIOMES) {
            if (var3 != null) {
                if (MUTATED_BIOMES.containsKey(var3.name)) {
                    throw new Error("Biome \"" + var3.name + "\" is defined as both ID " + ((Biome)MUTATED_BIOMES.get(var3.name)).id + " and " + var3.id);
                }

                MUTATED_BIOMES.put(var3.name, var3);
                if (var3.id < 128) {
                    BIOMESET.add(var3);
                }
            }
        }

        BIOMESET.remove(HELL);
        BIOMESET.remove(THE_END);
        BIOMESET.remove(FROZEN_OCEAN);
        BIOMESET.remove(EXTREME_HILLS_EDGE);
        TEMPERATURE_NOISE = new PerlinNoiseGenerator(new Random(1234L), 1);
        FOLIAGE_NOISE = new PerlinNoiseGenerator(new Random(2345L), 1);
        DOUBLE_PLANT_FEATURE = new DoublePlantFeature();
    }
}

