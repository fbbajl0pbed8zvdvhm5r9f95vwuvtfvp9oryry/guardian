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
import net.minecraft.unmapped.C_1533903;
import net.minecraft.unmapped.C_2686800;
import net.minecraft.unmapped.C_2900586;
import net.minecraft.unmapped.C_3564615;
import net.minecraft.unmapped.C_3914457;
import net.minecraft.unmapped.C_4402181;
import net.minecraft.unmapped.C_5169260;
import net.minecraft.unmapped.C_5523643;
import net.minecraft.unmapped.C_5703211;
import net.minecraft.unmapped.C_7594746;
import net.minecraft.unmapped.C_8763705;
import net.minecraft.unmapped.C_9566064;
import net.minecraft.unmapped.C_9625670;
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
    private static final Map<Identifier, Supplier<?>> f_7190678 = Maps.newLinkedHashMap();
    public static final C_3564615<C_3564615<?>> REGISTRY = new IdRegistry<>();
    public static final Registry<SoundEvent> SOUND_EVENT = register("sound_event", () -> SoundEvents.ENTITY_ITEM_PICKUP);
    public static final DefaultedIdRegistry<Fluid> FLUID = m_5840002("fluid", "empty", () -> Fluids.EMPTY);
    public static final Registry<StatusEffect> STATUS_EFFECT = register("mob_effect", () -> StatusEffects.LUCK);
    public static final DefaultedIdRegistry<Block> BLOCK = m_5840002("block", "air", () -> Blocks.AIR);
    public static final Registry<Enchantment> ENCHANTMENT = register("enchantment", () -> Enchantments.FORTUNE);
    public static final DefaultedIdRegistry<EntityType<?>> ENTITY_TYPE = m_5840002("entity_type", "pig", () -> EntityType.PIG);
    public static final DefaultedIdRegistry<Item> ITEM = m_5840002("item", "air", () -> Items.AIR);
    public static final DefaultedIdRegistry<Potion> POTION = m_5840002("potion", "empty", () -> Potions.EMPTY);
    public static final Registry<AbstractWorldCarver<?>> f_2837960 = register("carver", () -> AbstractWorldCarver.f_6096565);
    public static final Registry<SurfaceBuilder<?>> f_3889603 = register("surface_builder", () -> SurfaceBuilder.f_1836921);
    public static final Registry<Feature<?>> f_3193097 = register("feature", () -> Feature.ORE_VEIN);
    public static final Registry<FeatureDecorator<?>> f_0365020 = register("decorator", () -> FeatureDecorator.f_7270920);
    public static final Registry<Biome> BIOME = register("biome", () -> Biomes.DEFAULT);
    public static final Registry<ParticleType<? extends ParticleOptions>> PARTICLE_TYPE = register("particle_type", () -> ParticleTypes.BLOCK);
    public static final Registry<BiomeSourceType<?, ?>> BIOME_SOURCE_TYPE = register("biome_source_type", () -> BiomeSourceType.VANILLA_LAYERED);
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = register("block_entity_type", () -> BlockEntityType.FURNACE);
    public static final Registry<ChunkGeneratorType<?, ?>> CHUNK_GENERATOR_TYPE = register("chunk_generator_type", () -> ChunkGeneratorType.FLAT);
    public static final Registry<DimensionType> DIMENSION_TYPE = register("dimension_type", () -> DimensionType.OVERWORLD);
    public static final DefaultedIdRegistry<Motive> MOTIVE = m_5840002("motive", "kebab", () -> Motive.KEBAB);
    public static final Registry<Identifier> CUSTOM_STAT = register("custom_stat", () -> Stats.JUMPS);
    public static final DefaultedIdRegistry<ChunkStatus> f_3397741 = m_5840002("chunk_status", "empty", () -> ChunkStatus.EMPTY);
    public static final Registry<StructureFeature<?>> f_5714330 = register("structure_feature", () -> StructureRegistry.f_7713891);
    public static final Registry<C_5169260> f_9534225 = register("structure_piece", () -> C_5169260.f_8545714);
    public static final Registry<C_5703211> f_9533145 = register("rule_test", () -> C_5703211.f_1581076);
    public static final Registry<C_8763705> f_2367048 = register("structure_processor", () -> C_8763705.f_4867946);
    public static final Registry<C_3914457> f_4129840 = register("structure_pool_element", () -> C_3914457.f_3634746);
    public static final Registry<C_1533903<?>> f_8491293 = register("menu", () -> C_1533903.f_6242683);
    public static final Registry<RecipeType<?>> RECIPE_TYPE = register("recipe_type", () -> RecipeType.CRAFTING);
    public static final Registry<RecipeSerializers<?>> RECIPE_SERIALIZER = register("recipe_serializer", () -> RecipeSerializers.SHAPELESS_RECIPE);
    public static final Registry<StatType<?>> STAT = register("stat_type", () -> Stats.USED);
    public static final DefaultedIdRegistry<C_7594746> f_0855735 = m_5840002("villager_type", "plains", () -> C_7594746.f_6284939);
    public static final DefaultedIdRegistry<C_2686800> f_6709405 = m_5840002("villager_profession", "none", () -> C_2686800.f_1799754);
    public static final DefaultedIdRegistry<C_4402181> f_8653272 = m_5840002("point_of_interest_type", "unemployed", () -> C_4402181.f_5489341);
    public static final DefaultedIdRegistry<C_9625670<?>> f_5665685 = m_5840002("memory_module_type", "dummy", () -> C_9625670.f_0029631);
    public static final DefaultedIdRegistry<C_5523643<?>> f_7115271 = m_5840002("sensor_type", "dummy", () -> C_5523643.f_9428606);
    public static final Registry<C_9566064> f_4612502 = register("schedule", () -> C_9566064.f_3897524);
    public static final Registry<C_2900586> f_9914554 = register("activity", () -> C_2900586.f_9760839);

    private static <T> Registry<T> register(String string, Supplier<T> supplier) {
        return m_8888841(string, new IdRegistry<>(), supplier);
    }

    private static <T> DefaultedIdRegistry<T> m_5840002(String string, String string2, Supplier<T> supplier) {
        return m_8888841(string, new DefaultedIdRegistry<>(string2), supplier);
    }

    private static <T, R extends C_3564615<T>> R m_8888841(String string, R c_3564615, Supplier<T> supplier) {
        Identifier identifier = new Identifier(string);
        f_7190678.put(identifier, supplier);
        return REGISTRY.m_8185171(identifier, c_3564615);
    }

    @Nullable
    public abstract Identifier getKey(T object);

    public abstract int getId(@Nullable T object);

    @Nullable
    public abstract T getOrDefault(@Nullable Identifier identifier);

    public abstract Optional<T> m_6375686(@Nullable Identifier identifier);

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
        return ((C_3564615)registry).m_8185171(identifier, object);
    }

    public static <T> T register(Registry<? super T> registry, int i, String string, T object) {
        return ((C_3564615)registry).m_9695058(i, new Identifier(string), object);
    }

    static {
        f_7190678.entrySet().forEach(entry -> {
            if (entry.getValue().get() == null) {
                LOGGER.error("Unable to bootstrap registry '{}'", entry.getKey());
            }
        });
        REGISTRY.forEach(c_3564615 -> {
            if (c_3564615.m_1706147()) {
                LOGGER.error("Registry '{}' was empty after loading", REGISTRY.getKey((C_3564615<?>)c_3564615));
                if (SharedConstants.isDevelopment) {
                    throw new IllegalStateException("Registry: '" + REGISTRY.getKey((C_3564615<?>)c_3564615) + "' is empty, not allowed, fix me!");
                }
            }

            if (c_3564615 instanceof DefaultedIdRegistry) {
                Identifier identifier = ((DefaultedIdRegistry)c_3564615).m_0551904();
                Validate.notNull(c_3564615.getOrDefault(identifier), "Missing default of DefaultedMappedRegistry: " + identifier);
            }
        });
    }
}

