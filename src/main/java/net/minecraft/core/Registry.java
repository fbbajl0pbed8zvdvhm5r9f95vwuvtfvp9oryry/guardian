package net.minecraft.core;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Keyable;
import com.mojang.serialization.Lifecycle;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.ChatType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProviderType;
import net.minecraft.util.valueproviders.IntProviderType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.animal.FrogVariant;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.entity.decoration.PaintingVariants;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.schedule.Schedule;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.BiomeSources;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGenerators;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSourceType;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSizeType;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.heightproviders.HeightProviderType;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTestType;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTestType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import net.minecraft.world.level.storage.loot.providers.nbt.LootNbtProviderType;
import net.minecraft.world.level.storage.loot.providers.nbt.NbtProviders;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import net.minecraft.world.level.storage.loot.providers.score.LootScoreProviderType;
import net.minecraft.world.level.storage.loot.providers.score.ScoreboardNameProviders;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

public abstract class Registry<T> implements Keyable, IdMap<T> {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, Supplier<?>> LOADERS = Maps.newLinkedHashMap();
    public static final ResourceLocation ROOT_REGISTRY_NAME = new ResourceLocation("root");
    protected static final WritableRegistry<WritableRegistry<?>> WRITABLE_REGISTRY = new MappedRegistry(createRegistryKey("root"), Lifecycle.stable());
    public static final Registry<? extends Registry<?>> REGISTRY;
    public static final ResourceKey<Registry<SoundEvent>> SOUND_EVENT_REGISTRY;
    public static final ResourceKey<Registry<Fluid>> FLUID_REGISTRY;
    public static final ResourceKey<Registry<MobEffect>> MOB_EFFECT_REGISTRY;
    public static final ResourceKey<Registry<Block>> BLOCK_REGISTRY;
    public static final ResourceKey<Registry<Enchantment>> ENCHANTMENT_REGISTRY;
    public static final ResourceKey<Registry<EntityType<?>>> ENTITY_TYPE_REGISTRY;
    public static final ResourceKey<Registry<Item>> ITEM_REGISTRY;
    public static final ResourceKey<Registry<Potion>> POTION_REGISTRY;
    public static final ResourceKey<Registry<ParticleType<?>>> PARTICLE_TYPE_REGISTRY;
    public static final ResourceKey<Registry<BlockEntityType<?>>> BLOCK_ENTITY_TYPE_REGISTRY;
    public static final ResourceKey<Registry<PaintingVariant>> PAINTING_VARIANT_REGISTRY;
    public static final ResourceKey<Registry<ResourceLocation>> CUSTOM_STAT_REGISTRY;
    public static final ResourceKey<Registry<ChunkStatus>> CHUNK_STATUS_REGISTRY;
    public static final ResourceKey<Registry<RuleTestType<?>>> RULE_TEST_REGISTRY;
    public static final ResourceKey<Registry<PosRuleTestType<?>>> POS_RULE_TEST_REGISTRY;
    public static final ResourceKey<Registry<MenuType<?>>> MENU_REGISTRY;
    public static final ResourceKey<Registry<RecipeType<?>>> RECIPE_TYPE_REGISTRY;
    public static final ResourceKey<Registry<RecipeSerializer<?>>> RECIPE_SERIALIZER_REGISTRY;
    public static final ResourceKey<Registry<Attribute>> ATTRIBUTE_REGISTRY;
    public static final ResourceKey<Registry<GameEvent>> GAME_EVENT_REGISTRY;
    public static final ResourceKey<Registry<PositionSourceType<?>>> POSITION_SOURCE_TYPE_REGISTRY;
    public static final ResourceKey<Registry<StatType<?>>> STAT_TYPE_REGISTRY;
    public static final ResourceKey<Registry<VillagerType>> VILLAGER_TYPE_REGISTRY;
    public static final ResourceKey<Registry<VillagerProfession>> VILLAGER_PROFESSION_REGISTRY;
    public static final ResourceKey<Registry<PoiType>> POINT_OF_INTEREST_TYPE_REGISTRY;
    public static final ResourceKey<Registry<MemoryModuleType<?>>> MEMORY_MODULE_TYPE_REGISTRY;
    public static final ResourceKey<Registry<SensorType<?>>> SENSOR_TYPE_REGISTRY;
    public static final ResourceKey<Registry<Schedule>> SCHEDULE_REGISTRY;
    public static final ResourceKey<Registry<Activity>> ACTIVITY_REGISTRY;
    public static final ResourceKey<Registry<LootPoolEntryType>> LOOT_ENTRY_REGISTRY;
    public static final ResourceKey<Registry<LootItemFunctionType>> LOOT_FUNCTION_REGISTRY;
    public static final ResourceKey<Registry<LootItemConditionType>> LOOT_ITEM_REGISTRY;
    public static final ResourceKey<Registry<LootNumberProviderType>> LOOT_NUMBER_PROVIDER_REGISTRY;
    public static final ResourceKey<Registry<LootNbtProviderType>> LOOT_NBT_PROVIDER_REGISTRY;
    public static final ResourceKey<Registry<LootScoreProviderType>> LOOT_SCORE_PROVIDER_REGISTRY;
    public static final ResourceKey<Registry<ArgumentTypeInfo<?, ?>>> COMMAND_ARGUMENT_TYPE_REGISTRY;
    public static final ResourceKey<Registry<DimensionType>> DIMENSION_TYPE_REGISTRY;
    public static final ResourceKey<Registry<Level>> DIMENSION_REGISTRY;
    public static final ResourceKey<Registry<LevelStem>> LEVEL_STEM_REGISTRY;
    public static final DefaultedRegistry<GameEvent> GAME_EVENT;
    public static final Registry<SoundEvent> SOUND_EVENT;
    public static final DefaultedRegistry<Fluid> FLUID;
    public static final Registry<MobEffect> MOB_EFFECT;
    public static final DefaultedRegistry<Block> BLOCK;
    public static final Registry<Enchantment> ENCHANTMENT;
    public static final DefaultedRegistry<EntityType<?>> ENTITY_TYPE;
    public static final DefaultedRegistry<Item> ITEM;
    public static final DefaultedRegistry<Potion> POTION;
    public static final Registry<ParticleType<?>> PARTICLE_TYPE;
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE;
    public static final DefaultedRegistry<PaintingVariant> PAINTING_VARIANT;
    public static final Registry<ResourceLocation> CUSTOM_STAT;
    public static final DefaultedRegistry<ChunkStatus> CHUNK_STATUS;
    public static final Registry<RuleTestType<?>> RULE_TEST;
    public static final Registry<PosRuleTestType<?>> POS_RULE_TEST;
    public static final Registry<MenuType<?>> MENU;
    public static final Registry<RecipeType<?>> RECIPE_TYPE;
    public static final Registry<RecipeSerializer<?>> RECIPE_SERIALIZER;
    public static final Registry<Attribute> ATTRIBUTE;
    public static final Registry<PositionSourceType<?>> POSITION_SOURCE_TYPE;
    public static final Registry<ArgumentTypeInfo<?, ?>> COMMAND_ARGUMENT_TYPE;
    public static final Registry<StatType<?>> STAT_TYPE;
    public static final DefaultedRegistry<VillagerType> VILLAGER_TYPE;
    public static final DefaultedRegistry<VillagerProfession> VILLAGER_PROFESSION;
    public static final Registry<PoiType> POINT_OF_INTEREST_TYPE;
    public static final DefaultedRegistry<MemoryModuleType<?>> MEMORY_MODULE_TYPE;
    public static final DefaultedRegistry<SensorType<?>> SENSOR_TYPE;
    public static final Registry<Schedule> SCHEDULE;
    public static final Registry<Activity> ACTIVITY;
    public static final Registry<LootPoolEntryType> LOOT_POOL_ENTRY_TYPE;
    public static final Registry<LootItemFunctionType> LOOT_FUNCTION_TYPE;
    public static final Registry<LootItemConditionType> LOOT_CONDITION_TYPE;
    public static final Registry<LootNumberProviderType> LOOT_NUMBER_PROVIDER_TYPE;
    public static final Registry<LootNbtProviderType> LOOT_NBT_PROVIDER_TYPE;
    public static final Registry<LootScoreProviderType> LOOT_SCORE_PROVIDER_TYPE;
    public static final ResourceKey<Registry<FloatProviderType<?>>> FLOAT_PROVIDER_TYPE_REGISTRY;
    public static final Registry<FloatProviderType<?>> FLOAT_PROVIDER_TYPES;
    public static final ResourceKey<Registry<IntProviderType<?>>> INT_PROVIDER_TYPE_REGISTRY;
    public static final Registry<IntProviderType<?>> INT_PROVIDER_TYPES;
    public static final ResourceKey<Registry<HeightProviderType<?>>> HEIGHT_PROVIDER_TYPE_REGISTRY;
    public static final Registry<HeightProviderType<?>> HEIGHT_PROVIDER_TYPES;
    public static final ResourceKey<Registry<BlockPredicateType<?>>> BLOCK_PREDICATE_TYPE_REGISTRY;
    public static final Registry<BlockPredicateType<?>> BLOCK_PREDICATE_TYPES;
    public static final ResourceKey<Registry<NoiseGeneratorSettings>> NOISE_GENERATOR_SETTINGS_REGISTRY;
    public static final ResourceKey<Registry<ConfiguredWorldCarver<?>>> CONFIGURED_CARVER_REGISTRY;
    public static final ResourceKey<Registry<ConfiguredFeature<?, ?>>> CONFIGURED_FEATURE_REGISTRY;
    public static final ResourceKey<Registry<PlacedFeature>> PLACED_FEATURE_REGISTRY;
    public static final ResourceKey<Registry<Structure>> STRUCTURE_REGISTRY;
    public static final ResourceKey<Registry<StructureSet>> STRUCTURE_SET_REGISTRY;
    public static final ResourceKey<Registry<StructureProcessorList>> PROCESSOR_LIST_REGISTRY;
    public static final ResourceKey<Registry<StructureTemplatePool>> TEMPLATE_POOL_REGISTRY;
    public static final ResourceKey<Registry<Biome>> BIOME_REGISTRY;
    public static final ResourceKey<Registry<NormalNoise.NoiseParameters>> NOISE_REGISTRY;
    public static final ResourceKey<Registry<DensityFunction>> DENSITY_FUNCTION_REGISTRY;
    public static final ResourceKey<Registry<WorldPreset>> WORLD_PRESET_REGISTRY;
    public static final ResourceKey<Registry<FlatLevelGeneratorPreset>> FLAT_LEVEL_GENERATOR_PRESET_REGISTRY;
    public static final ResourceKey<Registry<WorldCarver<?>>> CARVER_REGISTRY;
    public static final Registry<WorldCarver<?>> CARVER;
    public static final ResourceKey<Registry<Feature<?>>> FEATURE_REGISTRY;
    public static final Registry<Feature<?>> FEATURE;
    public static final ResourceKey<Registry<StructurePlacementType<?>>> STRUCTURE_PLACEMENT_TYPE_REGISTRY;
    public static final Registry<StructurePlacementType<?>> STRUCTURE_PLACEMENT_TYPE;
    public static final ResourceKey<Registry<StructurePieceType>> STRUCTURE_PIECE_REGISTRY;
    public static final Registry<StructurePieceType> STRUCTURE_PIECE;
    public static final ResourceKey<Registry<StructureType<?>>> STRUCTURE_TYPE_REGISTRY;
    public static final Registry<StructureType<?>> STRUCTURE_TYPES;
    public static final ResourceKey<Registry<PlacementModifierType<?>>> PLACEMENT_MODIFIER_REGISTRY;
    public static final Registry<PlacementModifierType<?>> PLACEMENT_MODIFIERS;
    public static final ResourceKey<Registry<BlockStateProviderType<?>>> BLOCK_STATE_PROVIDER_TYPE_REGISTRY;
    public static final ResourceKey<Registry<FoliagePlacerType<?>>> FOLIAGE_PLACER_TYPE_REGISTRY;
    public static final ResourceKey<Registry<TrunkPlacerType<?>>> TRUNK_PLACER_TYPE_REGISTRY;
    public static final ResourceKey<Registry<TreeDecoratorType<?>>> TREE_DECORATOR_TYPE_REGISTRY;
    public static final ResourceKey<Registry<RootPlacerType<?>>> ROOT_PLACER_TYPE_REGISTRY;
    public static final ResourceKey<Registry<FeatureSizeType<?>>> FEATURE_SIZE_TYPE_REGISTRY;
    public static final ResourceKey<Registry<Codec<? extends BiomeSource>>> BIOME_SOURCE_REGISTRY;
    public static final ResourceKey<Registry<Codec<? extends ChunkGenerator>>> CHUNK_GENERATOR_REGISTRY;
    public static final ResourceKey<Registry<Codec<? extends SurfaceRules.ConditionSource>>> CONDITION_REGISTRY;
    public static final ResourceKey<Registry<Codec<? extends SurfaceRules.RuleSource>>> RULE_REGISTRY;
    public static final ResourceKey<Registry<Codec<? extends DensityFunction>>> DENSITY_FUNCTION_TYPE_REGISTRY;
    public static final ResourceKey<Registry<StructureProcessorType<?>>> STRUCTURE_PROCESSOR_REGISTRY;
    public static final ResourceKey<Registry<StructurePoolElementType<?>>> STRUCTURE_POOL_ELEMENT_REGISTRY;
    public static final Registry<BlockStateProviderType<?>> BLOCKSTATE_PROVIDER_TYPES;
    public static final Registry<FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES;
    public static final Registry<TrunkPlacerType<?>> TRUNK_PLACER_TYPES;
    public static final Registry<RootPlacerType<?>> ROOT_PLACER_TYPES;
    public static final Registry<TreeDecoratorType<?>> TREE_DECORATOR_TYPES;
    public static final Registry<FeatureSizeType<?>> FEATURE_SIZE_TYPES;
    public static final Registry<Codec<? extends BiomeSource>> BIOME_SOURCE;
    public static final Registry<Codec<? extends ChunkGenerator>> CHUNK_GENERATOR;
    public static final Registry<Codec<? extends SurfaceRules.ConditionSource>> CONDITION;
    public static final Registry<Codec<? extends SurfaceRules.RuleSource>> RULE;
    public static final Registry<Codec<? extends DensityFunction>> DENSITY_FUNCTION_TYPES;
    public static final Registry<StructureProcessorType<?>> STRUCTURE_PROCESSOR;
    public static final Registry<StructurePoolElementType<?>> STRUCTURE_POOL_ELEMENT;
    public static final ResourceKey<Registry<ChatType>> CHAT_TYPE_REGISTRY;
    public static final ResourceKey<Registry<CatVariant>> CAT_VARIANT_REGISTRY;
    public static final Registry<CatVariant> CAT_VARIANT;
    public static final ResourceKey<Registry<FrogVariant>> FROG_VARIANT_REGISTRY;
    public static final Registry<FrogVariant> FROG_VARIANT;
    public static final ResourceKey<Registry<BannerPattern>> BANNER_PATTERN_REGISTRY;
    public static final Registry<BannerPattern> BANNER_PATTERN;
    public static final ResourceKey<Registry<Instrument>> INSTRUMENT_REGISTRY;
    public static final Registry<Instrument> INSTRUMENT;
    final ResourceKey<? extends Registry<T>> key;
    private final Lifecycle initialLifecycle;
    final HolderLookup.RegistryLookup<T> lookup = new HolderLookup.RegistryLookup<T>() {
        public ResourceKey<? extends Registry<? extends T>> key() {
            return Registry.this.key;
        }

        public Lifecycle elementsLifecycle() {
            return Registry.this.elementsLifecycle();
        }

        public Optional<Holder.Reference<T>> get(ResourceKey<T> resourceKey) {
            return Registry.this.getHolder(resourceKey);
        }

        public Stream<Holder.Reference<T>> listElements() {
            return Registry.this.holders();
        }

        public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
            return Registry.this.getTag(tagKey);
        }

