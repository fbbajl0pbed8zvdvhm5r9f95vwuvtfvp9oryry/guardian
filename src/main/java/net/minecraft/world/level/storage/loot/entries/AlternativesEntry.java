package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class AlternativesEntry extends CompositeEntryBase {
    public static final Codec<AlternativesEntry> CODEC = createCodec(AlternativesEntry::new);

    AlternativesEntry(List<LootPoolEntryContainer> list, List<LootItemCondition> list2) {
        super(list, list2);
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.ALTERNATIVES;
    }

    protected ComposableEntryContainer compose(List<? extends ComposableEntryContainer> list) {
        ComposableEntryContainer var10000;
        switch (list.size()) {
            case 0:
                var10000 = ALWAYS_FALSE;
                break;
            case 1:
                var10000 = (ComposableEntryContainer)list.get(0);
                break;
            case 2:
                var10000 = ((ComposableEntryContainer)list.get(0)).or((ComposableEntryContainer)list.get(1));
                break;
            default:
                var10000 = (lootContext, consumer) -> {
                    Iterator var3 = list.iterator();

                    ComposableEntryContainer composableEntryContainer;
                    do {
                        if (!var3.hasNext()) {
                            return false;
                        }

                        composableEntryContainer = (ComposableEntryContainer)var3.next();
                    } while(!composableEntryContainer.expand(lootContext, consumer));

                    return true;
                };
        }

        return var10000;
    }

    public void validate(ValidationContext validationContext) {
        super.validate(validationContext);

        for(int i = 0; i < this.children.size() - 1; ++i) {
            if (((LootPoolEntryContainer)this.children.get(i)).conditions.isEmpty()) {
                validationContext.reportProblem("Unreachable entry!");
            }
        }

    }

    public static Builder alternatives(LootPoolEntryContainer.Builder<?>... builders) {
        return new Builder(builders);
    }

    public static <E> Builder alternatives(Collection<E> collection, Function<E, LootPoolEntryContainer.Builder<?>> function) {
        Stream var10002 = collection.stream();
        Objects.requireNonNull(function);
        return new Builder((LootPoolEntryContainer.Builder[])var10002.map(function::apply).toArray((i) -> {
            return new LootPoolEntryContainer.Builder[i];
        }));
    }

    public static class Builder extends LootPoolEntryContainer.Builder<Builder> {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();

        public Builder(LootPoolEntryContainer.Builder<?>... builders) {
            LootPoolEntryContainer.Builder[] var2 = builders;
            int var3 = builders.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                LootPoolEntryContainer.Builder<?> builder = var2[var4];
                this.entries.add((Object)builder.build());
            }

        }

        protected Builder getThis() {
            return this;
        }

        public Builder otherwise(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add((Object)builder.build());
            return this;
        }

        public LootPoolEntryContainer build() {
            return new AlternativesEntry(this.entries.build(), this.getConditions());
        }
    }
}

