package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;

public abstract class LootPoolEntryContainer implements ComposableEntryContainer {
    protected final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositeCondition;

    protected LootPoolEntryContainer(List<LootItemCondition> list) {
        this.conditions = list;
        this.compositeCondition = LootItemConditions.andConditions(list);
    }

    protected static <T extends LootPoolEntryContainer> Products.P1<RecordCodecBuilder.Mu<T>, List<LootItemCondition>> commonFields(RecordCodecBuilder.Instance<T> instance) {
        return instance.group(ExtraCodecs.strictOptionalField(LootItemConditions.CODEC.listOf(), "conditions", List.of()).forGetter((lootPoolEntryContainer) -> {
            return lootPoolEntryContainer.conditions;
        }));
    }

    public void validate(ValidationContext validationContext) {
        for(int i = 0; i < this.conditions.size(); ++i) {
            ((LootItemCondition)this.conditions.get(i)).validate(validationContext.forChild(".condition[" + i + "]"));
        }

    }

    protected final boolean canRun(LootContext lootContext) {
        return this.compositeCondition.test(lootContext);
    }

    public abstract LootPoolEntryType getType();

    public abstract static class Builder<T extends Builder<T>> implements ConditionUserBuilder<T> {
        private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();

        protected abstract T getThis();

        public T when(LootItemCondition.Builder builder) {
            this.conditions.add((Object)builder.build());
            return this.getThis();
        }

        public final T unwrap() {
            return this.getThis();
        }

        protected List<LootItemCondition> getConditions() {
            return this.conditions.build();
        }

        public AlternativesEntry.Builder otherwise(Builder<?> builder) {
            return new AlternativesEntry.Builder(new Builder[]{this, builder});
        }

        public EntryGroup.Builder append(Builder<?> builder) {
            return new EntryGroup.Builder(new Builder[]{this, builder});
        }

        public SequentialEntry.Builder then(Builder<?> builder) {
            return new SequentialEntry.Builder(new Builder[]{this, builder});
        }

        public abstract LootPoolEntryContainer build();
    }
}

