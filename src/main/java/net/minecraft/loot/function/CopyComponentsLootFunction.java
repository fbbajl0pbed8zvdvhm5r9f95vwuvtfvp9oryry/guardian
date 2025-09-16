package net.minecraft.loot.function;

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
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.Component;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.ComponentType;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Util;
import net.minecraft.util.context.ContextParameter;
import net.minecraft.util.dynamic.Codecs;

public class CopyComponentsLootFunction extends ConditionalLootFunction {
    private static final Codecs.IdMapper<String, CopyComponentsLootFunction.ComponentsSource<?>> SOURCES = new Codecs.IdMapper<>();
    public static final MapCodec<CopyComponentsLootFunction> CODEC;
    private final CopyComponentsLootFunction.ComponentsSource<?> source;
    private final Optional<List<ComponentType<?>>> include;
    private final Optional<List<ComponentType<?>>> exclude;
    private final Predicate<ComponentType<?>> filter;

    CopyComponentsLootFunction(
        List<LootCondition> conditions,
        CopyComponentsLootFunction.ComponentsSource<?> source,
        Optional<List<ComponentType<?>>> include,
        Optional<List<ComponentType<?>>> exclude
    ) {
        super(conditions);
        this.source = source;
        this.include = include.map(List::copyOf);
        this.exclude = exclude.map(List::copyOf);
        List<Predicate<ComponentType<?>>> list = new ArrayList<>(2);
        exclude.ifPresent(excludedTypes -> list.add(type -> !excludedTypes.contains(type)));
        include.ifPresent(includedTypes -> list.add(includedTypes::contains));
        this.filter = Util.allOf(list);
    }

    @Override
    public LootFunctionType<CopyComponentsLootFunction> getType() {
        return LootFunctionTypes.COPY_COMPONENTS;
    }

    @Override
    public Set<ContextParameter<?>> getAllowedParameters() {
        return Set.of(this.source.contextParam());
    }

    @Override
    public ItemStack process(ItemStack stack, LootContext context) {
        ComponentsAccess componentsAccess = this.source.getComponents(context);
        if (componentsAccess != null) {
            if (componentsAccess instanceof ComponentMap componentMap) {
                stack.applyComponentsFrom(componentMap.filtered(this.filter));
            } else {
                Collection<ComponentType<?>> collection = this.exclude.orElse(List.of());
                this.include.map(Collection::stream).orElse(Registries.DATA_COMPONENT_TYPE.streamEntries().map(RegistryEntry::value)).forEach(type -> {
                    if (!collection.contains(type)) {
                        Component<?> component = componentsAccess.getTyped(type);
                        if (component != null) {
                            stack.set(component);
                        }
                    }
                });
            }
        }

        return stack;
    }

    public static CopyComponentsLootFunction.Builder entity(ContextParameter<? extends Entity> parameter) {
        return new CopyComponentsLootFunction.Builder(new CopyComponentsLootFunction.EntityComponentsSource(parameter));
    }

    public static CopyComponentsLootFunction.Builder blockEntity(ContextParameter<? extends BlockEntity> parameter) {
        return new CopyComponentsLootFunction.Builder(new CopyComponentsLootFunction.BlockEntityComponentsSource(parameter));
    }

    static {
        for (LootContext.EntityReference entityReference : LootContext.EntityReference.values()) {
            SOURCES.put(entityReference.asString(), new CopyComponentsLootFunction.EntityComponentsSource(entityReference.getParameter()));
        }

        for (LootContext.BlockEntityReference blockEntityReference : LootContext.BlockEntityReference.values()) {
            SOURCES.put(blockEntityReference.asString(), new CopyComponentsLootFunction.BlockEntityComponentsSource(blockEntityReference.getParameter()));
        }

        for (LootContext.ItemStackReference itemStackReference : LootContext.ItemStackReference.values()) {
            SOURCES.put(itemStackReference.asString(), new CopyComponentsLootFunction.ItemStackComponentsSource(itemStackReference.getParameter()));
        }

        CODEC = RecordCodecBuilder.mapCodec(
            instance -> addConditionsField(instance)
                .and(
                    instance.group(
                        SOURCES.getCodec(Codec.STRING).fieldOf("source").forGetter(function -> function.source),
                        ComponentType.CODEC.listOf().optionalFieldOf("include").forGetter(function -> function.include),
                        ComponentType.CODEC.listOf().optionalFieldOf("exclude").forGetter(function -> function.exclude)
                    )
                )
                .apply(instance, CopyComponentsLootFunction::new)
        );
    }

    record BlockEntityComponentsSource(ContextParameter<? extends BlockEntity> contextParam)
        implements CopyComponentsLootFunction.ComponentsSource<BlockEntity> {
        public ComponentsAccess getComponents(BlockEntity blockEntity) {
            return blockEntity.createComponentMap();
        }
    }

    public static class Builder extends ConditionalLootFunction.Builder<CopyComponentsLootFunction.Builder> {
        private final CopyComponentsLootFunction.ComponentsSource<?> source;
        private Optional<ImmutableList.Builder<ComponentType<?>>> include = Optional.empty();
        private Optional<ImmutableList.Builder<ComponentType<?>>> exclude = Optional.empty();

        Builder(CopyComponentsLootFunction.ComponentsSource<?> source) {
            this.source = source;
        }

        public CopyComponentsLootFunction.Builder include(ComponentType<?> type) {
            if (this.include.isEmpty()) {
                this.include = Optional.of(ImmutableList.builder());
            }

            this.include.get().add(type);
            return this;
        }

        public CopyComponentsLootFunction.Builder exclude(ComponentType<?> type) {
            if (this.exclude.isEmpty()) {
                this.exclude = Optional.of(ImmutableList.builder());
            }

            this.exclude.get().add(type);
            return this;
        }

        protected CopyComponentsLootFunction.Builder getThisBuilder() {
            return this;
        }

        @Override
        public LootFunction build() {
            return new CopyComponentsLootFunction(
                this.getConditions(), this.source, this.include.map(ImmutableList.Builder::build), this.exclude.map(ImmutableList.Builder::build)
            );
        }
    }

    public interface ComponentsSource<T> {
        ContextParameter<? extends T> contextParam();

        ComponentsAccess getComponents(T value);

        @Nullable
        default ComponentsAccess getComponents(LootContext context) {
            T object = context.get((ContextParameter<T>)this.contextParam());
            return object != null ? this.getComponents(object) : null;
        }
    }

    record EntityComponentsSource(ContextParameter<? extends Entity> contextParam) implements CopyComponentsLootFunction.ComponentsSource<Entity> {
        public ComponentsAccess getComponents(Entity entity) {
            return entity;
        }
    }

    record ItemStackComponentsSource(ContextParameter<? extends ItemStack> contextParam) implements CopyComponentsLootFunction.ComponentsSource<ItemStack> {
        public ComponentsAccess getComponents(ItemStack itemStack) {
            return itemStack.getComponents();
        }
    }
}

