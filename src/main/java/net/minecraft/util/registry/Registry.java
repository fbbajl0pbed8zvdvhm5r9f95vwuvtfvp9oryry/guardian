package net.minecraft.util.registry;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.crafting.recipe.RecipeSerializers;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.StatType;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_03262695;
import net.minecraft.unmapped.C_06803903;
import net.minecraft.unmapped.C_12106340;
import net.minecraft.unmapped.C_16447690;
import net.minecraft.unmapped.C_21963375;
import net.minecraft.unmapped.C_39532271;
import net.minecraft.unmapped.C_42064137;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_46816539;
import net.minecraft.unmapped.C_69358602;
import net.minecraft.unmapped.C_72847347;
import net.minecraft.unmapped.C_83888515;
import net.minecraft.unmapped.C_99937716;
import net.minecraft.util.IdObjectIterable;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.carver.AbstractWorldCarver;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.decorator.FeatureDecorator;
import net.minecraft.world.gen.structure.StructureFeature;
import net.minecraft.world.gen.structure.StructureRegistry;
import net.minecraft.world.gen.surface.SurfaceBuilder;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Registry<T> implements IdObjectIterable<T> {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Map<Identifier, Supplier<?>> f_81997657 = Maps.newLinkedHashMap();
    public static final C_06803903<C_06803903<?>> REGISTRY = new IdRegistry<>();
    public static final Registry<SoundEvent> SOUND_EVENT = register("sound_event", () -> SoundEvents.ENTITY_ITEM_PICKUP);
    public static final DefaultedIdRegistry<Fluid> FLUID = m_92307553("fluid", "empty", () -> Fluids.EMPTY);
    public static final Registry<StatusEffect> STATUS_EFFECT = register("mob_effect", () -> StatusEffects.LUCK);
    public static final DefaultedIdRegistry<Block> BLOCK = m_92307553("block", "air", () -> Blocks.AIR);
    public static final Registry<Enchantment> ENCHANTMENT = register("enchantment", () -> Enchantments.FORTUNE);
    public static final DefaultedIdRegistry<EntityType<?>> ENTITY_TYPE = m_92307553("entity_type", "pig", () -> EntityType.PIG);
    public static final DefaultedIdRegistry<Item> ITEM = m_92307553("item", "air", () -> Items.AIR);
    public static final DefaultedIdRegistry<Potion> POTION = m_92307553("potion", "empty", () -> Potions.EMPTY);
    public static final Registry<AbstractWorldCarver<?>> CARVER = register("carver", () -> AbstractWorldCarver.CAVE);
    public static final Registry<SurfaceBuilder<?>> SURFACE_BUILDER = register("surface_builder", () -> SurfaceBuilder.DEFAULT);
    public static final Registry<Feature<?>> FEATURE = register("feature", () -> Feature.ORE_VEIN);
    public static final Registry<FeatureDecorator<?>> DECORATOR = register("decorator", () -> FeatureDecorator.NOPE);
    public static final Registry<Biome> BIOME = register("biome", () -> Biomes.DEFAULT);
    public static final Registry<ParticleType<? extends ParticleOptions>> PARTICLE_TYPE = register("particle_type", () -> ParticleTypes.BLOCK);
    public static final Registry<BiomeSourceType<?, ?>> BIOME_SOURCE_TYPE = register("biome_source_type", () -> BiomeSourceType.VANILLA_LAYERED);
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = register("block_entity_type", () -> BlockEntityType.FURNACE);
    public static final Registry<ChunkGeneratorType<?, ?>> CHUNK_GENERATOR_TYPE = register("chunk_generator_type", () -> ChunkGeneratorType.FLAT);
    public static final Registry<DimensionType> DIMENSION_TYPE = register("dimension_type", () -> DimensionType.OVERWORLD);
    public static final DefaultedIdRegistry<Motive> MOTIVE = m_92307553("motive", "kebab", () -> Motive.KEBAB);
    public static final Registry<Identifier> CUSTOM_STAT = register("custom_stat", () -> Stats.JUMPS);
    public static final DefaultedIdRegistry<ChunkStatus> CHUNK_STATUS = m_92307553("chunk_status", "empty", () -> ChunkStatus.EMPTY);
    public static final Registry<StructureFeature<?>> STRUCTURE_FEATURE = register("structure_feature", () -> StructureRegistry.MINESHAFT);
    public static final Registry<C_16447690> STRUCTURE_PIECE = register("structure_piece", () -> C_16447690.f_80879660);
    public static final Registry<C_69358602> RULE_TEST = register("rule_test", () -> C_69358602.f_85034592);
    public static final Registry<C_46816539> STRUCTURE_PROCESSOR = register("structure_processor", () -> C_46816539.f_00103339);
    public static final Registry<C_83888515> STRUCTURE_POOL_ELEMENT = register("structure_pool_element", () -> C_83888515.f_83009047);
    public static final Registry<C_43668050<?>> MENU = register("menu", () -> C_43668050.f_15993649);
    public static final Registry<RecipeType<?>> RECIPE_TYPE = register("recipe_type", () -> RecipeType.CRAFTING);
    public static final Registry<RecipeSerializers<?>> RECIPE_SERIALIZER = register("recipe_serializer", () -> RecipeSerializers.SHAPELESS_RECIPE);
    public static final Registry<StatType<?>> STAT = register("stat_type", () -> Stats.USED);
    public static final DefaultedIdRegistry<C_21963375> VILLAGER_TYPE = m_92307553("villager_type", "plains", () -> C_21963375.PLAINS);
    public static final DefaultedIdRegistry<C_12106340> VILLAGER_PROFESSION = m_92307553("villager_profession", "none", () -> C_12106340.NONE);
    public static final DefaultedIdRegistry<C_99937716> POINT_OF_INTEREST_TYPE = m_92307553("point_of_interest_type", "unemployed", () -> C_99937716.UNEMPLOYED);
    public static final DefaultedIdRegistry<C_72847347<?>> MEMORY_MODULE_TYPE = m_92307553("memory_module_type", "dummy", () -> C_72847347.DUMMY);
    public static final DefaultedIdRegistry<C_42064137<?>> SENSOR_TYPE = m_92307553("sensor_type", "dummy", () -> C_42064137.f_97250983);
    public static final Registry<C_03262695> SCHEDULE = register("schedule", () -> C_03262695.f_06549581);
    public static final Registry<C_39532271> ACTIVITY = register("activity", () -> C_39532271.IDLE);

    private static <T> Registry<T> register(String string, Supplier<T> supplier) {
        return m_18351485(string, new IdRegistry<>(), supplier);
    }

    private static <T> DefaultedIdRegistry<T> m_92307553(String string, String string2, Supplier<T> supplier) {
        return m_18351485(string, new DefaultedIdRegistry<>(string2), supplier);
    }

    private static <T, R extends C_06803903<T>> R m_18351485(String string, R c_06803903, Supplier<T> supplier) {
        Identifier identifier = new Identifier(string);
        f_81997657.put(identifier, supplier);
        return REGISTRY.m_30368144(identifier, c_06803903);
    }

    @Nullable
    public abstract Identifier getKey(T object);

    public abstract int getId(@Nullable T object);

    @Nullable
    public abstract T getOrDefault(@Nullable Identifier identifier);

    public abstract Optional<T> m_45772998(@Nullable Identifier identifier);

    public abstract Set<Identifier> keySet();

    @Nullable
    public abstract T pick(Random random);

    public Stream<T> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }

    @Environment(EnvType.CLIENT)
    public abstract boolean containsKey(Identifier identifier);

    public static <T> T register(Registry<? super T> registry, String string, T object) {
        return register(registry, new Identifier(string), object);
    }

    public static <T> T register(Registry<? super T> registry, Identifier identifier, T object) {
        return ((C_06803903)registry).m_30368144(identifier, object);
    }

    public static <T> T register(Registry<? super T> registry, int i, String string, T object) {
        return ((C_06803903)registry).m_26252208(i, new Identifier(string), object);
    }

    static {
        f_81997657.entrySet().forEach(entry -> {
            if (entry.getValue().get() == null) {
                LOGGER.error("Unable to bootstrap registry '{}'", entry.getKey());
            }
        });
        REGISTRY.forEach(c_06803903 -> {
            if (c_06803903.m_59869255()) {
                LOGGER.error("Registry '{}' was empty after loading", REGISTRY.getKey((C_06803903<?>)c_06803903));
                if (SharedConstants.isDevelopment) {
                    throw new IllegalStateException("Registry: '" + REGISTRY.getKey((C_06803903<?>)c_06803903) + "' is empty, not allowed, fix me!");
                }
            }

            if (c_06803903 instanceof DefaultedIdRegistry) {
                Identifier identifier = ((DefaultedIdRegistry)c_06803903).m_72737322();
                Validate.notNull(c_06803903.getOrDefault(identifier), "Missing default of DefaultedMappedRegistry: " + identifier);
            }
        });
    }
}

