package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * A composite loot pool entry container that expands all its children in order until one of them fails.
 * This container succeeds if all children succeed.
 */
public class SequentialEntry extends CompositeEntryBase {
    SequentialEntry(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions) {
        super(lootPoolEntryContainers, lootItemConditions);
    }

    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.SEQUENCE;
    }

    /**
     * Compose the given children into one container.
     */
    @Override
    protected ComposableEntryContainer compose(ComposableEntryContainer[] entries) {
        switch (entries.length) {
            case 0:
                return ALWAYS_TRUE;
            case 1:
                return entries[0];
            case 2:
                return entries[0].and(entries[1]);
            default:
                return (lootContext, consumer) -> {
                    for (ComposableEntryContainer composableEntryContainer : entries) {
                        if (!composableEntryContainer.expand(lootContext, consumer)) {
                            return false;
                        }
                    }

                    return true;
                };
        }
    }

    public static SequentialEntry.Builder sequential(LootPoolEntryContainer.Builder<?>... children) {
        return new SequentialEntry.Builder(children);
    }

    public static class Builder extends LootPoolEntryContainer.Builder<SequentialEntry.Builder> {
        private final List<LootPoolEntryContainer> entries = Lists.newArrayList();

        public Builder(LootPoolEntryContainer.Builder<?>... children) {
            for (LootPoolEntryContainer.Builder<?> builder : children) {
                this.entries.add(builder.build());
            }
        }

        protected SequentialEntry.Builder getThis() {
            return this;
        }

        @Override
        public SequentialEntry.Builder then(LootPoolEntryContainer.Builder<?> childBuilder) {
            this.entries.add(childBuilder.build());
            return this;
        }

        @Override
        public LootPoolEntryContainer build() {
            return new SequentialEntry(this.entries.toArray(new LootPoolEntryContainer[0]), this.getConditions());
        }
    }
}

