package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.apache.commons.lang3.ArrayUtils;

public class AlternativesEntry extends CompositeEntryBase {
    AlternativesEntry(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions) {
        super(lootPoolEntryContainers, lootItemConditions);
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.ALTERNATIVES;
    }

    protected ComposableEntryContainer compose(ComposableEntryContainer[] composableEntryContainers) {
        switch (composableEntryContainers.length) {
            case 0:
                return ALWAYS_FALSE;
            case 1:
                return composableEntryContainers[0];
            case 2:
                return composableEntryContainers[0].or(composableEntryContainers[1]);
            default:
                return (lootContext, consumer) -> {
                    ComposableEntryContainer[] var3 = composableEntryContainers;
                    int var4 = composableEntryContainers.length;

                    for(int var5 = 0; var5 < var4; ++var5) {
                        ComposableEntryContainer composableEntryContainer = var3[var5];
                        if (composableEntryContainer.expand(lootContext, consumer)) {
                            return true;
                        }
                    }

                    return false;
                };
        }
    }

    public void validate(ValidationContext validationContext) {
        super.validate(validationContext);

        for(int i = 0; i < this.children.length - 1; ++i) {
            if (ArrayUtils.isEmpty((Object[])this.children[i].conditions)) {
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
        private final List<LootPoolEntryContainer> entries = Lists.newArrayList();

        public Builder(LootPoolEntryContainer.Builder<?>... builders) {
            LootPoolEntryContainer.Builder[] var2 = builders;
            int var3 = builders.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                LootPoolEntryContainer.Builder<?> builder = var2[var4];
                this.entries.add(builder.build());
            }

        }

        protected Builder getThis() {
            return this;
        }

        public Builder otherwise(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add(builder.build());
            return this;
        }

        public LootPoolEntryContainer build() {
            return new AlternativesEntry((LootPoolEntryContainer[])this.entries.toArray(new LootPoolEntryContainer[0]), this.getConditions());
        }
    }
}

