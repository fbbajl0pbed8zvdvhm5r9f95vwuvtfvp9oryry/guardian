package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootContext stores various context information for loot generation.
 * This includes the Level as well as any known {@link LootContextParam}s.
 */
public class LootContext {
    private final RandomSource random;
    private final float luck;
    private final ServerLevel level;
    private final Function<ResourceLocation, LootTable> lootTables;
    private final Set<LootTable> visitedTables = Sets.newLinkedHashSet();
    private final Function<ResourceLocation, LootItemCondition> conditions;
    private final Set<LootItemCondition> visitedConditions = Sets.newLinkedHashSet();
    private final Map<LootContextParam<?>, Object> params;
    private final Map<ResourceLocation, LootContext.DynamicDrop> dynamicDrops;

    LootContext(
        RandomSource random,
        float luck,
        ServerLevel level,
        Function<ResourceLocation, LootTable> lootTables,
        Function<ResourceLocation, LootItemCondition> conditions,
        Map<LootContextParam<?>, Object> params,
        Map<ResourceLocation, LootContext.DynamicDrop> dynamicDrops
    ) {
        this.random = random;
        this.luck = luck;
        this.level = level;
        this.lootTables = lootTables;
        this.conditions = conditions;
        this.params = ImmutableMap.copyOf(params);
        this.dynamicDrops = ImmutableMap.copyOf(dynamicDrops);
    }

    /**
     * Check whether the given parameter is present in this context.
     */
    public boolean hasParam(LootContextParam<?> parameter) {
        return this.params.containsKey(parameter);
    }

    /**
     * Get the value of the given parameter.
     * 
     * @throws NoSuchElementException if the parameter is not present in this context
     */
    public <T> T getParam(LootContextParam<T> param) {
        T object = (T)this.params.get(param);
        if (object == null) {
            throw new NoSuchElementException(param.getName().toString());
        } else {
            return object;
        }
    }

    /**
     * Add the dynamic drops for the given dynamic drops name to the given consumer.
     * If no dynamic drops provider for the given name has been registered to this LootContext, nothing is generated.
     * 
     * @see DynamicDrops
     */
    public void addDynamicDrops(ResourceLocation name, Consumer<ItemStack> consumer) {
        LootContext.DynamicDrop dynamicDrop = this.dynamicDrops.get(name);
        if (dynamicDrop != null) {
            dynamicDrop.add(this, consumer);
        }
    }

    /**
     * Get the value of the given parameter if it is present in this context, null otherwise.
     */
    @Nullable
    public <T> T getParamOrNull(LootContextParam<T> parameter) {
        return (T)this.params.get(parameter);
    }

    public boolean addVisitedTable(LootTable lootTable) {
        return this.visitedTables.add(lootTable);
    }

    public void removeVisitedTable(LootTable lootTable) {
        this.visitedTables.remove(lootTable);
    }

    public boolean addVisitedCondition(LootItemCondition condition) {
        return this.visitedConditions.add(condition);
    }

    public void removeVisitedCondition(LootItemCondition condition) {
        this.visitedConditions.remove(condition);
    }

    public LootTable getLootTable(ResourceLocation tableId) {
        return this.lootTables.apply(tableId);
    }

    @Nullable
    public LootItemCondition getCondition(ResourceLocation conditionId) {
        return this.conditions.apply(conditionId);
    }

    public RandomSource getRandom() {
        return this.random;
    }

    /**
     * The luck value for this loot context. This is usually just the player's {@linkplain Attributes#LUCK luck value}, however it may be modified depending on the context of the looting.
     * When fishing for example it is increased based on the Luck of the Sea enchantment.
     */
    public float getLuck() {
        return this.luck;
    }

    public ServerLevel getLevel() {
        return this.level;
    }

    public static class Builder {
        private final ServerLevel level;
        private final Map<LootContextParam<?>, Object> params = Maps.newIdentityHashMap();
        private final Map<ResourceLocation, LootContext.DynamicDrop> dynamicDrops = Maps.newHashMap();
        private RandomSource random;
        private float luck;

        public Builder(ServerLevel level) {
            this.level = level;
        }

        public LootContext.Builder withRandom(RandomSource random) {
            this.random = random;
            return this;
        }

        public LootContext.Builder withOptionalRandomSeed(long seed) {
            if (seed != 0L) {
                this.random = RandomSource.create(seed);
            }

            return this;
        }

        public LootContext.Builder withOptionalRandomSeed(long seed, RandomSource random) {
            if (seed == 0L) {
                this.random = random;
            } else {
                this.random = RandomSource.create(seed);
            }

            return this;
        }

        public LootContext.Builder withLuck(float luck) {
            this.luck = luck;
            return this;
        }

        public <T> LootContext.Builder withParameter(LootContextParam<T> parameter, T value) {
            this.params.put(parameter, value);
            return this;
        }

        public <T> LootContext.Builder withOptionalParameter(LootContextParam<T> parameter, @Nullable T value) {
            if (value == null) {
                this.params.remove(parameter);
            } else {
                this.params.put(parameter, value);
            }

            return this;
        }

        /**
         * Registers a DynamicDrop to the LootContext.
         * 
         * @see LootContext.DynamicDrop
         */
        public LootContext.Builder withDynamicDrop(ResourceLocation dynamicDropId, LootContext.DynamicDrop dynamicDrop) {
            LootContext.DynamicDrop dynamicDrop2 = this.dynamicDrops.put(dynamicDropId, dynamicDrop);
            if (dynamicDrop2 != null) {
                throw new IllegalStateException("Duplicated dynamic drop '" + this.dynamicDrops + "'");
            } else {
                return this;
            }
        }

        public ServerLevel getLevel() {
            return this.level;
        }

        public <T> T getParameter(LootContextParam<T> parameter) {
            T object = (T)this.params.get(parameter);
            if (object == null) {
                throw new IllegalArgumentException("No parameter " + parameter);
            } else {
                return object;
            }
        }

        @Nullable
        public <T> T getOptionalParameter(LootContextParam<T> parameter) {
            return (T)this.params.get(parameter);
        }

        public LootContext create(LootContextParamSet parameterSet) {
            Set<LootContextParam<?>> set = Sets.difference(this.params.keySet(), parameterSet.getAllowed());
            if (!set.isEmpty()) {
                throw new IllegalArgumentException("Parameters not allowed in this parameter set: " + set);
            }

            Set<LootContextParam<?>> set2 = Sets.difference(parameterSet.getRequired(), this.params.keySet());
            if (!set2.isEmpty()) {
                throw new IllegalArgumentException("Missing required parameters: " + set2);
            }

            RandomSource randomSource = this.random;
            if (randomSource == null) {
                randomSource = RandomSource.create();
            }

            MinecraftServer minecraftServer = this.level.getServer();
            return new LootContext(
                randomSource,
                this.luck,
                this.level,
                minecraftServer.getLootTables()::get,
                minecraftServer.getPredicateManager()::get,
                this.params,
                this.dynamicDrops
            );
        }
    }

    /**
     * DynamicDrop allows a loot generating object (e.g. a Block or Entity) to provide dynamic drops to a loot table.
     * An example of this are shulker boxes, which provide their contents as a dynamic drop source.
     * Dynamic drops are registered with a name using {@link LootContext.Builder#withDynamicDrop}.
     * 
     * These dynamic drops can then be referenced from a loot table using {@link DynamicLoot}.
     */
    @FunctionalInterface
    public interface DynamicDrop {
        void add(LootContext lootContext, Consumer<ItemStack> stackConsumer);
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
}

