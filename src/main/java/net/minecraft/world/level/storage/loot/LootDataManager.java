package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.slf4j.Logger;

public class LootDataManager implements PreparableReloadListener, LootDataResolver {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final LootDataId<LootTable> EMPTY_LOOT_TABLE_KEY;
    private Map<LootDataId<?>, ?> elements = Map.of();
    private Multimap<LootDataType<?>, ResourceLocation> typeKeys = ImmutableMultimap.of();

    public final CompletableFuture<Void> reload(PreparableReloadListener.PreparationBarrier preparationBarrier, ResourceManager resourceManager, ProfilerFiller profilerFiller, ProfilerFiller profilerFiller2, Executor executor, Executor executor2) {
        Map<LootDataType<?>, Map<ResourceLocation, ?>> map = new HashMap();
        CompletableFuture<?>[] completableFutures = (CompletableFuture[])LootDataType.values().map((lootDataType) -> {
            return scheduleElementParse(lootDataType, resourceManager, executor, map);
        }).toArray((i) -> {
            return new CompletableFuture[i];
        });
        CompletableFuture var10000 = CompletableFuture.allOf(completableFutures);
        Objects.requireNonNull(preparationBarrier);
        return var10000.thenCompose(preparationBarrier::wait).thenAcceptAsync((void_) -> {
            this.apply(map);
        }, executor2);
    }

    private static <T> CompletableFuture<?> scheduleElementParse(LootDataType<T> lootDataType, ResourceManager resourceManager, Executor executor, Map<LootDataType<?>, Map<ResourceLocation, ?>> map) {
        Map<ResourceLocation, T> map2 = new HashMap();
        map.put(lootDataType, map2);
        return CompletableFuture.runAsync(() -> {
            Map<ResourceLocation, JsonElement> map2x = new HashMap();
            SimpleJsonResourceReloadListener.scanDirectory(resourceManager, lootDataType.directory(), lootDataType.parser(), map2x);
            map2x.forEach((resourceLocation, jsonElement) -> {
                lootDataType.deserialize(resourceLocation, jsonElement).ifPresent((object) -> {
                    map2.put(resourceLocation, object);
                });
            });
        }, executor);
    }

    private void apply(Map<LootDataType<?>, Map<ResourceLocation, ?>> map) {
        Object object = ((Map)map.get(LootDataType.TABLE)).remove(BuiltInLootTables.EMPTY);
        if (object != null) {
            LOGGER.warn((String)"Datapack tried to redefine {} loot table, ignoring", (Object)BuiltInLootTables.EMPTY);
        }

        ImmutableMap.Builder<LootDataId<?>, Object> builder = ImmutableMap.builder();
        ImmutableMultimap.Builder<LootDataType<?>, ResourceLocation> builder2 = ImmutableMultimap.builder();
        map.forEach((lootDataType, mapx) -> {
            mapx.forEach((resourceLocation, object) -> {
                builder.put(new LootDataId(lootDataType, resourceLocation), object);
                builder2.put(lootDataType, resourceLocation);
            });
        });
        builder.put(EMPTY_LOOT_TABLE_KEY, LootTable.EMPTY);
        final Map<LootDataId<?>, ?> map2 = builder.build();
        ValidationContext validationContext = new ValidationContext(LootContextParamSets.ALL_PARAMS, new LootDataResolver() {
            @Nullable
            public <T> T getElement(LootDataId<T> lootDataId) {
                return map2.get(lootDataId);
            }
        });
        map2.forEach((lootDataId, objectx) -> {
            castAndValidate(validationContext, lootDataId, objectx);
        });
        validationContext.getProblems().forEach((string, string2) -> {
            LOGGER.warn((String)"Found loot table element validation problem in {}: {}", (Object)string, (Object)string2);
        });
        this.elements = map2;
        this.typeKeys = builder2.build();
    }

    private static <T> void castAndValidate(ValidationContext validationContext, LootDataId<T> lootDataId, Object object) {
        lootDataId.type().runValidation(validationContext, lootDataId, object);
    }

    @Nullable
    public <T> T getElement(LootDataId<T> lootDataId) {
        return this.elements.get(lootDataId);
    }

    public Collection<ResourceLocation> getKeys(LootDataType<?> lootDataType) {
        return this.typeKeys.get(lootDataType);
    }

    public static LootItemCondition createComposite(LootItemCondition[] lootItemConditions) {
        return new CompositePredicate(lootItemConditions);
    }

    public static LootItemFunction createComposite(LootItemFunction[] lootItemFunctions) {
        return new FunctionSequence(lootItemFunctions);
    }

    static {
        EMPTY_LOOT_TABLE_KEY = new LootDataId(LootDataType.TABLE, BuiltInLootTables.EMPTY);
    }

    static class CompositePredicate implements LootItemCondition {
        private final LootItemCondition[] terms;
        private final Predicate<LootContext> composedPredicate;

        CompositePredicate(LootItemCondition[] lootItemConditions) {
            this.terms = lootItemConditions;
            this.composedPredicate = LootItemConditions.andConditions(lootItemConditions);
        }

        public final boolean test(LootContext lootContext) {
            return this.composedPredicate.test(lootContext);
        }

        public void validate(ValidationContext validationContext) {
            LootItemCondition.super.validate(validationContext);

            for(int i = 0; i < this.terms.length; ++i) {
                this.terms[i].validate(validationContext.forChild(".term[" + i + "]"));
            }

        }

        public LootItemConditionType getType() {
            throw new UnsupportedOperationException();
        }
    }

    static class FunctionSequence implements LootItemFunction {
        protected final LootItemFunction[] functions;
        private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

        public FunctionSequence(LootItemFunction[] lootItemFunctions) {
            this.functions = lootItemFunctions;
            this.compositeFunction = LootItemFunctions.compose(lootItemFunctions);
        }

        public ItemStack apply(ItemStack itemStack, LootContext lootContext) {
            return (ItemStack)this.compositeFunction.apply(itemStack, lootContext);
        }

        public void validate(ValidationContext validationContext) {
            LootItemFunction.super.validate(validationContext);

            for(int i = 0; i < this.functions.length; ++i) {
                this.functions[i].validate(validationContext.forChild(".function[" + i + "]"));
            }

        }

        public LootItemFunctionType getType() {
            throw new UnsupportedOperationException();
        }
    }
}

