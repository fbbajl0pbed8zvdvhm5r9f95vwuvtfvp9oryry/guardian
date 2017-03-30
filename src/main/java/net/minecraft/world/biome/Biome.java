package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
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
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.IdRegistry;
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
    public static final Set<Biome> EXPLORABLE = Sets.newHashSet();
    public static final Id2ObjectBiMap<Biome> MUTATED_BIOMES = new Id2ObjectBiMap<>();
    protected static final PerlinSimplexNoise TEMPERATURE_NOISE = new PerlinSimplexNoise(new Random(1234L), 1);
    protected static final PerlinSimplexNoise FOLIAGE_NOISE = new PerlinSimplexNoise(new Random(2345L), 1);
    protected static final DoublePlantFeature DOUBLE_PLANT = new DoublePlantFeature();
    protected static final TreeFeature TREE = new TreeFeature(false);
    protected static final LargeOakTreeFeature LARGE_TREE = new LargeOakTreeFeature(false);
    protected static final SwampTreeFeature SWAMP_TREE = new SwampTreeFeature();
    public static final IdRegistry<Identifier, Biome> REGISTRY = new IdRegistry<>();
    private final String name;
    private final float depth;
    private final float scale;
    private final float temperature;
    private final float downfall;
    private final int waterFogColor;
    private final boolean snowy;
    private final boolean rainy;
    @Nullable
    private final String parent;
    public BlockState surfaceBlock = Blocks.GRASS.defaultState();
    public BlockState subsurfaceBlock = Blocks.DIRT.defaultState();
    public FeatureDecorator decorator;
    protected List<Biome.SpawnEntry> monsterEntries = Lists.newArrayList();
    protected List<Biome.SpawnEntry> passiveEntries = Lists.newArrayList();
    protected List<Biome.SpawnEntry> waterEntries = Lists.newArrayList();
    protected List<Biome.SpawnEntry> ambientEntries = Lists.newArrayList();

    public static int getId(Biome biome) {
        return REGISTRY.getId(biome);
    }

    @Nullable
    public static Biome get(int i) {
        return REGISTRY.get(i);
    }

    @Nullable
    public static Biome getMutatedVariant(Biome biome) {
        return MUTATED_BIOMES.get(getId(biome));
    }

    protected Biome(Biome.Settings settings) {
        this.name = settings.name;
        this.depth = settings.depth;
        this.scale = settings.scale;
        this.temperature = settings.temperature;
        this.downfall = settings.downfall;
        this.waterFogColor = settings.waterColor;
        this.snowy = settings.snowy;
        this.rainy = settings.hasRain;
        this.parent = settings.parent;
        this.decorator = this.createDecorator();
        this.passiveEntries.add(new Biome.SpawnEntry(SheepEntity.class, 12, 4, 4));
        this.passiveEntries.add(new Biome.SpawnEntry(PigEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome.SpawnEntry(ChickenEntity.class, 10, 4, 4));
        this.passiveEntries.add(new Biome.SpawnEntry(CowEntity.class, 8, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(SpiderEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(ZombieEntity.class, 95, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(ZombieVillagerEntity.class, 5, 1, 1));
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

    public boolean isMutated() {
        return this.parent != null;
    }

    public AbstractTreeFeature pickTree(Random random) {
        return random.nextInt(10) == 0 ? LARGE_TREE : TREE;
    }

    public Feature pickPlant(Random random) {
        return new TallPlantFeature(TallPlantBlock.Type.GRASS);
    }

    public FlowerBlock.Type getRandomFlower(Random random, BlockPos blockPos) {
        return random.nextInt(3) > 0 ? FlowerBlock.Type.DANDELION : FlowerBlock.Type.POPPY;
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
        return this.getDownfall() > 0.85F;
    }

    public float getAnimalSpawnChance() {
        return 0.1F;
    }

    public final float getTemperature(BlockPos blockPos) {
        if (blockPos.getY() > 64) {
            float f = (float)(TEMPERATURE_NOISE.getValue(blockPos.getX() / 8.0F, blockPos.getZ() / 8.0F) * 4.0);
            return this.getTemperature() - (f + blockPos.getY() - 64.0F) * 0.05F / 30.0F;
        } else {
            return this.getTemperature();
        }
    }

    public void decorate(World world, Random random, BlockPos blockPos) {
        this.decorator.decorate(world, random, this, blockPos);
    }

    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        this.buildSurfaces(world, random, blockStateStorage, i, j, d);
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
                        if (l == 0 && blockState2.getBlock() == Blocks.SAND && m > 1) {
                            l = random.nextInt(4) + Math.max(0, p - 63);
                            blockState2 = blockState2.get(SandBlock.VARIANT) == SandBlock.Variant.RED_SAND ? RED_SANDSTONE : SANDSTONE;
                        }
                    }
                }
            }
        }
    }

    public Class<? extends Biome> getType() {
        return (Class<? extends Biome>)this.getClass();
    }

    public Biome.TemperatureCategory getTemperatureCategory() {
        if (this.getTemperature() < 0.2) {
            return Biome.TemperatureCategory.COLD;
        } else {
            return this.getTemperature() < 1.0 ? Biome.TemperatureCategory.MEDIUM : Biome.TemperatureCategory.WARM;
        }
    }

    @Nullable
    public static Biome byId(int i) {
        return byId(i, null);
    }

    public static Biome byId(int i, Biome biome) {
        Biome biome2 = get(i);
        return biome2 == null ? biome : biome2;
    }

    public boolean isValidSpawnBiome() {
        return false;
    }

    public final float getDepth() {
        return this.depth;
    }

    public final float getDownfall() {
        return this.downfall;
    }

    @Environment(EnvType.CLIENT)
    public final String getName() {
        return this.name;
    }

    public final float getScale() {
        return this.scale;
    }

    public final float getTemperature() {
        return this.temperature;
    }

    @Environment(EnvType.CLIENT)
    public final int getWaterFogColor() {
        return this.waterFogColor;
    }

    public final boolean isCold() {
        return this.snowy;
    }

    public static void init() {
        register(0, "ocean", new OceanBiome(new Biome.Settings("Ocean").depth(-1.0F).scale(0.1F)));
        register(1, "plains", new PlainsBiome(false, new Biome.Settings("Plains").depth(0.125F).scale(0.05F).temperature(0.8F).downfall(0.4F)));
        register(2, "desert", new DesertBiome(new Biome.Settings("Desert").depth(0.125F).scale(0.05F).temperature(2.0F).downfall(0.0F).hasRain()));
        register(
            3,
            "extreme_hills",
            new ExtremeHillsBiome(
                ExtremeHillsBiome.Variant.NORMAL, new Biome.Settings("Extreme Hills").depth(1.0F).scale(0.5F).temperature(0.2F).downfall(0.3F)
            )
        );
        register(4, "forest", new ForestBiome(ForestBiome.Variant.NORMAL, new Biome.Settings("Forest").temperature(0.7F).downfall(0.8F)));
        register(5, "taiga", new TaigaBiome(TaigaBiome.Variant.NORMAL, new Biome.Settings("Taiga").depth(0.2F).scale(0.2F).temperature(0.25F).downfall(0.8F)));
        register(6, "swampland", new SwampBiome(new Biome.Settings("Swampland").depth(-0.2F).scale(0.1F).temperature(0.8F).downfall(0.9F).waterColor(14745518)));
        register(7, "river", new RiverBiome(new Biome.Settings("River").depth(-0.5F).scale(0.0F)));
        register(8, "hell", new HellBiome(new Biome.Settings("Hell").temperature(2.0F).downfall(0.0F).hasRain()));
        register(9, "sky", new TheEndBiome(new Biome.Settings("The End").hasRain()));
        register(10, "frozen_ocean", new OceanBiome(new Biome.Settings("FrozenOcean").depth(-1.0F).scale(0.1F).temperature(0.0F).downfall(0.5F).snowy()));
        register(11, "frozen_river", new RiverBiome(new Biome.Settings("FrozenRiver").depth(-0.5F).scale(0.0F).temperature(0.0F).downfall(0.5F).snowy()));
        register(12, "ice_flats", new IceBiome(false, new Biome.Settings("Ice Plains").depth(0.125F).scale(0.05F).temperature(0.0F).downfall(0.5F).snowy()));
        register(
            13, "ice_mountains", new IceBiome(false, new Biome.Settings("Ice Mountains").depth(0.45F).scale(0.3F).temperature(0.0F).downfall(0.5F).snowy())
        );
        register(14, "mushroom_island", new MushroomBiome(new Biome.Settings("MushroomIsland").depth(0.2F).scale(0.3F).temperature(0.9F).downfall(1.0F)));
        register(
            15,
            "mushroom_island_shore",
            new MushroomBiome(new Biome.Settings("MushroomIslandShore").depth(0.0F).scale(0.025F).temperature(0.9F).downfall(1.0F))
        );
        register(16, "beaches", new BeachBiome(new Biome.Settings("Beach").depth(0.0F).scale(0.025F).temperature(0.8F).downfall(0.4F)));
        register(17, "desert_hills", new DesertBiome(new Biome.Settings("DesertHills").depth(0.45F).scale(0.3F).temperature(2.0F).downfall(0.0F).hasRain()));
        register(
            18,
            "forest_hills",
            new ForestBiome(ForestBiome.Variant.NORMAL, new Biome.Settings("ForestHills").depth(0.45F).scale(0.3F).temperature(0.7F).downfall(0.8F))
        );
        register(
            19,
            "taiga_hills",
            new TaigaBiome(TaigaBiome.Variant.NORMAL, new Biome.Settings("TaigaHills").temperature(0.25F).downfall(0.8F).depth(0.45F).scale(0.3F))
        );
        register(
            20,
            "smaller_extreme_hills",
            new ExtremeHillsBiome(
                ExtremeHillsBiome.Variant.EXTRA_TREES, new Biome.Settings("Extreme Hills Edge").depth(0.8F).scale(0.3F).temperature(0.2F).downfall(0.3F)
            )
        );
        register(21, "jungle", new JungleBiome(false, new Biome.Settings("Jungle").temperature(0.95F).downfall(0.9F)));
        register(22, "jungle_hills", new JungleBiome(false, new Biome.Settings("JungleHills").depth(0.45F).scale(0.3F).temperature(0.95F).downfall(0.9F)));
        register(23, "jungle_edge", new JungleBiome(true, new Biome.Settings("JungleEdge").temperature(0.95F).downfall(0.8F)));
        register(24, "deep_ocean", new OceanBiome(new Biome.Settings("Deep Ocean").depth(-1.8F).scale(0.1F)));
        register(25, "stone_beach", new StoneBeachBiome(new Biome.Settings("Stone Beach").depth(0.1F).scale(0.8F).temperature(0.2F).downfall(0.3F)));
        register(26, "cold_beach", new BeachBiome(new Biome.Settings("Cold Beach").depth(0.0F).scale(0.025F).temperature(0.05F).downfall(0.3F).snowy()));
        register(27, "birch_forest", new ForestBiome(ForestBiome.Variant.BIRCH, new Biome.Settings("Birch Forest").temperature(0.6F).downfall(0.6F)));
        register(
            28,
            "birch_forest_hills",
            new ForestBiome(ForestBiome.Variant.BIRCH, new Biome.Settings("Birch Forest Hills").depth(0.45F).scale(0.3F).temperature(0.6F).downfall(0.6F))
        );
        register(29, "roofed_forest", new ForestBiome(ForestBiome.Variant.ROOFED, new Biome.Settings("Roofed Forest").temperature(0.7F).downfall(0.8F)));
        register(
            30,
            "taiga_cold",
            new TaigaBiome(TaigaBiome.Variant.NORMAL, new Biome.Settings("Cold Taiga").depth(0.2F).scale(0.2F).temperature(-0.5F).downfall(0.4F).snowy())
        );
        register(
            31,
            "taiga_cold_hills",
            new TaigaBiome(TaigaBiome.Variant.NORMAL, new Biome.Settings("Cold Taiga Hills").depth(0.45F).scale(0.3F).temperature(-0.5F).downfall(0.4F).snowy())
        );
        register(
            32,
            "redwood_taiga",
            new TaigaBiome(TaigaBiome.Variant.MEGA, new Biome.Settings("Mega Taiga").temperature(0.3F).downfall(0.8F).depth(0.2F).scale(0.2F))
        );
        register(
            33,
            "redwood_taiga_hills",
            new TaigaBiome(TaigaBiome.Variant.MEGA, new Biome.Settings("Mega Taiga Hills").depth(0.45F).scale(0.3F).temperature(0.3F).downfall(0.8F))
        );
        register(
            34,
            "extreme_hills_with_trees",
            new ExtremeHillsBiome(
                ExtremeHillsBiome.Variant.EXTRA_TREES, new Biome.Settings("Extreme Hills+").depth(1.0F).scale(0.5F).temperature(0.2F).downfall(0.3F)
            )
        );
        register(35, "savanna", new SavannaBiome(new Biome.Settings("Savanna").depth(0.125F).scale(0.05F).temperature(1.2F).downfall(0.0F).hasRain()));
        register(
            36, "savanna_rock", new SavannaBiome(new Biome.Settings("Savanna Plateau").depth(1.5F).scale(0.025F).temperature(1.0F).downfall(0.0F).hasRain())
        );
        register(37, "mesa", new MesaBiome(false, false, new Biome.Settings("Mesa").temperature(2.0F).downfall(0.0F).hasRain()));
        register(
            38,
            "mesa_rock",
            new MesaBiome(false, true, new Biome.Settings("Mesa Plateau F").depth(1.5F).scale(0.025F).temperature(2.0F).downfall(0.0F).hasRain())
        );
        register(
            39,
            "mesa_clear_rock",
            new MesaBiome(false, false, new Biome.Settings("Mesa Plateau").depth(1.5F).scale(0.025F).temperature(2.0F).downfall(0.0F).hasRain())
        );
        register(127, "void", new VoidBiome(new Biome.Settings("The Void").hasRain()));
        register(
            129,
            "mutated_plains",
            new PlainsBiome(true, new Biome.Settings("Sunflower Plains").parent("plains").depth(0.125F).scale(0.05F).temperature(0.8F).downfall(0.4F))
        );
        register(
            130,
            "mutated_desert",
            new DesertBiome(new Biome.Settings("Desert M").parent("desert").depth(0.225F).scale(0.25F).temperature(2.0F).downfall(0.0F).hasRain())
        );
        register(
            131,
            "mutated_extreme_hills",
            new ExtremeHillsBiome(
                ExtremeHillsBiome.Variant.MUTATED,
                new Biome.Settings("Extreme Hills M").parent("extreme_hills").depth(1.0F).scale(0.5F).temperature(0.2F).downfall(0.3F)
            )
        );
        register(
            132,
            "mutated_forest",
            new ForestBiome(ForestBiome.Variant.FLOWER, new Biome.Settings("Flower Forest").parent("forest").scale(0.4F).temperature(0.7F).downfall(0.8F))
        );
        register(
            133,
            "mutated_taiga",
            new TaigaBiome(TaigaBiome.Variant.NORMAL, new Biome.Settings("Taiga M").parent("taiga").depth(0.3F).scale(0.4F).temperature(0.25F).downfall(0.8F))
        );
        register(
            134,
            "mutated_swampland",
            new SwampBiome(new Biome.Settings("Swampland M").parent("swampland").depth(-0.1F).scale(0.3F).temperature(0.8F).downfall(0.9F).waterColor(14745518))
        );
        register(
            140,
            "mutated_ice_flats",
            new IceBiome(
                true, new Biome.Settings("Ice Plains Spikes").parent("ice_flats").depth(0.425F).scale(0.45000002F).temperature(0.0F).downfall(0.5F).snowy()
            )
        );
        register(
            149,
            "mutated_jungle",
            new JungleBiome(false, new Biome.Settings("Jungle M").parent("jungle").depth(0.2F).scale(0.4F).temperature(0.95F).downfall(0.9F))
        );
        register(
            151,
            "mutated_jungle_edge",
            new JungleBiome(true, new Biome.Settings("JungleEdge M").parent("jungle_edge").depth(0.2F).scale(0.4F).temperature(0.95F).downfall(0.8F))
        );
        register(
            155,
            "mutated_birch_forest",
            new TallBirchForestBiome(new Biome.Settings("Birch Forest M").parent("birch_forest").depth(0.2F).scale(0.4F).temperature(0.6F).downfall(0.6F))
        );
        register(
            156,
            "mutated_birch_forest_hills",
            new TallBirchForestBiome(
                new Biome.Settings("Birch Forest Hills M").parent("birch_forest_hills").depth(0.55F).scale(0.5F).temperature(0.6F).downfall(0.6F)
            )
        );
        register(
            157,
            "mutated_roofed_forest",
            new ForestBiome(
                ForestBiome.Variant.ROOFED,
                new Biome.Settings("Roofed Forest M").parent("roofed_forest").depth(0.2F).scale(0.4F).temperature(0.7F).downfall(0.8F)
            )
        );
        register(
            158,
            "mutated_taiga_cold",
            new TaigaBiome(
                TaigaBiome.Variant.NORMAL,
                new Biome.Settings("Cold Taiga M").parent("taiga_cold").depth(0.3F).scale(0.4F).temperature(-0.5F).downfall(0.4F).snowy()
            )
        );
        register(
            160,
            "mutated_redwood_taiga",
            new TaigaBiome(
                TaigaBiome.Variant.MEGA_SPRUCE,
                new Biome.Settings("Mega Spruce Taiga").parent("redwood_taiga").depth(0.2F).scale(0.2F).temperature(0.25F).downfall(0.8F)
            )
        );
        register(
            161,
            "mutated_redwood_taiga_hills",
            new TaigaBiome(
                TaigaBiome.Variant.MEGA_SPRUCE,
                new Biome.Settings("Redwood Taiga Hills M").parent("redwood_taiga_hills").depth(0.2F).scale(0.2F).temperature(0.25F).downfall(0.8F)
            )
        );
        register(
            162,
            "mutated_extreme_hills_with_trees",
            new ExtremeHillsBiome(
                ExtremeHillsBiome.Variant.MUTATED,
                new Biome.Settings("Extreme Hills+ M").parent("extreme_hills_with_trees").depth(1.0F).scale(0.5F).temperature(0.2F).downfall(0.3F)
            )
        );
        register(
            163,
            "mutated_savanna",
            new ShatteredSavannaBiome(new Biome.Settings("Savanna M").parent("savanna").depth(0.3625F).scale(1.225F).temperature(1.1F).downfall(0.0F).hasRain())
        );
        register(
            164,
            "mutated_savanna_rock",
            new ShatteredSavannaBiome(
                new Biome.Settings("Savanna Plateau M").parent("savanna_rock").depth(1.05F).scale(1.2125001F).temperature(1.0F).downfall(0.0F).hasRain()
            )
        );
        register(165, "mutated_mesa", new MesaBiome(true, false, new Biome.Settings("Mesa (Bryce)").parent("mesa").temperature(2.0F).downfall(0.0F).hasRain()));
        register(
            166,
            "mutated_mesa_rock",
            new MesaBiome(
                false, true, new Biome.Settings("Mesa Plateau F M").parent("mesa_rock").depth(0.45F).scale(0.3F).temperature(2.0F).downfall(0.0F).hasRain()
            )
        );
        register(
            167,
            "mutated_mesa_clear_rock",
            new MesaBiome(
                false,
                false,
                new Biome.Settings("Mesa Plateau M").parent("mesa_clear_rock").depth(0.45F).scale(0.3F).temperature(2.0F).downfall(0.0F).hasRain()
            )
        );
        Collections.addAll(
            EXPLORABLE,
            Biomes.OCEAN,
            Biomes.PLAINS,
            Biomes.DESERT,
            Biomes.EXTREME_HILLS,
            Biomes.FOREST,
            Biomes.TAIGA,
            Biomes.SWAMPLAND,
            Biomes.RIVER,
            Biomes.FROZEN_RIVER,
            Biomes.ICE_FLATS,
            Biomes.ICE_MOUNTAINS,
            Biomes.MUSHROOM_ISLAND,
            Biomes.MUSHROOM_ISLAND_SHORE,
            Biomes.BEACHES,
            Biomes.DESERT_HILLS,
            Biomes.FOREST_HILLS,
            Biomes.TAIGA_HILLS,
            Biomes.JUNGLE,
            Biomes.JUNGLE_HILLS,
            Biomes.JUNGLE_EDGE,
            Biomes.DEEP_OCEAN,
            Biomes.STONE_BEACH,
            Biomes.COLD_BEACH,
            Biomes.BIRCH_FOREST,
            Biomes.BIRCH_FOREST_HILLS,
            Biomes.ROOFED_FOREST,
            Biomes.TAIGA_COLD,
            Biomes.TAIGA_COLD_HILLS,
            Biomes.REDWOOD_TAIGA,
            Biomes.REDWOOD_TAIGA_HILLS,
            Biomes.EXTREME_HILLS_WITH_TREES,
            Biomes.SAVANNA,
            Biomes.SAVANNA_ROCK,
            Biomes.MESA,
            Biomes.MESA_ROCK,
            Biomes.MESA_CLEAR_ROCK
        );
    }

    private static void register(int i, String string, Biome biome) {
        REGISTRY.register(i, new Identifier(string), biome);
        if (biome.isMutated()) {
            MUTATED_BIOMES.put(biome, getId(REGISTRY.get(new Identifier(biome.parent))));
        }
    }

    public static class Settings {
        private final String name;
        private float depth = 0.1F;
        private float scale = 0.2F;
        private float temperature = 0.5F;
        private float downfall = 0.5F;
        private int waterColor = 16777215;
        private boolean snowy;
        private boolean hasRain = true;
        @Nullable
        private String parent;

        public Settings(String string) {
            this.name = string;
        }

        protected Biome.Settings temperature(float f) {
            if (f > 0.1F && f < 0.2F) {
                throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
            }

            this.temperature = f;
            return this;
        }

        protected Biome.Settings downfall(float f) {
            this.downfall = f;
            return this;
        }

        protected Biome.Settings depth(float f) {
            this.depth = f;
            return this;
        }

        protected Biome.Settings scale(float f) {
            this.scale = f;
            return this;
        }

        protected Biome.Settings hasRain() {
            this.hasRain = false;
            return this;
        }

        protected Biome.Settings snowy() {
            this.snowy = true;
            return this;
        }

        protected Biome.Settings waterColor(int i) {
            this.waterColor = i;
            return this;
        }

        protected Biome.Settings parent(String string) {
            this.parent = string;
            return this;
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

