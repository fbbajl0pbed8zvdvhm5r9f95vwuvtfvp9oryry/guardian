package net.minecraft.world.level.storage.loot;

import com.google.common.collect.Sets;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class LootContext {
    private final LootParams params;
    private final RandomSource random;
    private final LootDataResolver lootDataResolver;
    private final Set<VisitedEntry<?>> visitedElements = Sets.newLinkedHashSet();

    LootContext(LootParams lootParams, RandomSource randomSource, LootDataResolver lootDataResolver) {
        this.params = lootParams;
        this.random = randomSource;
        this.lootDataResolver = lootDataResolver;
    }

    public boolean hasParam(LootContextParam<?> lootContextParam) {
        return this.params.hasParam(lootContextParam);
    }

    public <T> T getParam(LootContextParam<T> lootContextParam) {
        return this.params.getParameter(lootContextParam);
    }

    public void addDynamicDrops(ResourceLocation resourceLocation, Consumer<ItemStack> consumer) {
        this.params.addDynamicDrops(resourceLocation, consumer);
    }

    @Nullable
    public <T> T getParamOrNull(LootContextParam<T> lootContextParam) {
        return this.params.getParamOrNull(lootContextParam);
    }

    public boolean hasVisitedElement(VisitedEntry<?> visitedEntry) {
        return this.visitedElements.contains(visitedEntry);
    }

    public boolean pushVisitedElement(VisitedEntry<?> visitedEntry) {
        return this.visitedElements.add(visitedEntry);
    }

    public void popVisitedElement(VisitedEntry<?> visitedEntry) {
        this.visitedElements.remove(visitedEntry);
    }

    public LootDataResolver getResolver() {
        return this.lootDataResolver;
    }

    public RandomSource getRandom() {
        return this.random;
    }

    public float getLuck() {
        return this.params.getLuck();
    }

    public ServerLevel getLevel() {
        return this.params.getLevel();
    }

    public static VisitedEntry<LootTable> createVisitedEntry(LootTable lootTable) {
        return new VisitedEntry(LootDataType.TABLE, lootTable);
    }

    public static VisitedEntry<LootItemCondition> createVisitedEntry(LootItemCondition lootItemCondition) {
        return new VisitedEntry(LootDataType.PREDICATE, lootItemCondition);
    }

    public static VisitedEntry<LootItemFunction> createVisitedEntry(LootItemFunction lootItemFunction) {
        return new VisitedEntry(LootDataType.MODIFIER, lootItemFunction);
    }

    public static record VisitedEntry<T>(LootDataType<T> type, T value) {
        public VisitedEntry(LootDataType<T> lootDataType, T object) {
            this.type = lootDataType;
            this.value = object;
        }

        public LootDataType<T> type() {
            return this.type;
        }

        public T value() {
            return this.value;
        }
    }

    public static enum EntityTarget implements StringRepresentable {
        THIS("this", LootContextParams.THIS_ENTITY),
        KILLER("killer", LootContextParams.KILLER_ENTITY),
        DIRECT_KILLER("direct_killer", LootContextParams.DIRECT_KILLER_ENTITY),
        KILLER_PLAYER("killer_player", LootContextParams.LAST_DAMAGE_PLAYER);

        public static final StringRepresentable.EnumCodec<EntityTarget> CODEC = StringRepresentable.fromEnum(EntityTarget::values);
        private final String name;
        private final LootContextParam<? extends Entity> param;

        private EntityTarget(String string, LootContextParam lootContextParam) {
            this.name = string;
            this.param = lootContextParam;
        }

        public LootContextParam<? extends Entity> getParam() {
            return this.param;
        }

        public static EntityTarget getByName(String string) {
            EntityTarget entityTarget = (EntityTarget)CODEC.byName(string);
            if (entityTarget != null) {
                return entityTarget;
            } else {
                throw new IllegalArgumentException("Invalid entity target " + string);
            }
        }

        public String getSerializedName() {
            return this.name;
        }
    }

    public static class Builder {
        private final LootParams params;
        @Nullable
        private RandomSource random;

        public Builder(LootParams lootParams) {
            this.params = lootParams;
        }

        public Builder withOptionalRandomSeed(long l) {
            if (l != 0L) {
                this.random = RandomSource.create(l);
            }

            return this;
        }

        public ServerLevel getLevel() {
            return this.params.getLevel();
        }

        public LootContext create(Optional<ResourceLocation> optional) {
            ServerLevel serverLevel = this.getLevel();
            MinecraftServer minecraftServer = serverLevel.getServer();
            Optional var10000 = Optional.ofNullable(this.random).or(() -> {
                Objects.requireNonNull(serverLevel);
                return optional.map(serverLevel::getRandomSequence);
            });
            Objects.requireNonNull(serverLevel);
            RandomSource randomSource = (RandomSource)var10000.orElseGet(serverLevel::getRandom);
            return new LootContext(this.params, randomSource, minecraftServer.getLootData());
        }
    }
}

