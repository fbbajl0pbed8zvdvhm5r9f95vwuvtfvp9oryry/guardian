package net.minecraft.util.registry;

import java.util.Iterator;
import java.util.Random;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.Motive;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.stat.StatType;
import net.minecraft.util.IdObjectIterable;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSourceType;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.chunk.ChunkGeneratorType;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public interface Registry<T> extends IdObjectIterable<T> {
    Logger LOGGER = LogManager.getLogger();
    Registry<Registry<?>> REGISTRY = new IdRegistry<>();
    Registry<Block> BLOCK = register("block", new DefaultedIdRegistry<>(new Identifier("air")));
    Registry<Fluid> FLUID = register("fluid", new DefaultedIdRegistry<>(new Identifier("empty")));
    Registry<Motive> MOTIVE = register("motive", new DefaultedIdRegistry<>(new Identifier("kebab")));
    Registry<Potion> POTION = register("potion", new DefaultedIdRegistry<>(new Identifier("empty")));
    Registry<DimensionType> DIMENSION_TYPE = register("dimension_type", new IdRegistry<>());
    Registry<Identifier> CUSTOM_STAT = register("custom_stat", new IdRegistry<>());
    Registry<Biome> BIOME = register("biome", new IdRegistry<>());
    Registry<BiomeSourceType<?, ?>> BIOME_SOURCE_TYPE = register("biome_source_type", new IdRegistry<>());
    Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = register("block_entity_type", new IdRegistry<>());
    Registry<ChunkGeneratorType<?, ?>> CHUNK_GENERATOR_TYPE = register("chunk_generator_type", new IdRegistry<>());
    Registry<Enchantment> ENCHANTMENT = register("enchantment", new IdRegistry<>());
    Registry<EntityType<?>> ENTITY_TYPE = register("entity_type", new IdRegistry<>());
    Registry<Item> ITEM = register("item", new IdRegistry<>());
    Registry<StatusEffect> STATUS_EFFECT = register("mob_effect", new IdRegistry<>());
    Registry<ParticleType<? extends ParticleOptions>> PARTICLE_TYPE = register("particle_type", new IdRegistry<>());
    Registry<SoundEvent> SOUND_EVENT = register("sound_event", new IdRegistry<>());
    Registry<StatType<?>> STAT = register("stats", new IdRegistry<>());

    static <T> Registry<T> register(String string, Registry<T> registry) {
        REGISTRY.register(new Identifier(string), registry);
        return registry;
    }

    static void init() {
        REGISTRY.forEach(registry -> {
            if (registry.isEmpty()) {
                LOGGER.error("Registry '{}' was empty after loading", REGISTRY.getKey((Registry<?>)registry));
                if (SharedConstants.isDevelopment) {
                    throw new IllegalStateException("Registry: '" + REGISTRY.getKey((Registry<?>)registry) + "' is empty, not allowed, fix me!");
                }
            }

            if (registry instanceof DefaultedIdRegistry) {
                Identifier identifier = registry.getDefaultKey();
                Validate.notNull(registry.get(identifier), "Missing default of DefaultedMappedRegistry: " + identifier);
            }
        });
    }

    @Nullable
    Identifier getKey(T object);

    T getOrDefault(@Nullable Identifier identifier);

    Identifier getDefaultKey();

    int getId(@Nullable T object);

    @Nullable
    T get(int i);

    @Override
    Iterator<T> iterator();

    @Nullable
    T get(@Nullable Identifier identifier);

    void register(int i, Identifier identifier, T object);

    void register(Identifier identifier, T object);

    Set<Identifier> keySet();

    boolean isEmpty();

    @Nullable
    T pick(Random random);

    default Stream<T> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }

    boolean containsKey(Identifier identifier);
}