        public Stream<HolderSet.Named<T>> listTags() {
            return Registry.this.getTags().map(Pair::getSecond);
        }
    };

    public static ResourceKey<Level> levelStemToLevel(ResourceKey<LevelStem> resourceKey) {
        return ResourceKey.create(DIMENSION_REGISTRY, resourceKey.location());
    }

    public static ResourceKey<LevelStem> levelToLevelStem(ResourceKey<Level> resourceKey) {
        return ResourceKey.create(LEVEL_STEM_REGISTRY, resourceKey.location());
    }

    private static <T> ResourceKey<Registry<T>> createRegistryKey(String string) {
        return ResourceKey.createRegistryKey(new ResourceLocation(string));
    }

    public static <T extends Registry<?>> void checkRegistry(Registry<T> registry) {
        registry.forEach((registry2) -> {
            if (registry2.keySet().isEmpty()) {
                ResourceLocation var10000 = registry.getKey(registry2);
                Util.logAndPauseIfInIde("Registry '" + var10000 + "' was empty after loading");
            }

            if (registry2 instanceof DefaultedRegistry) {
                ResourceLocation resourceLocation = ((DefaultedRegistry)registry2).getDefaultKey();
                Validate.notNull(registry2.get(resourceLocation), "Missing default of DefaultedMappedRegistry: " + resourceLocation);
            }

        });
    }

    private static <T> Registry<T> registerSimple(ResourceKey<? extends Registry<T>> resourceKey, RegistryBootstrap<T> registryBootstrap) {
        return registerSimple(resourceKey, Lifecycle.stable(), registryBootstrap);
    }

    private static <T> DefaultedRegistry<T> registerDefaulted(ResourceKey<? extends Registry<T>> resourceKey, String string, RegistryBootstrap<T> registryBootstrap) {
        return registerDefaulted(resourceKey, string, Lifecycle.stable(), registryBootstrap);
    }

    private static <T> DefaultedRegistry<T> registerDefaultedWithIntrusiveHolders(ResourceKey<? extends Registry<T>> resourceKey, String string, RegistryBootstrap<T> registryBootstrap) {
        return registerDefaultedWithIntrusiveHolders(resourceKey, string, Lifecycle.stable(), registryBootstrap);
    }

    private static <T> Registry<T> registerSimple(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle, RegistryBootstrap<T> registryBootstrap) {
        return internalRegister(resourceKey, new MappedRegistry(resourceKey, lifecycle, false), registryBootstrap, lifecycle);
    }

    private static <T> DefaultedRegistry<T> registerDefaulted(ResourceKey<? extends Registry<T>> resourceKey, String string, Lifecycle lifecycle, RegistryBootstrap<T> registryBootstrap) {
        return (DefaultedRegistry)internalRegister(resourceKey, new DefaultedRegistry(string, resourceKey, lifecycle, false), registryBootstrap, lifecycle);
    }

    private static <T> DefaultedRegistry<T> registerDefaultedWithIntrusiveHolders(ResourceKey<? extends Registry<T>> resourceKey, String string, Lifecycle lifecycle, RegistryBootstrap<T> registryBootstrap) {
        return (DefaultedRegistry)internalRegister(resourceKey, new DefaultedRegistry(string, resourceKey, lifecycle, true), registryBootstrap, lifecycle);
    }

    private static <T, R extends WritableRegistry<T>> R internalRegister(ResourceKey<? extends Registry<T>> resourceKey, R writableRegistry, RegistryBootstrap<T> registryBootstrap, Lifecycle lifecycle) {
        ResourceLocation resourceLocation = resourceKey.location();
        LOADERS.put(resourceLocation, () -> {
            return registryBootstrap.run(writableRegistry);
        });
        WRITABLE_REGISTRY.register(resourceKey, writableRegistry, lifecycle);
        return writableRegistry;
    }

    protected Registry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle) {
        Bootstrap.checkBootstrapCalled(() -> {
            return "registry " + resourceKey;
        });
        this.key = resourceKey;
        this.initialLifecycle = lifecycle;
    }

    public static void freezeBuiltins() {
        REGISTRY.freeze();
        Iterator var0 = REGISTRY.iterator();

        while(var0.hasNext()) {
            Registry<?> registry = (Registry)var0.next();
            registry.freeze();
        }

    }

    public ResourceKey<? extends Registry<T>> key() {
        return this.key;
    }

    public String toString() {
        ResourceKey var10000 = this.key;
        return "Registry[" + var10000 + " (" + this.initialLifecycle + "->" + this.elementsLifecycle() + ")]";
    }

    public Codec<T> byNameCodec() {
        Codec<T> codec = ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
            return (DataResult)Optional.ofNullable(this.get(resourceLocation)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown registry key in " + this.key + ": " + resourceLocation);
            });
        }, (object) -> {
            return (DataResult)this.getResourceKey(object).map(ResourceKey::location).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown registry element in " + this.key + ":" + object);
            });
        });
        Codec<T> codec2 = ExtraCodecs.idResolverCodec((object) -> {
            return this.getResourceKey(object).isPresent() ? this.getId(object) : -1;
        }, this::byId, -1);
        return ExtraCodecs.overrideLifecycle(ExtraCodecs.orCompressed(codec, codec2), this::lifecycle, (object) -> {
            return this.initialLifecycle;
        });
    }

    public Codec<Holder<T>> holderByNameCodec() {
        Codec<Holder<T>> codec = ResourceLocation.CODEC.flatXmap((resourceLocation) -> {
            return (DataResult)this.getHolder(ResourceKey.create(this.key, resourceLocation)).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown registry key in " + this.key + ": " + resourceLocation);
            });
        }, (holder) -> {
            return (DataResult)holder.unwrapKey().map(ResourceKey::location).map(DataResult::success).orElseGet(() -> {
                return DataResult.error("Unknown registry element in " + this.key + ":" + holder);
            });
        });
        return ExtraCodecs.overrideLifecycle(codec, (holder) -> {
            return this.lifecycle(holder.value());
        }, (holder) -> {
            return this.initialLifecycle;
        });
    }

    public <U> Stream<U> keys(DynamicOps<U> dynamicOps) {
        return this.keySet().stream().map((resourceLocation) -> {
            return dynamicOps.createString(resourceLocation.toString());
        });
    }

    @Nullable
    public abstract ResourceLocation getKey(T var1);

    public abstract Optional<ResourceKey<T>> getResourceKey(T var1);

    public abstract int getId(@Nullable T var1);

    @Nullable
    public abstract T get(@Nullable ResourceKey<T> var1);

    @Nullable
    public abstract T get(@Nullable ResourceLocation var1);

    public abstract Lifecycle lifecycle(T var1);

    public abstract Lifecycle elementsLifecycle();

    public Optional<T> getOptional(@Nullable ResourceLocation resourceLocation) {
        return Optional.ofNullable(this.get(resourceLocation));
    }

    public Optional<T> getOptional(@Nullable ResourceKey<T> resourceKey) {
        return Optional.ofNullable(this.get(resourceKey));
    }

    public T getOrThrow(ResourceKey<T> resourceKey) {
        T object = this.get(resourceKey);
        if (object == null) {
            throw new IllegalStateException("Missing key in " + this.key + ": " + resourceKey);
        } else {
            return object;
        }
    }

    public abstract Set<ResourceLocation> keySet();

    public abstract Set<Map.Entry<ResourceKey<T>, T>> entrySet();

    public abstract Set<ResourceKey<T>> registryKeySet();

    public abstract Optional<Holder.Reference<T>> getRandom(RandomSource var1);

    public Stream<T> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }

    public abstract boolean containsKey(ResourceLocation var1);

    public abstract boolean containsKey(ResourceKey<T> var1);

    public static <T> T register(Registry<? super T> registry, String string, T object) {
        return register(registry, new ResourceLocation(string), object);
    }

    public static <V, T extends V> T register(Registry<V> registry, ResourceLocation resourceLocation, T object) {
        return register(registry, ResourceKey.create(registry.key, resourceLocation), object);
    }

    public static <V, T extends V> T register(Registry<V> registry, ResourceKey<V> resourceKey, T object) {
        ((WritableRegistry)registry).register(resourceKey, object, Lifecycle.stable());
        return object;
    }

    public static <V, T extends V> T registerMapping(Registry<V> registry, int i, String string, T object) {
        ((WritableRegistry)registry).registerMapping(i, ResourceKey.create(registry.key, new ResourceLocation(string)), object, Lifecycle.stable());
        return object;
    }

    public abstract Registry<T> freeze();

    public abstract Holder.Reference<T> createIntrusiveHolder(T var1);

    public abstract Optional<Holder.Reference<T>> getHolder(int var1);

    public abstract Optional<Holder.Reference<T>> getHolder(ResourceKey<T> var1);

    public Holder.Reference<T> getHolderOrThrow(ResourceKey<T> resourceKey) {
        return (Holder.Reference)this.getHolder(resourceKey).orElseThrow(() -> {
            return new IllegalStateException("Missing key in " + this.key + ": " + resourceKey);
        });
    }

    public abstract Stream<Holder.Reference<T>> holders();

    public abstract Optional<HolderSet.Named<T>> getTag(TagKey<T> var1);

    public Iterable<Holder<T>> getTagOrEmpty(TagKey<T> tagKey) {
        return (Iterable)DataFixUtils.orElse(this.getTag(tagKey), List.of());
    }

    public abstract HolderSet.Named<T> getOrCreateTag(TagKey<T> var1);

    public abstract Stream<Pair<TagKey<T>, HolderSet.Named<T>>> getTags();

    public abstract Stream<TagKey<T>> getTagNames();

    public abstract boolean isKnownTagName(TagKey<T> var1);

    public abstract void resetTags();

    public abstract void bindTags(Map<TagKey<T>, List<Holder<T>>> var1);

    public IdMap<Holder<T>> asHolderIdMap() {
        return new IdMap<Holder<T>>() {
            public int getId(Holder<T> holder) {
                return Registry.this.getId(holder.value());
            }

            @Nullable
            public Holder<T> byId(int i) {
                return (Holder)Registry.this.getHolder(i).orElse((Object)null);
            }

            public int size() {
                return Registry.this.size();
            }

            public Iterator<Holder<T>> iterator() {
                return Registry.this.holders().map((reference) -> {
                    return reference;
                }).iterator();
            }
        };
    }

    public HolderOwner<T> holderOwner() {
        return this.lookup;
    }

    public HolderLookup.RegistryLookup<T> asLookup() {
        return this.lookup;
    }

    public HolderLookup.RegistryLookup<T> asTagAddingLookup() {
        return new HolderLookup.RegistryLookup.Delegate<T>() {
            protected HolderLookup.RegistryLookup<T> parent() {
                return Registry.this.lookup;
            }

            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                return Optional.of(this.getOrThrow(tagKey));
            }

            public HolderSet.Named<T> getOrThrow(TagKey<T> tagKey) {
                return Registry.this.getOrCreateTag(tagKey);
            }
        };
    }

    static {
        REGISTRY = WRITABLE_REGISTRY;
        SOUND_EVENT_REGISTRY = createRegistryKey("sound_event");
        FLUID_REGISTRY = createRegistryKey("fluid");
        MOB_EFFECT_REGISTRY = createRegistryKey("mob_effect");
        BLOCK_REGISTRY = createRegistryKey("block");
        ENCHANTMENT_REGISTRY = createRegistryKey("enchantment");
        ENTITY_TYPE_REGISTRY = createRegistryKey("entity_type");
        ITEM_REGISTRY = createRegistryKey("item");
        POTION_REGISTRY = createRegistryKey("potion");
        PARTICLE_TYPE_REGISTRY = createRegistryKey("particle_type");
        BLOCK_ENTITY_TYPE_REGISTRY = createRegistryKey("block_entity_type");
        PAINTING_VARIANT_REGISTRY = createRegistryKey("painting_variant");
        CUSTOM_STAT_REGISTRY = createRegistryKey("custom_stat");
        CHUNK_STATUS_REGISTRY = createRegistryKey("chunk_status");
        RULE_TEST_REGISTRY = createRegistryKey("rule_test");
        POS_RULE_TEST_REGISTRY = createRegistryKey("pos_rule_test");
        MENU_REGISTRY = createRegistryKey("menu");
        RECIPE_TYPE_REGISTRY = createRegistryKey("recipe_type");
        RECIPE_SERIALIZER_REGISTRY = createRegistryKey("recipe_serializer");
        ATTRIBUTE_REGISTRY = createRegistryKey("attribute");
        GAME_EVENT_REGISTRY = createRegistryKey("game_event");
        POSITION_SOURCE_TYPE_REGISTRY = createRegistryKey("position_source_type");
        STAT_TYPE_REGISTRY = createRegistryKey("stat_type");
        VILLAGER_TYPE_REGISTRY = createRegistryKey("villager_type");
        VILLAGER_PROFESSION_REGISTRY = createRegistryKey("villager_profession");
        POINT_OF_INTEREST_TYPE_REGISTRY = createRegistryKey("point_of_interest_type");
        MEMORY_MODULE_TYPE_REGISTRY = createRegistryKey("memory_module_type");
        SENSOR_TYPE_REGISTRY = createRegistryKey("sensor_type");
        SCHEDULE_REGISTRY = createRegistryKey("schedule");
        ACTIVITY_REGISTRY = createRegistryKey("activity");
        LOOT_ENTRY_REGISTRY = createRegistryKey("loot_pool_entry_type");
        LOOT_FUNCTION_REGISTRY = createRegistryKey("loot_function_type");
        LOOT_ITEM_REGISTRY = createRegistryKey("loot_condition_type");
        LOOT_NUMBER_PROVIDER_REGISTRY = createRegistryKey("loot_number_provider_type");
        LOOT_NBT_PROVIDER_REGISTRY = createRegistryKey("loot_nbt_provider_type");
        LOOT_SCORE_PROVIDER_REGISTRY = createRegistryKey("loot_score_provider_type");
        COMMAND_ARGUMENT_TYPE_REGISTRY = createRegistryKey("command_argument_type");
        DIMENSION_TYPE_REGISTRY = createRegistryKey("dimension_type");
        DIMENSION_REGISTRY = createRegistryKey("dimension");
        LEVEL_STEM_REGISTRY = createRegistryKey("dimension");
        GAME_EVENT = registerDefaultedWithIntrusiveHolders(GAME_EVENT_REGISTRY, "step", (registry) -> {
            return GameEvent.STEP;
        });
        SOUND_EVENT = registerSimple(SOUND_EVENT_REGISTRY, (registry) -> {
            return SoundEvents.ITEM_PICKUP;
        });
        FLUID = registerDefaultedWithIntrusiveHolders(FLUID_REGISTRY, "empty", (registry) -> {
            return Fluids.EMPTY;
        });
        MOB_EFFECT = registerSimple(MOB_EFFECT_REGISTRY, (registry) -> {
            return MobEffects.LUCK;
        });
        BLOCK = registerDefaultedWithIntrusiveHolders(BLOCK_REGISTRY, "air", (registry) -> {
            return Blocks.AIR;
        });
        ENCHANTMENT = registerSimple(ENCHANTMENT_REGISTRY, (registry) -> {
            return Enchantments.BLOCK_FORTUNE;
        });
        ENTITY_TYPE = registerDefaultedWithIntrusiveHolders(ENTITY_TYPE_REGISTRY, "pig", (registry) -> {
            return EntityType.PIG;
        });
        ITEM = registerDefaultedWithIntrusiveHolders(ITEM_REGISTRY, "air", (registry) -> {
            return Items.AIR;
        });
        POTION = registerDefaulted(POTION_REGISTRY, "empty", (registry) -> {
            return Potions.EMPTY;
        });
        PARTICLE_TYPE = registerSimple(PARTICLE_TYPE_REGISTRY, (registry) -> {
            return ParticleTypes.BLOCK;
        });
        BLOCK_ENTITY_TYPE = registerSimple(BLOCK_ENTITY_TYPE_REGISTRY, (registry) -> {
            return BlockEntityType.FURNACE;
        });
        PAINTING_VARIANT = registerDefaulted(PAINTING_VARIANT_REGISTRY, "kebab", PaintingVariants::bootstrap);
        CUSTOM_STAT = registerSimple(CUSTOM_STAT_REGISTRY, (registry) -> {
            return Stats.JUMP;
        });
        CHUNK_STATUS = registerDefaulted(CHUNK_STATUS_REGISTRY, "empty", (registry) -> {
            return ChunkStatus.EMPTY;
        });
        RULE_TEST = registerSimple(RULE_TEST_REGISTRY, (registry) -> {
            return RuleTestType.ALWAYS_TRUE_TEST;
        });
        POS_RULE_TEST = registerSimple(POS_RULE_TEST_REGISTRY, (registry) -> {
            return PosRuleTestType.ALWAYS_TRUE_TEST;
        });
        MENU = registerSimple(MENU_REGISTRY, (registry) -> {
            return MenuType.ANVIL;
        });
        RECIPE_TYPE = registerSimple(RECIPE_TYPE_REGISTRY, (registry) -> {
            return RecipeType.CRAFTING;
        });
        RECIPE_SERIALIZER = registerSimple(RECIPE_SERIALIZER_REGISTRY, (registry) -> {
            return RecipeSerializer.SHAPELESS_RECIPE;
        });
        ATTRIBUTE = registerSimple(ATTRIBUTE_REGISTRY, (registry) -> {
            return Attributes.LUCK;
        });
        POSITION_SOURCE_TYPE = registerSimple(POSITION_SOURCE_TYPE_REGISTRY, (registry) -> {
            return PositionSourceType.BLOCK;
        });
        COMMAND_ARGUMENT_TYPE = registerSimple(COMMAND_ARGUMENT_TYPE_REGISTRY, ArgumentTypeInfos::bootstrap);
        STAT_TYPE = registerSimple(STAT_TYPE_REGISTRY, (registry) -> {
            return Stats.ITEM_USED;
        });
        VILLAGER_TYPE = registerDefaulted(VILLAGER_TYPE_REGISTRY, "plains", (registry) -> {
            return VillagerType.PLAINS;
        });
        VILLAGER_PROFESSION = registerDefaulted(VILLAGER_PROFESSION_REGISTRY, "none", (registry) -> {
            return VillagerProfession.NONE;
        });
        POINT_OF_INTEREST_TYPE = registerSimple(POINT_OF_INTEREST_TYPE_REGISTRY, PoiTypes::bootstrap);
        MEMORY_MODULE_TYPE = registerDefaulted(MEMORY_MODULE_TYPE_REGISTRY, "dummy", (registry) -> {
            return MemoryModuleType.DUMMY;
        });
        SENSOR_TYPE = registerDefaulted(SENSOR_TYPE_REGISTRY, "dummy", (registry) -> {
            return SensorType.DUMMY;
        });
        SCHEDULE = registerSimple(SCHEDULE_REGISTRY, (registry) -> {
            return Schedule.EMPTY;
        });
        ACTIVITY = registerSimple(ACTIVITY_REGISTRY, (registry) -> {
            return Activity.IDLE;
        });
        LOOT_POOL_ENTRY_TYPE = registerSimple(LOOT_ENTRY_REGISTRY, (registry) -> {
            return LootPoolEntries.EMPTY;
        });
        LOOT_FUNCTION_TYPE = registerSimple(LOOT_FUNCTION_REGISTRY, (registry) -> {
            return LootItemFunctions.SET_COUNT;
        });
        LOOT_CONDITION_TYPE = registerSimple(LOOT_ITEM_REGISTRY, (registry) -> {
            return LootItemConditions.INVERTED;
        });
        LOOT_NUMBER_PROVIDER_TYPE = registerSimple(LOOT_NUMBER_PROVIDER_REGISTRY, (registry) -> {
            return NumberProviders.CONSTANT;
        });
        LOOT_NBT_PROVIDER_TYPE = registerSimple(LOOT_NBT_PROVIDER_REGISTRY, (registry) -> {
            return NbtProviders.CONTEXT;
        });
        LOOT_SCORE_PROVIDER_TYPE = registerSimple(LOOT_SCORE_PROVIDER_REGISTRY, (registry) -> {
            return ScoreboardNameProviders.CONTEXT;
        });
        FLOAT_PROVIDER_TYPE_REGISTRY = createRegistryKey("float_provider_type");
        FLOAT_PROVIDER_TYPES = registerSimple(FLOAT_PROVIDER_TYPE_REGISTRY, (registry) -> {
            return FloatProviderType.CONSTANT;
        });
        INT_PROVIDER_TYPE_REGISTRY = createRegistryKey("int_provider_type");
        INT_PROVIDER_TYPES = registerSimple(INT_PROVIDER_TYPE_REGISTRY, (registry) -> {
            return IntProviderType.CONSTANT;
        });
        HEIGHT_PROVIDER_TYPE_REGISTRY = createRegistryKey("height_provider_type");
        HEIGHT_PROVIDER_TYPES = registerSimple(HEIGHT_PROVIDER_TYPE_REGISTRY, (registry) -> {
            return HeightProviderType.CONSTANT;
        });
        BLOCK_PREDICATE_TYPE_REGISTRY = createRegistryKey("block_predicate_type");
        BLOCK_PREDICATE_TYPES = registerSimple(BLOCK_PREDICATE_TYPE_REGISTRY, (registry) -> {
            return BlockPredicateType.NOT;
        });
        NOISE_GENERATOR_SETTINGS_REGISTRY = createRegistryKey("worldgen/noise_settings");
        CONFIGURED_CARVER_REGISTRY = createRegistryKey("worldgen/configured_carver");
        CONFIGURED_FEATURE_REGISTRY = createRegistryKey("worldgen/configured_feature");
        PLACED_FEATURE_REGISTRY = createRegistryKey("worldgen/placed_feature");
        STRUCTURE_REGISTRY = createRegistryKey("worldgen/structure");
        STRUCTURE_SET_REGISTRY = createRegistryKey("worldgen/structure_set");
        PROCESSOR_LIST_REGISTRY = createRegistryKey("worldgen/processor_list");
        TEMPLATE_POOL_REGISTRY = createRegistryKey("worldgen/template_pool");
        BIOME_REGISTRY = createRegistryKey("worldgen/biome");
        NOISE_REGISTRY = createRegistryKey("worldgen/noise");
        DENSITY_FUNCTION_REGISTRY = createRegistryKey("worldgen/density_function");
        WORLD_PRESET_REGISTRY = createRegistryKey("worldgen/world_preset");
        FLAT_LEVEL_GENERATOR_PRESET_REGISTRY = createRegistryKey("worldgen/flat_level_generator_preset");
        CARVER_REGISTRY = createRegistryKey("worldgen/carver");
        CARVER = registerSimple(CARVER_REGISTRY, (registry) -> {
            return WorldCarver.CAVE;
        });
        FEATURE_REGISTRY = createRegistryKey("worldgen/feature");
        FEATURE = registerSimple(FEATURE_REGISTRY, (registry) -> {
            return Feature.ORE;
        });
        STRUCTURE_PLACEMENT_TYPE_REGISTRY = createRegistryKey("worldgen/structure_placement");
        STRUCTURE_PLACEMENT_TYPE = registerSimple(STRUCTURE_PLACEMENT_TYPE_REGISTRY, (registry) -> {
            return StructurePlacementType.RANDOM_SPREAD;
        });
        STRUCTURE_PIECE_REGISTRY = createRegistryKey("worldgen/structure_piece");
        STRUCTURE_PIECE = registerSimple(STRUCTURE_PIECE_REGISTRY, (registry) -> {
            return StructurePieceType.MINE_SHAFT_ROOM;
        });
        STRUCTURE_TYPE_REGISTRY = createRegistryKey("worldgen/structure_type");
        STRUCTURE_TYPES = registerSimple(STRUCTURE_TYPE_REGISTRY, (registry) -> {
            return StructureType.JIGSAW;
        });
        PLACEMENT_MODIFIER_REGISTRY = createRegistryKey("worldgen/placement_modifier_type");
        PLACEMENT_MODIFIERS = registerSimple(PLACEMENT_MODIFIER_REGISTRY, (registry) -> {
            return PlacementModifierType.COUNT;
        });
        BLOCK_STATE_PROVIDER_TYPE_REGISTRY = createRegistryKey("worldgen/block_state_provider_type");
        FOLIAGE_PLACER_TYPE_REGISTRY = createRegistryKey("worldgen/foliage_placer_type");
        TRUNK_PLACER_TYPE_REGISTRY = createRegistryKey("worldgen/trunk_placer_type");
        TREE_DECORATOR_TYPE_REGISTRY = createRegistryKey("worldgen/tree_decorator_type");
        ROOT_PLACER_TYPE_REGISTRY = createRegistryKey("worldgen/root_placer_type");
        FEATURE_SIZE_TYPE_REGISTRY = createRegistryKey("worldgen/feature_size_type");
        BIOME_SOURCE_REGISTRY = createRegistryKey("worldgen/biome_source");
        CHUNK_GENERATOR_REGISTRY = createRegistryKey("worldgen/chunk_generator");
        CONDITION_REGISTRY = createRegistryKey("worldgen/material_condition");
        RULE_REGISTRY = createRegistryKey("worldgen/material_rule");
        DENSITY_FUNCTION_TYPE_REGISTRY = createRegistryKey("worldgen/density_function_type");
        STRUCTURE_PROCESSOR_REGISTRY = createRegistryKey("worldgen/structure_processor");
        STRUCTURE_POOL_ELEMENT_REGISTRY = createRegistryKey("worldgen/structure_pool_element");
        BLOCKSTATE_PROVIDER_TYPES = registerSimple(BLOCK_STATE_PROVIDER_TYPE_REGISTRY, (registry) -> {
            return BlockStateProviderType.SIMPLE_STATE_PROVIDER;
        });
        FOLIAGE_PLACER_TYPES = registerSimple(FOLIAGE_PLACER_TYPE_REGISTRY, (registry) -> {
            return FoliagePlacerType.BLOB_FOLIAGE_PLACER;
        });
        TRUNK_PLACER_TYPES = registerSimple(TRUNK_PLACER_TYPE_REGISTRY, (registry) -> {
            return TrunkPlacerType.STRAIGHT_TRUNK_PLACER;
        });
        ROOT_PLACER_TYPES = registerSimple(ROOT_PLACER_TYPE_REGISTRY, (registry) -> {
            return RootPlacerType.MANGROVE_ROOT_PLACER;
        });
        TREE_DECORATOR_TYPES = registerSimple(TREE_DECORATOR_TYPE_REGISTRY, (registry) -> {
            return TreeDecoratorType.LEAVE_VINE;
        });
        FEATURE_SIZE_TYPES = registerSimple(FEATURE_SIZE_TYPE_REGISTRY, (registry) -> {
            return FeatureSizeType.TWO_LAYERS_FEATURE_SIZE;
        });
        BIOME_SOURCE = registerSimple(BIOME_SOURCE_REGISTRY, Lifecycle.stable(), BiomeSources::bootstrap);
        CHUNK_GENERATOR = registerSimple(CHUNK_GENERATOR_REGISTRY, Lifecycle.stable(), ChunkGenerators::bootstrap);
        CONDITION = registerSimple(CONDITION_REGISTRY, SurfaceRules.ConditionSource::bootstrap);
        RULE = registerSimple(RULE_REGISTRY, SurfaceRules.RuleSource::bootstrap);
        DENSITY_FUNCTION_TYPES = registerSimple(DENSITY_FUNCTION_TYPE_REGISTRY, DensityFunctions::bootstrap);
        STRUCTURE_PROCESSOR = registerSimple(STRUCTURE_PROCESSOR_REGISTRY, (registry) -> {
            return StructureProcessorType.BLOCK_IGNORE;
        });
        STRUCTURE_POOL_ELEMENT = registerSimple(STRUCTURE_POOL_ELEMENT_REGISTRY, (registry) -> {
            return StructurePoolElementType.EMPTY;
        });
        CHAT_TYPE_REGISTRY = createRegistryKey("chat_type");
        CAT_VARIANT_REGISTRY = createRegistryKey("cat_variant");
        CAT_VARIANT = registerSimple(CAT_VARIANT_REGISTRY, CatVariant::bootstrap);
        FROG_VARIANT_REGISTRY = createRegistryKey("frog_variant");
        FROG_VARIANT = registerSimple(FROG_VARIANT_REGISTRY, (registry) -> {
            return FrogVariant.TEMPERATE;
        });
        BANNER_PATTERN_REGISTRY = createRegistryKey("banner_pattern");
        BANNER_PATTERN = registerSimple(BANNER_PATTERN_REGISTRY, BannerPatterns::bootstrap);
        INSTRUMENT_REGISTRY = createRegistryKey("instrument");
        INSTRUMENT = registerSimple(INSTRUMENT_REGISTRY, Instruments::bootstrap);
        LOADERS.forEach((resourceLocation, supplier) -> {
            if (supplier.get() == null) {
                LOGGER.error((String)"Unable to bootstrap registry '{}'", (Object)resourceLocation);
            }

        });
    }

    @FunctionalInterface
    private interface RegistryBootstrap<T> {
        T run(Registry<T> var1);
    }
}

