package net.minecraft.world.gen.loot;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;

public class LootContext {
    private final Random random;
    private final float luck;
    private final ServerWorld world;
    private final LootTables lootTables;
    private final Set<LootTable> visitedLootTables = Sets.newLinkedHashSet();
    private final Map<LootContextParameter<?>, Object> f_22515907;
    private final Map<Identifier, LootContext.DynamicDrop> f_36270948;

    private LootContext(
        Random random,
        float f,
        ServerWorld serverWorld,
        LootTables lootTables,
        Map<LootContextParameter<?>, Object> map,
        Map<Identifier, LootContext.DynamicDrop> map2
    ) {
        this.random = random;
        this.luck = f;
        this.world = serverWorld;
        this.lootTables = lootTables;
        this.f_22515907 = ImmutableMap.copyOf(map);
        this.f_36270948 = ImmutableMap.copyOf(map2);
    }

    public boolean m_90953964(LootContextParameter<?> lootContextParameter) {
        return this.f_22515907.containsKey(lootContextParameter);
    }

    public void m_33400648(Identifier identifier, Consumer<ItemStack> consumer) {
        LootContext.DynamicDrop dynamicDrop = this.f_36270948.get(identifier);
        if (dynamicDrop != null) {
            dynamicDrop.add(this, consumer);
        }
    }

    @Nullable
    public <T> T m_16290666(LootContextParameter<T> lootContextParameter) {
        return (T)this.f_22515907.get(lootContextParameter);
    }

    public boolean addVisitedLootTable(LootTable lootTable) {
        return this.visitedLootTables.add(lootTable);
    }

    public void removeVisitedLootTable(LootTable lootTable) {
        this.visitedLootTables.remove(lootTable);
    }

    public LootTables getLootTables() {
        return this.lootTables;
    }

    public Random getRandom() {
        return this.random;
    }

    public float getLuck() {
        return this.luck;
    }

    public ServerWorld getWorld() {
        return this.world;
    }

    public static class Builder {
        private final ServerWorld world;
        private final Map<LootContextParameter<?>, Object> parameters = Maps.newIdentityHashMap();
        private final Map<Identifier, LootContext.DynamicDrop> dynamicDrops = Maps.newHashMap();
        private Random random;
        private float luck;

        public Builder(ServerWorld serverWorld) {
            this.world = serverWorld;
        }

        public LootContext.Builder setRandom(Random random) {
            this.random = random;
            return this;
        }

        public LootContext.Builder setOptionalRandomSeed(long l) {
            if (l != 0L) {
                this.random = new Random(l);
            }

            return this;
        }

        public LootContext.Builder setOptionalRandomSeed(long l, Random random) {
            if (l == 0L) {
                this.random = random;
            } else {
                this.random = new Random(l);
            }

            return this;
        }

        public LootContext.Builder setLuck(float f) {
            this.luck = f;
            return this;
        }

        public <T> LootContext.Builder setParameter(LootContextParameter<T> lootContextParameter, T object) {
            this.parameters.put(lootContextParameter, object);
            return this;
        }

        public <T> LootContext.Builder setOptionalParameter(LootContextParameter<T> lootContextParameter, @Nullable T object) {
            if (object == null) {
                this.parameters.remove(lootContextParameter);
            } else {
                this.parameters.put(lootContextParameter, object);
            }

            return this;
        }

        public LootContext.Builder setDynamicDrop(Identifier identifier, LootContext.DynamicDrop dynamicDrop) {
            LootContext.DynamicDrop dynamicDrop2 = this.dynamicDrops.put(identifier, dynamicDrop);
            if (dynamicDrop2 != null) {
                throw new IllegalStateException("Duplicated dynamic drop '" + this.dynamicDrops + "'");
            } else {
                return this;
            }
        }

        public ServerWorld getWorld() {
            return this.world;
        }

        public <T> T getParameter(LootContextParameter<T> lootContextParameter) {
            T object = (T)this.parameters.get(lootContextParameter);
            if (object == null) {
                throw new IllegalArgumentException("No parameter " + lootContextParameter);
            } else {
                return object;
            }
        }

        @Nullable
        public <T> T getOptionalParameter(LootContextParameter<T> lootContextParameter) {
            return (T)this.parameters.get(lootContextParameter);
        }

        public LootContext build(LootContextParameterSet lootContextParameterSet) {
            Set<LootContextParameter<?>> set = Sets.difference(this.parameters.keySet(), lootContextParameterSet.getAllowed());
            if (!set.isEmpty()) {
                throw new IllegalArgumentException("Parameters not allowed in this parameter set: " + set);
            }

            Set<LootContextParameter<?>> set2 = Sets.difference(lootContextParameterSet.getRequired(), this.parameters.keySet());
            if (!set2.isEmpty()) {
                throw new IllegalArgumentException("Missing required parameters: " + set2);
            }

            Random random = this.random;
            if (random == null) {
                random = new Random();
            }

            return new LootContext(random, this.luck, this.world, this.world.getServer().getLootTables(), this.parameters, this.dynamicDrops);
        }
    }

    @FunctionalInterface
    public interface DynamicDrop {
        void add(LootContext lootContext, Consumer<ItemStack> consumer);
    }

    public enum EntityTarget {
        THIS("this", LootContextParameters.THIS_ENTITY),
        KILLER("killer", LootContextParameters.KILLER_ENTITY),
        DIRECT_KILLER("direct_killer", LootContextParameters.DIRECT_KILLER_ENTITY),
        KILLER_PLAYER("killer_player", LootContextParameters.LAST_DAMAGE_PLAYER);

        private final String id;
        private final LootContextParameter<? extends Entity> f_66011023;

        EntityTarget(String string, LootContextParameter<? extends Entity> lootContextParameter) {
            this.id = string;
            this.f_66011023 = lootContextParameter;
        }

        public LootContextParameter<? extends Entity> m_08857173() {
            return this.f_66011023;
        }

        public static LootContext.EntityTarget byId(String string) {
            for (LootContext.EntityTarget entityTarget : values()) {
                if (entityTarget.id.equals(string)) {
                    return entityTarget;
                }
            }

            throw new IllegalArgumentException("Invalid entity target " + string);
        }

        public static class Serializer extends TypeAdapter<LootContext.EntityTarget> {
            public void write(JsonWriter jsonWriter, LootContext.EntityTarget entityTarget) throws IOException {
                jsonWriter.value(entityTarget.id);
            }

            public LootContext.EntityTarget read(JsonReader jsonReader) throws IOException {
                return LootContext.EntityTarget.byId(jsonReader.nextString());
            }
        }
    }
}

