package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class CopyComponentsFunction extends LootItemConditionalFunction {
    private static final ExtraCodecs.LateBoundIdMapper<String, CopyComponentsFunction.Source<?>> SOURCES = new ExtraCodecs.LateBoundIdMapper<>();
    public static final MapCodec<CopyComponentsFunction> CODEC;
    private final CopyComponentsFunction.Source<?> source;
    private final Optional<List<DataComponentType<?>>> include;
    private final Optional<List<DataComponentType<?>>> exclude;
    private final Predicate<DataComponentType<?>> bakedPredicate;

    CopyComponentsFunction(
        List<LootItemCondition> conditions,
        CopyComponentsFunction.Source<?> source,
        Optional<List<DataComponentType<?>>> include,
        Optional<List<DataComponentType<?>>> exclude
    ) {
        super(conditions);
        this.source = source;
        this.include = include.map(List::copyOf);
        this.exclude = exclude.map(List::copyOf);
        List<Predicate<DataComponentType<?>>> list = new ArrayList<>(2);
        exclude.ifPresent(list2 -> list.add(dataComponentType -> !list2.contains(dataComponentType)));
        include.ifPresent(list2 -> list.add(list2::contains));
        this.bakedPredicate = Util.allOf(list);
    }

    @Override
    public LootItemFunctionType<CopyComponentsFunction> getType() {
        return LootItemFunctions.COPY_COMPONENTS;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.source.contextParam());
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        DataComponentGetter dataComponentGetter = this.source.get(context);
        if (dataComponentGetter != null) {
            if (dataComponentGetter instanceof DataComponentMap dataComponentMap) {
                stack.applyComponents(dataComponentMap.filter(this.bakedPredicate));
            } else {
                Collection<DataComponentType<?>> collection = this.exclude.orElse(List.of());
                this.include
                    .map(Collection::stream)
                    .orElse(BuiltInRegistries.DATA_COMPONENT_TYPE.listElements().map(Holder::value))
                    .forEach(dataComponentType -> {
                        if (!collection.contains(dataComponentType)) {
                            TypedDataComponent<?> typedDataComponent = dataComponentGetter.getTyped(dataComponentType);
                            if (typedDataComponent != null) {
                                stack.set(typedDataComponent);
                            }
                        }
                    });
            }
        }

        return stack;
    }

    public static CopyComponentsFunction.Builder copyComponentsFromEntity(ContextKey<? extends Entity> contextParam) {
        return new CopyComponentsFunction.Builder(new CopyComponentsFunction.EntitySource(contextParam));
    }

    public static CopyComponentsFunction.Builder copyComponentsFromBlockEntity(ContextKey<? extends BlockEntity> contextParam) {
        return new CopyComponentsFunction.Builder(new CopyComponentsFunction.BlockEntitySource(contextParam));
    }

    static {
        for (LootContext.EntityTarget entityTarget : LootContext.EntityTarget.values()) {
            SOURCES.put(entityTarget.getSerializedName(), new CopyComponentsFunction.EntitySource(entityTarget.getParam()));
        }

        for (LootContext.BlockEntityTarget blockEntityTarget : LootContext.BlockEntityTarget.values()) {
            SOURCES.put(blockEntityTarget.getSerializedName(), new CopyComponentsFunction.BlockEntitySource(blockEntityTarget.getParam()));
        }

        for (LootContext.ItemStackTarget itemStackTarget : LootContext.ItemStackTarget.values()) {
            SOURCES.put(itemStackTarget.getSerializedName(), new CopyComponentsFunction.ItemStackSource(itemStackTarget.getParam()));
        }

        CODEC = RecordCodecBuilder.mapCodec(
            instance -> commonFields(instance)
                .and(
                    instance.group(
                        SOURCES.codec(Codec.STRING).fieldOf("source").forGetter(copyComponentsFunction -> copyComponentsFunction.source),
                        DataComponentType.CODEC.listOf().optionalFieldOf("include").forGetter(copyComponentsFunction -> copyComponentsFunction.include),
                        DataComponentType.CODEC.listOf().optionalFieldOf("exclude").forGetter(copyComponentsFunction -> copyComponentsFunction.exclude)
                    )
                )
                .apply(instance, CopyComponentsFunction::new)
        );
    }

    record BlockEntitySource(ContextKey<? extends BlockEntity> contextParam) implements CopyComponentsFunction.Source<BlockEntity> {
        public DataComponentGetter get(BlockEntity blockEntity) {
            return blockEntity.collectComponents();
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<CopyComponentsFunction.Builder> {
        private final CopyComponentsFunction.Source<?> source;
        private Optional<ImmutableList.Builder<DataComponentType<?>>> include = Optional.empty();
        private Optional<ImmutableList.Builder<DataComponentType<?>>> exclude = Optional.empty();

        Builder(CopyComponentsFunction.Source<?> source) {
            this.source = source;
        }

        public CopyComponentsFunction.Builder include(DataComponentType<?> include) {
            if (this.include.isEmpty()) {
                this.include = Optional.of(ImmutableList.builder());
            }

            this.include.get().add(include);
            return this;
        }

        public CopyComponentsFunction.Builder exclude(DataComponentType<?> exclude) {
            if (this.exclude.isEmpty()) {
                this.exclude = Optional.of(ImmutableList.builder());
            }

            this.exclude.get().add(exclude);
            return this;
        }

        protected CopyComponentsFunction.Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new CopyComponentsFunction(
                this.getConditions(), this.source, this.include.map(ImmutableList.Builder::build), this.exclude.map(ImmutableList.Builder::build)
            );
        }
    }

    record EntitySource(ContextKey<? extends Entity> contextParam) implements CopyComponentsFunction.Source<Entity> {
        public DataComponentGetter get(Entity entity) {
            return entity;
        }
    }

    record ItemStackSource(ContextKey<? extends ItemStack> contextParam) implements CopyComponentsFunction.Source<ItemStack> {
        public DataComponentGetter get(ItemStack itemStack) {
            return itemStack.getComponents();
        }
    }

    public interface Source<T> {
        ContextKey<? extends T> contextParam();

        DataComponentGetter get(T value);

        @Nullable
        default DataComponentGetter get(LootContext context) {
            T object = context.getOptionalParameter((ContextKey<T>)this.contextParam());
            return object != null ? this.get(object) : null;
        }
    }
}

