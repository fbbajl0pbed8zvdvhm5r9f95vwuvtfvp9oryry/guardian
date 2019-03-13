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
    public static final Registry<SoundEvent> SOUND_EVENT = m_92307553("sound_event", new IdRegistry<>(), () -> SoundEvents.ENTITY_ITEM_PICKUP);
    public static final DefaultedIdRegistry<Fluid> FLUID = m_92307553("fluid", new DefaultedIdRegistry<>("empty"), () -> Fluids.EMPTY);
    public static final Registry<StatusEffect> STATUS_EFFECT = m_92307553("mob_effect", new IdRegistry<>(), () -> StatusEffects.LUCK);
    public static final DefaultedIdRegistry<Block> BLOCK = m_92307553("block", new DefaultedIdRegistry<>("air"), () -> Blocks.AIR);
    public static final Registry<Enchantment> ENCHANTMENT = m_92307553("enchantment", new IdRegistry<>(), () -> Enchantments.FORTUNE);
    public static final DefaultedIdRegistry<EntityType<?>> ENTITY_TYPE = m_92307553("entity_type", new DefaultedIdRegistry<>("pig"), () -> EntityType.PIG);
    public static final DefaultedIdRegistry<Item> ITEM = m_92307553("item", new DefaultedIdRegistry<>("air"), () -> Items.AIR);
    public static final DefaultedIdRegistry<Potion> POTION = m_92307553("potion", new DefaultedIdRegistry<>("empty"), () -> Potions.EMPTY);
    public static final Registry<AbstractWorldCarver<?>> CARVER = m_92307553("carver", new IdRegistry<>(), () -> AbstractWorldCarver.CAVE);
    public static final Registry<SurfaceBuilder<?>> SURFACE_BUILDER = m_92307553("surface_builder", new IdRegistry<>(), () -> SurfaceBuilder.DEFAULT);
    public static final Registry<Feature<?>> FEATURE = m_92307553("feature", new IdRegistry<>(), () -> Feature.ORE_VEIN);
    public static final Registry<FeatureDecorator<?>> DECORATOR = m_92307553("decorator", new IdRegistry<>(), () -> FeatureDecorator.NOPE);
    public static final Registry<Biome> BIOME = m_92307553("biome", new IdRegistry<>(), () -> Biomes.DEFAULT);
    public static final Registry<ParticleType<? extends ParticleOptions>> PARTICLE_TYPE = m_92307553(
        "particle_type", new IdRegistry<>(), () -> ParticleTypes.BLOCK
    );
    public static final Registry<BiomeSourceType<?, ?>> BIOME_SOURCE_TYPE = m_92307553(
        "biome_source_type", new IdRegistry<>(), () -> BiomeSourceType.VANILLA_LAYERED
    );
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = m_92307553("block_entity_type", new IdRegistry<>(), () -> BlockEntityType.FURNACE);
    public static final Registry<ChunkGeneratorType<?, ?>> CHUNK_GENERATOR_TYPE = m_92307553(
        "chunk_generator_type", new IdRegistry<>(), () -> ChunkGeneratorType.FLAT
    );
    public static final Registry<DimensionType> DIMENSION_TYPE = m_92307553("dimension_type", new IdRegistry<>(), () -> DimensionType.OVERWORLD);
    public static final DefaultedIdRegistry<Motive> MOTIVE = m_92307553("motive", new DefaultedIdRegistry<>("kebab"), () -> Motive.KEBAB);
    public static final Registry<Identifier> CUSTOM_STAT = m_92307553("custom_stat", new IdRegistry<>(), () -> Stats.JUMPS);
    public static final DefaultedIdRegistry<ChunkStatus> f_57605105 = m_92307553("chunk_status", new DefaultedIdRegistry<>("empty"), () -> ChunkStatus.EMPTY);
    public static final Registry<StructureFeature<?>> STRUCTURE_FEATURE = m_92307553("structure_feature", new IdRegistry<>(), () -> StructureRegistry.MINESHAFT);
    public static final Registry<C_16447690> STRUCTURE_PIECE = m_92307553("structure_piece", new IdRegistry<>(), () -> C_16447690.f_80879660);
    public static final Registry<C_69358602> RULE_TEST = m_92307553("rule_test", new IdRegistry<>(), () -> C_69358602.f_85034592);
    public static final Registry<C_46816539> STRUCTURE_PROCESSOR = m_92307553("structure_processor", new IdRegistry<>(), () -> C_46816539.f_00103339);
    public static final Registry<C_83888515> STRUCTURE_POOL_ELEMENT = m_92307553("structure_pool_element", new IdRegistry<>(), () -> C_83888515.f_83009047);
    public static final Registry<C_43668050<?>> MENU = m_92307553("menu", new IdRegistry<>(), () -> C_43668050.f_15993649);
    public static final Registry<RecipeType<?>> RECIPE_TYPE = m_92307553("recipe_type", new IdRegistry<>(), () -> RecipeType.CRAFTING);
    public static final Registry<RecipeSerializers<?>> RECIPE_SERIALIZER = m_92307553(
        "recipe_serializer", new IdRegistry<>(), () -> RecipeSerializers.SHAPELESS_RECIPE
    );
    public static final Registry<StatType<?>> STAT = register("stat_type", new IdRegistry<>());
    public static final DefaultedIdRegistry<C_21963375> f_64742964 = m_92307553("villager_type", new DefaultedIdRegistry<>("plains"), () -> C_21963375.PLAINS);
    public static final DefaultedIdRegistry<C_12106340> f_54084131 = m_92307553("villager_profession", new DefaultedIdRegistry<>("none"), () -> C_12106340.NONE);
    public static final DefaultedIdRegistry<C_99937716> f_08174034 = m_92307553(
        "point_of_interest_type", new DefaultedIdRegistry<>("unemployed"), () -> C_99937716.UNEMPLOYED
    );
    public static final DefaultedIdRegistry<C_72847347<?>> f_28758062 = m_92307553(
        "memory_module_type", new DefaultedIdRegistry<>("dummy"), () -> C_72847347.DUMMY
    );
    public static final DefaultedIdRegistry<C_42064137<?>> f_85785327 = m_92307553(
        "sensor_type", new DefaultedIdRegistry<>("dummy"), () -> C_42064137.f_97250983
    );
    public static final IdRegistry<C_03262695> f_27488096 = m_92307553("schedule", new IdRegistry<>(), () -> C_03262695.f_06549581);
    public static final IdRegistry<C_39532271> f_56092622 = m_92307553("activity", new IdRegistry<>(), () -> C_39532271.f_45848307);

    private static <T> void m_18351485(String string, Supplier<T> supplier) {
        f_81997657.put(new Identifier(string), supplier);
    }

    private static <T, R extends C_06803903<T>> R m_92307553(String string, R c_06803903, Supplier<T> supplier) {
        m_18351485(string, supplier);
        register(string, c_06803903);
        return c_06803903;
    }

    private static <T> Registry<T> register(String string, C_06803903<T> c_06803903) {
        REGISTRY.m_30368144(new Identifier(string), c_06803903);
        return c_06803903;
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

