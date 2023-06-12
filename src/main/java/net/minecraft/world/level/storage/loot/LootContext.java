package net.minecraft.world.level.storage.loot;

import com.google.common.collect.Sets;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootContext stores various context information for loot generation.
 * This includes the Level as well as any known {@link LootContextParam}s.
 */
public class LootContext {
    private final LootParams params;
    private final RandomSource random;
    private final LootDataResolver lootDataResolver;
    private final Set<LootContext.VisitedEntry<?>> visitedElements = Sets.newLinkedHashSet();

    LootContext(LootParams params, RandomSource random, LootDataResolver lootDataResolver) {
        this.params = params;
        this.random = random;
        this.lootDataResolver = lootDataResolver;
    }

    /**
     * Check whether the given parameter is present in this context.
     */
    public boolean hasParam(LootContextParam<?> parameter) {
        return this.params.hasParam(parameter);
    }

    /**
     * Get the value of the given parameter.
     * 
     * @throws NoSuchElementException if the parameter is not present in this context
     */
    public <T> T getParam(LootContextParam<T> param) {
        return this.params.getParameter(param);
    }

    /**
     * Add the dynamic drops for the given dynamic drops name to the given consumer.
     * If no dynamic drops provider for the given name has been registered to this LootContext, nothing is generated.
     * 
     * @see DynamicDrops
     */
    public void addDynamicDrops(ResourceLocation name, Consumer<ItemStack> consumer) {
        this.params.addDynamicDrops(name, consumer);
    }

    /**
     * Get the value of the given parameter if it is present in this context, null otherwise.
     */
    @Nullable
    public <T> T getParamOrNull(LootContextParam<T> parameter) {
        return this.params.getParamOrNull(parameter);
    }

    public boolean hasVisitedElement(LootContext.VisitedEntry<?> element) {
        return this.visitedElements.contains(element);
    }

    public boolean pushVisitedElement(LootContext.VisitedEntry<?> element) {
        return this.visitedElements.add(element);
    }

    public void popVisitedElement(LootContext.VisitedEntry<?> element) {
        this.visitedElements.remove(element);
    }

    public LootDataResolver getResolver() {
        return this.lootDataResolver;
    }

    public RandomSource getRandom() {
        return this.random;
    }

    /**
     * The luck value for this loot context. This is usually just the player's {@linkplain Attributes#LUCK luck value}, however it may be modified depending on the context of the looting.
     * When fishing for example it is increased based on the Luck of the Sea enchantment.
     */
    public float getLuck() {
        return this.params.getLuck();
    }

    public ServerLevel getLevel() {
        return this.params.getLevel();
    }

    public static LootContext.VisitedEntry<LootTable> createVisitedEntry(LootTable lootTable) {
        return new LootContext.VisitedEntry<>(LootDataType.TABLE, lootTable);
    }

    public static LootContext.VisitedEntry<LootItemCondition> createVisitedEntry(LootItemCondition predicate) {
        return new LootContext.VisitedEntry<>(LootDataType.PREDICATE, predicate);
    }

    public static LootContext.VisitedEntry<LootItemFunction> createVisitedEntry(LootItemFunction modifier) {
        return new LootContext.VisitedEntry<>(LootDataType.MODIFIER, modifier);
    }

    public static class Builder {
        private final LootParams params;
        @Nullable
        private RandomSource random;

        public Builder(LootParams params) {
            this.params = params;
        }

        public LootContext.Builder withOptionalRandomSeed(long seed) {
            if (seed != 0L) {
                this.random = RandomSource.create(seed);
            }

            return this;
        }

        public ServerLevel getLevel() {
            return this.params.getLevel();
        }

        public LootContext create(@Nullable ResourceLocation location) {
            ServerLevel serverLevel = this.getLevel();
            MinecraftServer minecraftServer = serverLevel.getServer();
            RandomSource randomSource;
            if (this.random != null) {
                randomSource = this.random;
            } else if (location != null) {
                randomSource = serverLevel.getRandomSequence(location);
            } else {
                randomSource = serverLevel.getRandom();
            }

            return new LootContext(this.params, randomSource, minecraftServer.getLootData());
        }
    }

    /**
     * Represents a type of entity that can be looked up in a {@link LootContext} using a {@link LootContextParam}.
     */
    public enum EntityTarget {
        /**
         * Looks up {@link LootContextParams#THIS_ENTITY}.
         */
        THIS("this", LootContextParams.THIS_ENTITY),
        /**
         * Looks up {@link LootContextParams#KILLER_ENTITY}.
         */
        KILLER("killer", LootContextParams.KILLER_ENTITY),
        /**
         * Looks up {@link LootContextParams#DIRECT_KILLER_ENTITY}.
         */
        DIRECT_KILLER("direct_killer", LootContextParams.DIRECT_KILLER_ENTITY),
        /**
         * Looks up {@link LootContextParams#LAST_DAMAGE_PLAYER}.
         */
        KILLER_PLAYER("killer_player", LootContextParams.LAST_DAMAGE_PLAYER);

        final String name;
        private final LootContextParam<? extends Entity> param;

        EntityTarget(String name, LootContextParam<? extends Entity> param) {
            this.name = name;
            this.param = param;
        }

        public LootContextParam<? extends Entity> getParam() {
            return this.param;
        }

        public static LootContext.EntityTarget getByName(String name) {
            for (LootContext.EntityTarget entityTarget : values()) {
                if (entityTarget.name.equals(name)) {
                    return entityTarget;
                }
            }

            throw new IllegalArgumentException("Invalid entity target " + name);
        }

        public static class Serializer extends TypeAdapter<LootContext.EntityTarget> {
            public void write(JsonWriter writer, LootContext.EntityTarget entityTarget) throws IOException {
                writer.value(entityTarget.name);
            }

            public LootContext.EntityTarget read(JsonReader reader) throws IOException {
                return LootContext.EntityTarget.getByName(reader.nextString());
            }
        }
    }

    public record VisitedEntry<T>(LootDataType<T> type, T value) {
    }
}

