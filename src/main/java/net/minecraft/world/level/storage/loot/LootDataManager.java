package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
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
    public static final LootDataId<LootTable> EMPTY_LOOT_TABLE_KEY = new LootDataId<>(LootDataType.TABLE, BuiltInLootTables.EMPTY);
    private Map<LootDataId<?>, ?> elements = Map.of();
    private Multimap<LootDataType<?>, ResourceLocation> typeKeys = ImmutableMultimap.of();

    @Override
    public final CompletableFuture<Void> reload(
        PreparableReloadListener.PreparationBarrier preparationBarrier,
        ResourceManager resourceManager,
        ProfilerFiller preparationsProfiler,
        ProfilerFiller reloadProfiler,
        Executor backgroundExecutor,
        Executor gameExecutor
    ) {
        Map<LootDataType<?>, Map<ResourceLocation, ?>> map = new HashMap<>();
        CompletableFuture<?>[] completableFutures = LootDataType.values()
            .map(lootDataType -> scheduleElementParse((LootDataType<?>)lootDataType, resourceManager, backgroundExecutor, map))
            .toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(completableFutures).thenCompose(preparationBarrier::wait).thenAcceptAsync(ignored -> this.apply(map), gameExecutor);
    }

    private static <T> CompletableFuture<?> scheduleElementParse(
        LootDataType<T> lootDataType,
        ResourceManager resourceManager,
        Executor backgroundExecutor,
        Map<LootDataType<?>, Map<ResourceLocation, ?>> elementCollector
    ) {
        Map<ResourceLocation, T> map = new HashMap<>();
        elementCollector.put(lootDataType, map);
        return CompletableFuture.runAsync(
            () -> {
                Map<ResourceLocation, JsonElement> map2 = new HashMap<>();
                SimpleJsonResourceReloadListener.scanDirectory(resourceManager, lootDataType.directory(), lootDataType.parser(), map2);
                map2.forEach(
                    (elementName, elementJson) -> lootDataType.deserialize(elementName, elementJson).ifPresent(element -> map.put(elementName, (T)element))
                );
            },
            backgroundExecutor
        );
    }

    private void apply(Map<LootDataType<?>, Map<ResourceLocation, ?>> collectedElements) {
        Object object = collectedElements.get(LootDataType.TABLE).remove(BuiltInLootTables.EMPTY);
        if (object != null) {
            LOGGER.warn("Datapack tried to redefine {} loot table, ignoring", BuiltInLootTables.EMPTY);
        }

        Builder<LootDataId<?>, Object> builder = ImmutableMap.builder();
        com.google.common.collect.ImmutableMultimap.Builder<LootDataType<?>, ResourceLocation> builder2 = ImmutableMultimap.builder();
        collectedElements.forEach((lootDataType, elements) -> elements.forEach((elementName, element) -> {
            builder.put(new LootDataId(lootDataType, elementName), element);
            builder2.put(lootDataType, elementName);
        }));
        builder.put(EMPTY_LOOT_TABLE_KEY, LootTable.EMPTY);
        final Map<LootDataId<?>, ?> map = builder.build();
        ValidationContext validationContext = new ValidationContext(LootContextParamSets.ALL_PARAMS, new LootDataResolver() {
            @Nullable
            @Override
            public <T> T getElement(LootDataId<T> id) {
                return (T)map.get(id);
            }
        });
        map.forEach((id, element) -> castAndValidate(validationContext, id, element));
        validationContext.getProblems()
            .forEach((errorOwner, errorMessage) -> LOGGER.warn("Found loot table element validation problem in {}: {}", errorOwner, errorMessage));
        this.elements = map;
        this.typeKeys = builder2.build();
    }

    private static <T> void castAndValidate(ValidationContext context, LootDataId<T> id, Object element) {
        id.type().runValidation(context, id, (T)element);
    }

    @Nullable
    @Override
    public <T> T getElement(LootDataId<T> id) {
        return (T)this.elements.get(id);
    }

    public Collection<ResourceLocation> getKeys(LootDataType<?> type) {
        return this.typeKeys.get(type);
    }

    public static LootItemCondition createComposite(LootItemCondition[] terms) {
        return new LootDataManager.CompositePredicate(terms);
    }

    public static LootItemFunction createComposite(LootItemFunction[] functions) {
        return new LootDataManager.FunctionSequence(functions);
    }

    static class CompositePredicate implements LootItemCondition {
        private final LootItemCondition[] terms;
        private final Predicate<LootContext> composedPredicate;

        CompositePredicate(LootItemCondition[] terms) {
            this.terms = terms;
            this.composedPredicate = LootItemConditions.andConditions(terms);
        }

        public final boolean test(LootContext context) {
            return this.composedPredicate.test(context);
        }

        /**
         * Validate that this object is used correctly according to the given ValidationContext.
         */
        @Override
        public void validate(ValidationContext context) {
            LootItemCondition.super.validate(context);

            for (int i = 0; i < this.terms.length; i++) {
                this.terms[i].validate(context.forChild(".term[" + i + "]"));
            }
        }

        @Override
        public LootItemConditionType getType() {
            throw new UnsupportedOperationException();
        }
    }

    static class FunctionSequence implements LootItemFunction {
        protected final LootItemFunction[] functions;
        private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

        public FunctionSequence(LootItemFunction[] functions) {
            this.functions = functions;
            this.compositeFunction = LootItemFunctions.compose(functions);
        }

        public ItemStack apply(ItemStack stack, LootContext context) {
            return this.compositeFunction.apply(stack, context);
        }

        /**
         * Validate that this object is used correctly according to the given ValidationContext.
         */
        @Override
        public void validate(ValidationContext context) {
            LootItemFunction.super.validate(context);

            for (int i = 0; i < this.functions.length; i++) {
                this.functions[i].validate(context.forChild(".function[" + i + "]"));
            }
        }

        @Override
        public LootItemFunctionType getType() {
            throw new UnsupportedOperationException();
        }
    }
}

