package net.minecraft.world.level.mines;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.EndPlacements;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WorldModifiers;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.UnlockCondition;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.GridChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

public class WorldEffects {
    public static final float NON_UNLOCKED_RANDOM_EFFECTS_RARITY_FACTOR = 0.1F;
    public static final WorldEffectSet WORLD_TYPE = mustHaveOnlyOne("world_type");
    public static final WorldEffect SURFACE_WORLD = WorldEffect.builder("surface_world")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.setNoiseGenerationBase(NoiseGeneratorSettings.OVERWORLD))
        .withCustomIcon("surface_world")
        .inSet(WORLD_TYPE)
        .unlockedByDefault()
        .register();
    public static final WorldEffect FLOATING_ISLANDS_WORLD = WorldEffect.builder("floating_islands_world")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.setNoiseGenerationBase(NoiseGeneratorSettings.FLOATING_ISLANDS))
        .withCustomIcon("floating_islands_world")
        .inSet(WORLD_TYPE)
        .unlockedBy(UnlockCondition.mineWon((serverLevel, serverPlayer) -> true))
        .register();
    public static final WorldEffect AMPLIFIED = WorldEffect.builder("amplified")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.setNoiseGenerationBase(NoiseGeneratorSettings.AMPLIFIED))
        .inSet(WORLD_TYPE)
        .withCustomIcon("amplified")
        .unlockedAfter(FLOATING_ISLANDS_WORLD)
        .unlockedBy(UnlockCondition.blockPlace((serverLevel, blockState, blockPos) -> blockPos.getY() >= 100))
        .register();
    public static final WorldEffect CAVE_WORLD = WorldEffect.builder("cave_world")
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.setNoiseGenerationBase(NoiseGeneratorSettings.CAVES)
                .withSpawnStrategy(MineSpawnStrategy.CAVE)
                .changeDimensionType(DimensionType::withAmbientLight)
        )
        .withCustomIcon("cave_world")
        .inSet(WORLD_TYPE)
        .unlockedAfter(FLOATING_ISLANDS_WORLD)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState, blockPos) -> blockPos.getY() < 0))
        .register();
    public static final WorldEffect SHATTERED_BLOCKS_WORLD = WorldEffect.builder("shattered_blocks_world")
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(
                builder -> builder.noiseRouter(
                    NoiseRouterData.overworld(
                        worldGenBuilder.registries().lookupOrThrow(Registries.DENSITY_FUNCTION),
                        worldGenBuilder.registries().lookupOrThrow(Registries.NOISE),
                        false,
                        true
                    )
                )
            )
        )
        .withCustomIcon("shattered_blocks")
        .inSet(WORLD_TYPE)
        .unlockedAfter(AMPLIFIED, CAVE_WORLD)
        .unlockedBy(UnlockCondition.specialCompleted(true))
        .register();
    public static final WorldEffect GRID_WORLD = WorldEffect.builder("grid_world")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.withCustomChunkGenerator((provider, biomeSource, holder) -> {
            RandomSource randomSource = ((NoiseGeneratorSettings)holder.value()).getRandomSource().newInstance(((NoiseGeneratorSettings)holder.value()).salt());
            int i = 2 << randomSource.nextInt(3);
            int j = randomSource.nextIntBetweenInclusive(1, Math.min(i - 1, 3));
            int k = randomSource.nextIntBetweenInclusive(0, 64);
            return new GridChunkGenerator(biomeSource, holder, i, j, k, true);
        }))
        .withCustomIcon("grid_world")
        .inSet(WORLD_TYPE)
        .unlockedAfter(SHATTERED_BLOCKS_WORLD)
        .unlockedBy(UnlockCondition.specialCompleted(true))
        .register();
    public static final WorldEffect DARK_CAVE_WORLD = WorldEffect.builder("dark_cave_world")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.setNoiseGenerationBase(NoiseGeneratorSettings.CAVES).withSpawnStrategy(MineSpawnStrategy.CAVE))
        .withCustomIcon("dark_cave_world")
        .inSet(WORLD_TYPE)
        .unlockedAfter(GRID_WORLD)
        .unlockedBy(UnlockCondition.specialCompleted(true))
        .register();
    public static final WorldEffectSet EXITS = mustHaveOnlyOne("exits");
    public static final WorldEffect SURFACE_EXITS = WorldEffect.builder("surface_exits")
        .withCustomIcon("surface_exits")
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.changeBiomes(
                biomeModificationBuilder -> biomeModificationBuilder.modifySpecialEffects(builder -> builder.withExitType(BiomeSpecialEffects.ExitType.SURFACE))
            )
        )
        .inSet(EXITS)
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .unlockedByDefault()
        .register();
    public static final WorldEffect CAVE_EXITS = WorldEffect.builder("cave_exits")
        .withCustomIcon("cave_exits")
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.changeBiomes(
                biomeModificationBuilder -> biomeModificationBuilder.modifySpecialEffects(builder -> builder.withExitType(BiomeSpecialEffects.ExitType.CAVE))
            )
        )
        .inSet(EXITS)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState) -> blockState.is(Blocks.DEEPSLATE) && serverLevel.getRandom().nextFloat() < 0.01F))
        .unlockedBy(UnlockCondition.unlocked(CAVE_WORLD))
        .register();
    public static final WorldEffect RARE_SURFACE_EXITS = WorldEffect.builder("rare_surface_exits")
        .withCustomIcon("rare_surface_exits")
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.changeBiomes(
                biomeModificationBuilder -> biomeModificationBuilder.modifySpecialEffects(
                    builder -> builder.withExitType(BiomeSpecialEffects.ExitType.RARE_SURFACE)
                )
            )
        )
        .inSet(EXITS)
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .unlockedBy(UnlockCondition.craftedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.EXIT_EYE)))
        .register();
    public static final WorldEffect EVENT_EXIT = WorldEffect.builder("event_exit").notRandomizable().neverUnlocked().register();
    public static final WorldEffectSet BIOMES = mustHaveAtLeastOne("biome");
    public static final WorldEffect PLAINS = WorldEffect.builder("plains")
        .withItemModelOf(Items.GRASS_BLOCK)
        .addBiomes(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW)
        .unlockedByDefault()
        .inSet(BIOMES)
        .register();
    public static final WorldEffect SAVANNAS = WorldEffect.builder("savannas")
        .withItemModelOf(Items.ACACIA_SAPLING)
        .addBiomes(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA)
        .unlockedByDefault()
        .inSet(BIOMES)
        .register();
    public static final WorldEffect FORESTS = WorldEffect.builder("forests")
        .withItemModelOf(Items.OAK_SAPLING)
        .addBiomes(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.FLOWER_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.GROVE, Biomes.CHERRY_GROVE)
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(BlockTags.LEAVES) && serverLevel.getRandom().nextFloat() < 0.01F))
        .unlockedByWinning()
        .inSet(BIOMES)
        .register();
    public static final WorldEffect TAIGAS = WorldEffect.builder("taigas")
        .withItemModelOf(Items.SPRUCE_SAPLING)
        .addBiomes(Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA)
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(BlockTags.LEAVES) && serverLevel.getRandom().nextFloat() < 0.01F))
        .unlockedByWinning()
        .inSet(BIOMES)
        .register();
    public static final WorldEffect JUNGLES = WorldEffect.builder("jungles")
        .withItemModelOf(Items.JUNGLE_SAPLING)
        .addBiomes(Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.SPARSE_JUNGLE)
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(BlockTags.LEAVES) && serverLevel.getRandom().nextFloat() < 0.01F))
        .unlockedByWinning()
        .inSet(BIOMES)
        .register();
    public static final WorldEffect SNOWY = WorldEffect.builder("snowy")
        .withItemModelOf(Items.SNOWBALL)
        .addBiomes(
            Biomes.SNOWY_PLAINS,
            Biomes.SNOWY_TAIGA,
            Biomes.SNOWY_SLOPES,
            Biomes.SNOWY_BEACH,
            Biomes.COLD_OCEAN,
            Biomes.DEEP_COLD_OCEAN,
            Biomes.FROZEN_OCEAN,
            Biomes.DEEP_FROZEN_OCEAN,
            Biomes.FROZEN_PEAKS,
            Biomes.FROZEN_RIVER
        )
        .inSet(BIOMES)
        .unlockedBy(
            UnlockCondition.blockBreak(
                (serverLevel, blockState) -> (blockState.is(BlockTags.SNOW) || blockState.is(BlockTags.ICE)) && serverLevel.getRandom().nextFloat() < 0.05F
            )
        )
        .unlockedByWinning()
        .register();
    public static final WorldEffect DESERT = WorldEffect.builder("desert")
        .withItemModelOf(Items.SAND)
        .addBiomes(Biomes.DESERT)
        .inSet(BIOMES)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState) -> blockState.is(BlockTags.SAND) && serverLevel.getRandom().nextFloat() < 0.01F))
        .unlockedByWinning()
        .register();
    public static final WorldEffect BADLANDS = WorldEffect.builder("badlands")
        .withItemModelOf(Items.GRAY_TERRACOTTA)
        .addBiomes(Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS, Biomes.DRIPSTONE_CAVES)
        .unlockedBy(
            UnlockCondition.blockBreak(
                (serverLevel, blockState) -> (blockState.is(BlockTags.TERRACOTTA) || blockState.is(Blocks.CLAY)) && serverLevel.getRandom().nextFloat() < 0.05F
            )
        )
        .unlockedByWinning()
        .inSet(BIOMES)
        .register();
    public static final WorldEffect SWAMPS = WorldEffect.builder("swamps")
        .withItemModelOf(Items.MANGROVE_ROOTS)
        .addBiomes(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.LUSH_CAVES)
        .inSet(BIOMES)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState) -> blockState.is(Blocks.FIREFLY_BUSH)))
        .unlockedByWinning()
        .register();
    public static final WorldEffect DARK_FORESTS = WorldEffect.builder("dark_forests")
        .withItemModelOf(Items.CREAKING_HEART)
        .addBiomes(Biomes.DARK_FOREST, Biomes.PALE_GARDEN)
        .inSet(BIOMES)
        .unlockedAfter(FORESTS, JUNGLES, TAIGAS)
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(BlockTags.LEAVES) && serverLevel.getRandom().nextFloat() < 0.01F))
        .unlockedByWinning()
        .register();
    public static final WorldEffect ICE_SPIKES = WorldEffect.builder("ice_spikes")
        .withItemModelOf(Items.PACKED_ICE)
        .addBiomes(Biomes.ICE_SPIKES)
        .inSet(BIOMES)
        .unlockedBy(UnlockCondition.mineCompletedWith(true, SNOWY))
        .unlockedByWinning()
        .register();
    public static final WorldEffect MUSHROOM_FIELDS = WorldEffect.builder("mushroom_fields")
        .withItemModelOf(Items.RED_MUSHROOM)
        .addBiomes(Biomes.MUSHROOM_FIELDS)
        .inSet(BIOMES)
        .unlockedBy(
            UnlockCondition.blockBreak(
                (serverLevel, blockState) -> (blockState.is(Blocks.BROWN_MUSHROOM) || blockState.is(Blocks.RED_MUSHROOM))
                    && serverLevel.getRandom().nextFloat() < 0.1F
            )
        )
        .unlockedByWinning()
        .register();
    public static final WorldEffect NETHER_BARRENS = WorldEffect.builder("nether_barrens")
        .withItemModelOf(Items.NETHERRACK)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.seaLevel(builder.seaLevel() - 64)))
        .addBiomes(Biomes.NETHER_WASTES, Biomes.SOUL_SAND_VALLEY, Biomes.BASALT_DELTAS)
        .inSet(BIOMES)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.OBSIDIAN)))
        .register();
    public static final WorldEffect NETHER_FORESTS = WorldEffect.builder("nether_forests")
        .withItemModelOf(Items.WARPED_FUNGUS)
        .addBiomes(Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.seaLevel(builder.seaLevel() - 64)))
        .inSet(BIOMES)
        .unlockedBy(UnlockCondition.playerKilledEntity(0.2F, EntityType.ENDERMAN))
        .register();
    public static final WorldEffect DEEP_DARK = WorldEffect.builder("deep_dark")
        .withItemModelOf(Items.SCULK)
        .inSet(BIOMES)
        .addBiomes(Biomes.DEEP_DARK)
        .unlockedBy(
            UnlockCondition.blockBreak((serverLevel, blockState, blockPos) -> serverLevel.getRandom().nextFloat() < 0.1F && isDarkPlace(serverLevel, blockPos))
        )
        .register();
    public static final WorldEffect END = WorldEffect.builder("end")
        .withItemModelOf(Items.END_STONE)
        .inSet(BIOMES)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.seaLevel(builder.seaLevel() - 64)))
        .addBiomes(Biomes.THE_END, Biomes.END_HIGHLANDS, Biomes.END_BARRENS, Biomes.END_MIDLANDS, Biomes.SMALL_END_ISLANDS)
        .unlockedBy(UnlockCondition.playerKilledEntity(0.5F, EntityType.BLAZE))
        .register();
    public static final WorldEffect DRY_LAND = WorldEffect.builder("dry_land")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.seaLevel(-64)))
        .unlockedBy(
            UnlockCondition.obtainedItem(
                (serverLevel, serverPlayer, itemStack) -> serverLevel.getBiome(serverPlayer.blockPosition()).is(BiomeTags.IS_BADLANDS)
                    && itemStack.is(Items.LAVA_BUCKET)
            )
        )
        .withItemModelOf(Items.BUCKET)
        .register();
    public static final WorldEffect WATER_WORLD = WorldEffect.builder("water_world")
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.seaLevel(128)))
        .incompatibleWith(DRY_LAND)
        .unlockedBy(UnlockCondition.mineCompletedWith(true, DRY_LAND))
        .withItemModelOf(Items.WATER_BUCKET)
        .register();
    public static final WorldEffectSet PASSIVE_MOBS = mustHaveAtLeastOne("passive_mobs");
    public static final Style PASSIVE_MOBS_STYLE = Style.EMPTY.withColor(ChatFormatting.DARK_GREEN);
    public static final WorldEffect SHEEP = WorldEffect.builder("sheep")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedByDefault()
        .withItemModelOf(Items.SHEEP_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 12, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 4, 4)))
        .register();
    public static final WorldEffect COWS = WorldEffect.builder("cows")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedByDefault()
        .withItemModelOf(Items.COW_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.COW, 4, 4)))
        .register();
    public static final WorldEffect PIGS = WorldEffect.builder("pigs")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedByDefault()
        .withItemModelOf(Items.PIG_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 4, 4)))
        .register();
    public static final WorldEffect CHICKENS = WorldEffect.builder("chickens")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedByDefault()
        .withItemModelOf(Items.CHICKEN_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 4, 4)))
        .register();
    public static final WorldEffect FROGS = WorldEffect.builder("frogs")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedByDefault()
        .withItemModelOf(Items.FROG_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.FROG, 4, 4)))
        .register();
    public static final WorldEffect FOXES = WorldEffect.builder("foxes")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.SWEET_BERRIES)))
        .withItemModelOf(Items.FOX_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.FOX, 1, 3)))
        .register();
    public static final WorldEffect GOATS = WorldEffect.builder("goats")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState, blockPos) -> blockPos.getY() > 128 && serverLevel.getRandom().nextFloat() < 0.1))
        .withItemModelOf(Items.GOAT_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3)))
        .register();
    public static final WorldEffect OCELOTS = WorldEffect.builder("ocelots")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.STRING)))
        .alwaysRandomizable()
        .withItemModelOf(Items.OCELOT_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.OCELOT, 15, 15))
        )
        .register();
    public static final WorldEffect AXOLOTLS = WorldEffect.builder("axolotls")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.AXOLOTL_BUCKET)))
        .alwaysRandomizable()
        .withItemModelOf(Items.AXOLOTL_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .addBiomes(Biomes.LUSH_CAVES)
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.AXOLOTLS, 20, new MobSpawnSettings.SpawnerData(EntityType.AXOLOTL, 15, 15))
        )
        .incompatibleWith(DRY_LAND)
        .register();
    public static final WorldEffect ARMADILLOS = WorldEffect.builder("armadillos")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.craftedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.BRUSH)))
        .withItemModelOf(Items.ARMADILLO_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.ARMADILLO, 1, 3))
        )
        .register();
    public static final WorldEffect MOOSHROOMS = WorldEffect.builder("mooshrooms")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(
            UnlockCondition.blockBreak(
                (serverLevel, blockState) -> serverLevel.getRandom().nextFloat() < 0.1
                    && (blockState.is(Blocks.RED_MUSHROOM) || blockState.is(Blocks.BROWN_MUSHROOM))
            )
        )
        .withItemModelOf(Items.MOOSHROOM_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.MOOSHROOM, 1, 3))
        )
        .register();
    public static final WorldEffect PANDAS = WorldEffect.builder("pandas")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.usedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.BAMBOO)))
        .withItemModelOf(Items.PANDA_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 100, new MobSpawnSettings.SpawnerData(EntityType.PANDA, 3, 5)))
        .register();
    public static final WorldEffect PARROTS = WorldEffect.builder("parrots")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.usedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.COOKIE)))
        .withItemModelOf(Items.PARROT_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 100, new MobSpawnSettings.SpawnerData(EntityType.PARROT, 3, 5)))
        .register();
    public static final WorldEffect RABBITS = WorldEffect.builder("rabbits")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.playerTookDamage((serverLevel, serverPlayer, damageSource, float_) -> damageSource.is(DamageTypes.FALL) && float_ > 10.0F))
        .withItemModelOf(Items.RABBIT_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 100, new MobSpawnSettings.SpawnerData(EntityType.PARROT, 3, 5)))
        .register();
    public static final WorldEffect SNIFFERS = WorldEffect.builder("sniffers")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(BlockTags.FLOWERS) && serverLevel.getRandom().nextFloat() < 0.05F))
        .withItemModelOf(Items.SNIFFER_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SNIFFER, 1, 2)))
        .register();
    public static final WorldEffect STRIDERS = WorldEffect.builder("striders")
        .withNameStyle(PASSIVE_MOBS_STYLE)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.SADDLE)))
        .withItemModelOf(Items.STRIDER_SPAWN_EGG)
        .inSet(PASSIVE_MOBS)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 25, new MobSpawnSettings.SpawnerData(EntityType.STRIDER, 1, 2)))
        .register();
    public static final WorldEffectSet HOSTILE_MOBS = mustHaveAtLeastOne("hostile_mobs");
    public static final Style HOSTILE_MOB_STYLE = Style.EMPTY.withColor(ChatFormatting.RED);
    public static final WorldEffect ZOMBIES = WorldEffect.builder("zombies")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.ZOMBIE_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .alwaysRandomizable()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 95, new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE, 4, 4)))
        .register();
    public static final WorldEffect SKELETONS = WorldEffect.builder("skeletons")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.SKELETON_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .alwaysRandomizable()
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.SKELETON, 4, 4))
        )
        .register();
    public static final WorldEffect SPIDERS = WorldEffect.builder("spiders")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.SPIDER_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .alwaysRandomizable()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.SPIDER, 4, 4)))
        .register();
    public static final WorldEffect CAVE_SPIDERS = WorldEffect.builder("cave_spiders")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.CAVE_SPIDER_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(
            UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.2F && entity instanceof Spider)
        )
        .unlockedByWinning()
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 50, new MobSpawnSettings.SpawnerData(EntityType.CAVE_SPIDER, 4, 4))
        )
        .register();
    public static final WorldEffect CREEPERS = WorldEffect.builder("creepers")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.CREEPER_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .alwaysRandomizable()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.CREEPER, 4, 4)))
        .register();
    public static final WorldEffect SLIMES = WorldEffect.builder("slimes")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.SLIME_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .alwaysRandomizable()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.SLIME, 4, 4)))
        .register();
    public static final WorldEffect ENDERMEN = WorldEffect.builder("endermen")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.ENDERMAN_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedAfter(ZOMBIES, SKELETONS, CREEPERS, SPIDERS)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.ENDERMAN, 1, 4)))
        .register();
    public static final WorldEffect WITCHES = WorldEffect.builder("witches")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.WITCH_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedAfter(ZOMBIES, SKELETONS, CREEPERS, SPIDERS)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> serverLevel.getRandom().nextFloat() < 0.05F && entity.getType().getCategory() == MobCategory.MONSTER
            )
        )
        .unlockedByWinning()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 5, new MobSpawnSettings.SpawnerData(EntityType.WITCH, 1, 1)))
        .register();
    public static final WorldEffect MAGMA_CUBES = WorldEffect.builder("magma_cubes")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.MAGMA_CUBE_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.MAGMA_CREAM) || itemStack.is(Items.MAGMA_BLOCK)))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.MAGMA_CUBE, 2, 5))
        )
        .register();
    public static final WorldEffect BLAZES = WorldEffect.builder("blazes")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.BLAZE_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState) -> blockState.is(Blocks.NETHER_QUARTZ_ORE) || blockState.is(Blocks.NETHER_GOLD_ORE)))
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.BLAZE, 2, 3)))
        .register();
    public static final WorldEffect BREEZES = WorldEffect.builder("breezes")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.BREEZE_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy(UnlockCondition.obtainedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(Items.TRIAL_KEY)))
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.BREEZE, 2, 3)))
        .register();
    public static final WorldEffect PILLAGERS = WorldEffect.builder("pillagers")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.PILLAGER_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.PILLAGER, 1, 5)))
        .register();
    public static final WorldEffect VINDICATORS = WorldEffect.builder("vindicators")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.VINDICATOR_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy()
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.VINDICATOR, 1, 1))
        )
        .register();
    public static final WorldEffect EVOKERS = WorldEffect.builder("evokers")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.EVOKER_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.EVOKER, 1, 1)))
        .register();
    public static final WorldEffect RAVAGERS = WorldEffect.builder("ravagers")
        .inSet(HOSTILE_MOBS)
        .withItemModelOf(Items.RAVAGER_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .unlockedBy()
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 1, new MobSpawnSettings.SpawnerData(EntityType.RAVAGER, 1, 1)))
        .register();
    public static final WorldEffect ILLUSIONERS = WorldEffect.builder("illusioners")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withCustomIcon("illusioners")
        .unlockedBy()
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 1, new MobSpawnSettings.SpawnerData(EntityType.ILLUSIONER, 1, 1))
        )
        .register();
    public static final WorldEffect GUARDIANS = WorldEffect.builder("guardians")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.GUARDIAN_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> entity.getType().is(EntityTypeTags.AQUATIC)))
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(EntityType.GUARDIAN, 1, 1)))
        .register();
    public static final WorldEffect ENDERMITES = WorldEffect.builder("endermites")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.ENDERMITE_SPAWN_EGG)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState) -> blockState.is(Blocks.END_STONE) && serverLevel.getRandom().nextFloat() < 0.1))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.ENDERMITE, 2, 4))
        )
        .register();
    public static final WorldEffect SHULKERS = WorldEffect.builder("shulkers")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.SHULKER_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity(0.1F, EntityType.ENDERMITE))
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 50, new MobSpawnSettings.SpawnerData(EntityType.SHULKER, 1, 1)))
        .register();
    public static final WorldEffect GHASTS = WorldEffect.builder("ghasts")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.GHAST_SPAWN_EGG)
        .unlockedBy(UnlockCondition.blockBreak((serverLevel, blockState) -> blockState.is(Blocks.BONE_BLOCK)))
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 50, new MobSpawnSettings.SpawnerData(EntityType.GHAST, 1, 1)))
        .register();
    public static final WorldEffect ZOMBIFIED_PIGLINS = WorldEffect.builder("zombified_piglins")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.ZOMBIFIED_PIGLIN_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> entity instanceof Pig pig && pig.isOnFire()))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.ZOMBIFIED_PIGLIN, 4, 4))
        )
        .register();
    public static final WorldEffect PIGLINS = WorldEffect.builder("piglins")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.PIGLIN_SPAWN_EGG)
        .unlockedBy(UnlockCondition.fedAnimal((serverLevel, serverPlayer, animal, itemStack) -> animal instanceof Pig pig && itemStack.is(Items.GOLDEN_CARROT)))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 100, new MobSpawnSettings.SpawnerData(EntityType.PIGLIN, 4, 4))
                .addMobSpawn(MobCategory.MONSTER, 2, new MobSpawnSettings.SpawnerData(EntityType.PIGLIN_BRUTE, 1, 1))
                .changeDimensionType(dimensionType -> dimensionType.asPiglinSafe())
        )
        .register();
    public static final WorldEffect WITHER_SKELETONS = WorldEffect.builder("wither_skeletons")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.ZOMBIFIED_PIGLIN_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity(0.1F, EntityType.SKELETON))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(EntityType.WITHER_SKELETON, 1, 3))
        )
        .register();
    public static final WorldEffect BEES = WorldEffect.builder("bees")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(Style.EMPTY.withColor(ChatFormatting.GREEN))
        .withItemModelOf(Items.BEE_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> entity instanceof Bee))
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.CREATURE, 250, new MobSpawnSettings.SpawnerData(EntityType.BEE, 5, 5)))
        .register();
    public static final WorldEffect HOGLINS = WorldEffect.builder("hoglins")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.HOGLIN_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity(0.01F, EntityType.PIG))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(EntityType.HOGLIN, 1, 3))
                .changeDimensionType(dimensionType -> dimensionType.asPiglinSafe())
        )
        .register();
    public static final WorldEffect ZOGLINS = WorldEffect.builder("zoglins")
        .inSet(HOSTILE_MOBS)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .withItemModelOf(Items.ZOGLIN_SPAWN_EGG)
        .unlockedBy(
            UnlockCondition.playerKilledEntity(
                (serverLevel, serverPlayer, entity) -> entity instanceof Zombie zombie && zombie.getBlockStateOn().is(BlockTags.NYLIUM)
            )
        )
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.addMobSpawn(MobCategory.MONSTER, 2, new MobSpawnSettings.SpawnerData(EntityType.ZOGLIN, 1, 3)))
        .register();
    public static final WorldEffect ICY = WorldEffect.builder("icy")
        .withNameStyle(Style.EMPTY.withColor(ChatFormatting.BLUE))
        .withItemModelOf(Items.BLUE_ICE)
        .unlockedBy(UnlockCondition.usedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(ItemTags.BOATS)))
        .xpModifier(2.0F)
        .register();
    public static final WorldEffect BOUNCY = WorldEffect.builder("bouncy")
        .withNameStyle(Style.EMPTY.withColor(ChatFormatting.GREEN))
        .withItemModelOf(Items.SLIME_BLOCK)
        .unlockedBy(UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> entity instanceof Slime))
        .xpModifier(2.0F)
        .register();
    public static final WorldEffectSet BASE_STONE = mustHaveOnlyOne("base_stone");
    public static final WorldEffect STONE = WorldEffect.builder("base_stone").inSet(BASE_STONE).withItemModelOf(Items.STONE).unlockedByDefault().register();
    public static final WorldEffect BLACKSTONE = WorldEffect.builder("base_blackstone")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.BLACKSTONE)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.BLACKSTONE.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.BLACKSTONE) && serverLevel.getRandom().nextFloat() < 0.1F))
        .unlockedByWinning()
        .alwaysRandomizable()
        .register();
    public static final WorldEffect DIORITE = WorldEffect.builder("base_diorite")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.DIORITE)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.DIORITE.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.DIORITE) && serverLevel.getRandom().nextFloat() < 0.1F))
        .unlockedByWinning()
        .alwaysRandomizable()
        .register();
    public static final WorldEffect ANDESITE = WorldEffect.builder("base_andesite")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.ANDESITE)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.ANDESITE.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.ANDESITE) && serverLevel.getRandom().nextFloat() < 0.1F))
        .unlockedByWinning()
        .alwaysRandomizable()
        .register();
    public static final WorldEffect GRANITE = WorldEffect.builder("base_granite")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.GRANITE)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.GRANITE.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.GRANITE) && serverLevel.getRandom().nextFloat() < 0.1F))
        .unlockedByWinning()
        .alwaysRandomizable()
        .register();
    public static final WorldEffect TUFF = WorldEffect.builder("base_tuff")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.TUFF)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.TUFF.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.TUFF) && serverLevel.getRandom().nextFloat() < 0.1F))
        .unlockedByWinning()
        .alwaysRandomizable()
        .register();
    public static final WorldEffect DEEPSLATE = WorldEffect.builder("base_deepslate")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.DEEPSLATE)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.DEEPSLATE.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.DEEPSLATE) && serverLevel.getRandom().nextFloat() < 0.1F))
        .unlockedByWinning()
        .alwaysRandomizable()
        .register();
    public static final WorldEffect END_STONE = WorldEffect.builder("base_end_stone")
        .inSet(BASE_STONE)
        .withItemModelOf(Items.END_STONE)
        .modifyingWorldGen(worldGenBuilder -> worldGenBuilder.changeNoiseGeneration(builder -> builder.defaultBlock(Blocks.END_STONE.defaultBlockState())))
        .unlockedBy(UnlockCondition.blockDrops((serverLevel, blockState) -> blockState.is(Blocks.END_STONE) && serverLevel.getRandom().nextFloat() < 0.1F))
        .register();
    public static final Style CHALLENGE_STYLE = Style.EMPTY.withColor(ChatFormatting.LIGHT_PURPLE);
    public static final WorldEffect ONE_HP = WorldEffect.builder("one_hp")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.POTION)
        .unlockedBy(UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> serverPlayer.getHealth() <= 1.0F))
        .xpModifier(4.0F)
        .register();
    public static final WorldEffect WEDNESDAY_FROGS = WorldEffect.builder("wednesday_frogs")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.FROG_SPAWN_EGG)
        .unlockedBy(UnlockCondition.playerKilledEntity((serverLevel, serverPlayer, entity) -> entity instanceof Frog))
        .xpModifier(1.2F)
        .register();
    public static final WorldEffect UNIVERSAL_ANGER = WorldEffect.builder("universal_anger")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.ROTTEN_FLESH)
        .unlockedBy(UnlockCondition.mineCompletedWith(true, BEES))
        .xpModifier(2.0F)
        .register();
    public static final WorldEffect SOUL_LINK = WorldEffect.builder("soul_link")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.LEAD)
        .unlockedBy(UnlockCondition.mineCompletedWith(true, ONE_HP))
        .xpModifier(2.0F)
        .multiplayerOnly()
        .register();
    public static final WorldEffect ETERNAL_NIGHT = WorldEffect.builder("eternal_night")
        .withItemModelOf(Items.BLUE_DYE)
        .withNameStyle(CHALLENGE_STYLE)
        .onMineEnter(serverLevel -> {
            serverLevel.theGame().overworld().setDayTime(18000L);
            serverLevel.theGame().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, serverLevel.theGame());
        })
        .onMineLeave(serverLevel -> serverLevel.theGame().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, serverLevel.theGame()))
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .xpModifier(5.0F)
        .requiresUnlockCount(20)
        .register();
    public static final WorldEffect ETERNAL_RAIN = WorldEffect.builder("eternal_rain")
        .withItemModelOf(Items.BLACK_DYE)
        .withNameStyle(CHALLENGE_STYLE)
        .onMineEnter(serverLevel -> {
            serverLevel.setRainLevel(1.0F);
            serverLevel.theGame().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, serverLevel.theGame());
        })
        .onMineLeave(serverLevel -> {
            serverLevel.setRainLevel(0.0F);
            serverLevel.theGame().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(true, serverLevel.theGame());
        })
        .unlockedBy(UnlockCondition.mineCompletedWith(true, ETERNAL_NIGHT))
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .xpModifier(2.0F)
        .register();
    public static final WorldEffect ETERNAL_LIGHTNING = WorldEffect.builder("eternal_lightning")
        .withItemModelOf(Items.YELLOW_DYE)
        .withNameStyle(CHALLENGE_STYLE)
        .onMineEnter(serverLevel -> {
            serverLevel.setThunderLevel(1.0F);
            serverLevel.setRainLevel(1.0F);
            serverLevel.theGame().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, serverLevel.theGame());
        })
        .onMineLeave(serverLevel -> {
            serverLevel.setThunderLevel(0.0F);
            serverLevel.setRainLevel(0.0F);
            serverLevel.theGame().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(true, serverLevel.theGame());
        })
        .unlockedBy(UnlockCondition.mineCompletedWith(true, ETERNAL_RAIN))
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .xpModifier(5.0F)
        .register();
    public static final WorldEffect INSOMIAC = WorldEffect.builder("insomniacs")
        .withItemModelOf(Items.PHANTOM_SPAWN_EGG)
        .withNameStyle(HOSTILE_MOB_STYLE)
        .onPlayerMineEnter(serverPlayer -> serverPlayer.getStats().setValue(serverPlayer, Stats.CUSTOM.get(Stats.TIME_SINCE_REST), 72000))
        .unlockedBy(UnlockCondition.mineCompletedWith(true, ETERNAL_NIGHT))
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .xpModifier(2.0F)
        .register();
    public static final WorldEffect NO_DROPS = WorldEffect.builder("no_drops")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.DIRT)
        .requiresUnlockCount(20)
        .xpModifier(5.0F)
        .register();
    public static final WorldEffect ULTRAWARM = WorldEffect.builder("ultrawarm")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.LAVA_BUCKET)
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.changeDimensionType(DimensionType::madeUltrawarm)
                .changeBiomes(
                    biomeModificationBuilder -> biomeModificationBuilder.modifyClimate(builder -> builder.temperature(builder.temperature() + 1.0F))
                        .modifySpecialEffects(builder -> builder.skyColor(ARGB.color(234, 178, 255)))
                )
                .changeNoiseGeneration(builder -> builder.defaultFluid(Blocks.LAVA.defaultBlockState()))
        )
        .unlockedBy(UnlockCondition.playerTookDamage((serverLevel, serverPlayer, damageSource, float_) -> damageSource.is(DamageTypes.LAVA)))
        .unlockedByWinning()
        .requiresUnlockCount(20)
        .register();
    public static final WorldEffect EXPLOSIVE_TRAPS = WorldEffect.builder("explosive_traps")
        .withNameStyle(CHALLENGE_STYLE)
        .withItemModelOf(Items.TNT)
        .xpModifier(1.5F)
        .incompatibleWith(WATER_WORLD, CAVE_WORLD, DARK_CAVE_WORLD)
        .unlockedBy(UnlockCondition.mineWon((serverLevel, serverPlayer) -> serverLevel.theGame().getAllLevels().size() > 10))
        .register();
    public static final WorldEffect FISH_OUT_OF_WATER = WorldEffect.builder("fish_out_of_water")
        .withItemModelOf(Items.TROPICAL_FISH)
        .withNameStyle(CHALLENGE_STYLE)
        .unlockedBy(UnlockCondition.usedItem((serverLevel, serverPlayer, itemStack) -> itemStack.is(ItemTags.FISHING_ENCHANTABLE)))
        .incompatibleWith(DRY_LAND)
        .xpModifier(5.0F)
        .notRandomizable()
        .register();
    public static final WorldEffect KUIPER_WORLD = WorldEffect.builder("kuiper_world")
        .onMineEnter(serverLevel -> {
            serverLevel.theGame().overworld().setDayTime(18000L);
            serverLevel.theGame().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, serverLevel.theGame());
        })
        .onMineLeave(serverLevel -> serverLevel.theGame().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(true, serverLevel.theGame()))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.withCustomChunkGenerator(
                (provider, biomeSource, holder) -> {
                    HolderGetter<Biome> holderGetter = provider.lookupOrThrow(Registries.BIOME);
                    FlatLevelGeneratorSettings flatLevelGeneratorSettings = new FlatLevelGeneratorSettings(
                        Optional.of(HolderSet.direct()), holderGetter.getOrThrow(Biomes.THE_VOID), List.of()
                    );
                    flatLevelGeneratorSettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.AIR));
                    flatLevelGeneratorSettings.updateLayers();
                    return new FlatLevelSource(flatLevelGeneratorSettings);
                }
            )
        )
        .neverUnlocked()
        .withCustomIcon("kuiper_world")
        .register();
    public static final WorldEffect ENDER_DRAGON_BOSS_FIGHT = WorldEffect.builder("ender_dragon_boss_fight")
        .withItemModelOf(Items.ENDER_DRAGON_SPAWN_EGG)
        .onMineEnter(serverLevel -> serverLevel.startEvent(new EndDragonBattle()))
        .modifyingWorldGen(
            worldGenBuilder -> worldGenBuilder.changeBiomes(
                biomeModificationBuilder -> biomeModificationBuilder.modifyGenerationSettings(
                    plainBuilder -> plainBuilder.addFeature(
                        GenerationStep.Decoration.TOP_LAYER_MODIFICATION, worldGenBuilder.getOrThrow(EndPlacements.END_PLATFORM)
                    )
                )
            )
        )
        .neverUnlocked()
        .notRandomizable()
        .incompatibleWith(CAVE_WORLD, DARK_CAVE_WORLD)
        .register();
    public static final WorldEffect ANGRY_GHAST_BOSS_FIGHT = WorldEffect.builder("angry_ghast_boss_fight")
        .withItemModelOf(Items.GHAST_TEAR)
        .onMineEnter(
            serverLevel -> serverLevel.startEvent(
                Battle.builder(serverLevel, "angry_ghast")
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.ANGRY_GHAST)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(25, 25, 25)))
                            )
                            .noBossBar()
                            .countdownLabel(Component.translatable("world.event.angry_ghast"))
                            .ticksDelay(1200)
                    )
                    .build()
            )
        )
        .neverUnlocked()
        .notRandomizable()
        .register();
    public static final WorldEffect RAID = WorldEffect.builder("raid")
        .withItemModelOf(Items.OMINOUS_BOTTLE)
        .onMineEnter(serverLevel -> serverLevel.startEvent(new RaidEvent()))
        .onPlayerMineEnter(serverPlayer -> serverPlayer.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, -1)))
        .neverUnlocked()
        .notRandomizable()
        .register();
    public static final WorldEffect WITHER_BOSS_FIGHT = WorldEffect.builder("wither_boss_fight")
        .withItemModelOf(Items.WITHER_SPAWN_EGG)
        .onMineEnter(
            serverLevel -> serverLevel.startEvent(
                Battle.builder(serverLevel, "wither")
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.WITHER)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .noBossBar()
                            .countdownLabel(Component.translatable("world.event.wither"))
                            .ticksDelay(600)
                    )
                    .build()
            )
        )
        .neverUnlocked()
        .notRandomizable()
        .register();
    public static final WorldEffect THE_ENDERMAN_BOSS_FIGHT = WorldEffect.builder("the_enderman_boss_fight")
        .withItemModelOf(Items.ENDER_PEARL)
        .onMineEnter(
            serverLevel -> serverLevel.startEvent(
                Battle.builder(serverLevel, "enderman")
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.ENDERMAN)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .countdownLabel(Component.translatable("world.event.enderman"))
                            .ticksDelay(600)
                    )
                    .build()
            )
        )
        .neverUnlocked()
        .notRandomizable()
        .register();
    public static final WorldEffect SPOOKY_SCARY_SKELETONS = WorldEffect.builder("spooky_scary_skeletons_boss_fight")
        .withItemModelOf(Items.SKELETON_SKULL)
        .onMineEnter(
            serverLevel -> serverLevel.startEvent(
                Battle.builder(serverLevel, "spooky_scary_skeletons")
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.SKELETON)
                                    .count(10)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .ticksDelay(600)
                    )
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.WITHER_SKELETON)
                                    .count(10)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .ticksDelay(600)
                    )
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.WITHER_SKELETON)
                                    .count(20)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .spawns(
                                builderx -> builderx.type(EntityType.SKELETON)
                                    .count(20)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .ticksDelay(600)
                    )
                    .build()
            )
        )
        .neverUnlocked()
        .notRandomizable()
        .register();
    public static final WorldEffect WARDEN_BOSS_FIGHT = WorldEffect.builder("warden_boss_fight")
        .withItemModelOf(Items.WARDEN_SPAWN_EGG)
        .onMineEnter(
            serverLevel -> serverLevel.startEvent(
                Battle.builder(serverLevel, "warden")
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.WARDEN).withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.WARDEN_ARENA))
                            )
                            .noBossBar()
                            .countdownLabel(Component.translatable("world.event.warden"))
                    )
                    .build()
            )
        )
        .unlockedBy(
            UnlockCondition.blockBreak(
                (serverLevel, blockState) -> blockState.is(Blocks.AMETHYST_BLOCK)
                    || blockState.is(Blocks.AMETHYST_CLUSTER)
                    || blockState.is(Blocks.BUDDING_AMETHYST)
                    || blockState.is(Blocks.SMALL_AMETHYST_BUD)
                    || blockState.is(Blocks.MEDIUM_AMETHYST_BUD)
                    || blockState.is(Blocks.LARGE_AMETHYST_BUD)
            )
        )
        .notRandomizable()
        .register();
    public static final WorldEffect SMALL_BUT_DEADLY = WorldEffect.builder("small_but_deadly_boss_fight")
        .withItemModelOf(Items.SILVERFISH_SPAWN_EGG)
        .addBiomes(Biomes.WINDSWEPT_GRAVELLY_HILLS)
        .onMineEnter(
            serverLevel -> serverLevel.startEvent(
                Battle.builder(serverLevel, "small_but_deadly")
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.SILVERFISH)
                                    .count(25)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .ticksDelay(300)
                    )
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.SILVERFISH)
                                    .count(25)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .spawns(
                                builderx -> builderx.type(EntityType.ZOMBIE)
                                    .useBabyMobs(true)
                                    .count(3)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .ticksDelay(600)
                    )
                    .withWave(
                        builder -> builder.spawns(
                                builderx -> builderx.type(EntityType.SILVERFISH)
                                    .count(30)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .spawns(
                                builderx -> builderx.type(EntityType.ZOMBIE)
                                    .useBabyMobs(true)
                                    .count(4)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .spawns(
                                builderx -> builderx.type(EntityType.VEX)
                                    .count(3)
                                    .withSpawnStrategy(builderxx -> builderxx.type(Battle.SpawnType.NEAR_PLAYER).range(40).offset(new BlockPos(0, 3, 0)))
                            )
                            .ticksDelay(1200)
                    )
                    .build()
            )
        )
        .neverUnlocked()
        .notRandomizable()
        .register();

    public static boolean isDarkPlace(ServerLevel serverLevel, BlockPos blockPos) {
        for (BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-1, -1, -1), blockPos.offset(1, 1, 1))) {
            if (serverLevel.getMaxLocalRawBrightness(blockPos2) > 0) {
                return false;
            }
        }

        return true;
    }

    public static WorldEffect bootstrap(Registry<WorldEffect> registry) {
        return ONE_HP;
    }

    public static WorldEffectSet sets(Registry<WorldEffectSet> registry) {
        return WORLD_TYPE;
    }

    public static WorldEffectSet mustHaveAtLeastOne(String string) {
        return Registry.register(BuiltInRegistries.WORLD_EFFECT_SET, string, new WorldEffectSet(false));
    }

    public static WorldEffectSet mustHaveOnlyOne(String string) {
        return Registry.register(BuiltInRegistries.WORLD_EFFECT_SET, string, new WorldEffectSet(true));
    }

    public static ItemStack createEffectItem(WorldEffect worldEffect, boolean bl) {
        return createEffectItem(Component.translatable("item.minecraft.mine_ingredient.desc", worldEffect.name()), bl, List.of(worldEffect));
    }

    public static ItemStack createEffectItem(Component component, boolean bl, List<WorldEffect> list) {
        ItemStack itemStack = Items.MINE_INGREDIENT.getDefaultInstance();
        itemStack.set(DataComponents.WORLD_MODIFIERS, new WorldModifiers(list, list.size() <= 1));
        itemStack.set(DataComponents.ITEM_NAME, component);
        if (bl) {
            itemStack.set(DataComponents.WORLD_EFFECT_UNLOCK, Unit.INSTANCE);
        }

        return itemStack;
    }

    public static <T extends WorldEffectComponent> Stream<T> componentsOfType(List<WorldEffect> list, Class<T> class_) {
        return list.stream().flatMap(worldEffect -> worldEffect.componentsOfType(class_));
    }

    public static void boop() {
    }
}

