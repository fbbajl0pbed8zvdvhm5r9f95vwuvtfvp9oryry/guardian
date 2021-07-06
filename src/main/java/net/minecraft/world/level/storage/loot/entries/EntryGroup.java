package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * A composite loot pool entry container that expands all its children in order.
 * This container always succeeds.
 */
public class EntryGroup extends CompositeEntryBase {
    EntryGroup(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions) {
        super(lootPoolEntryContainers, lootItemConditions);
    }

    @Override
    public LootPoolEntryType getType() {
        return LootPoolEntries.GROUP;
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
                ComposableEntryContainer composableEntryContainer = entries[0];
                ComposableEntryContainer composableEntryContainer2 = entries[1];
                return (lootContext, consumer) -> {
                    composableEntryContainer.expand(lootContext, consumer);
                    composableEntryContainer2.expand(lootContext, consumer);
                    return true;
                };
            default:
                return (lootContext, consumer) -> {
                    for (ComposableEntryContainer composableEntryContainerx : entries) {
                        composableEntryContainerx.expand(lootContext, consumer);
                    }

                    return true;
                };
        }
    }

    public static EntryGroup.Builder list(LootPoolEntryContainer.Builder<?>... children) {
        return new EntryGroup.Builder(children);
    }

    public static class Builder extends LootPoolEntryContainer.Builder<EntryGroup.Builder> {
        private final List<LootPoolEntryContainer> entries = Lists.newArrayList();

        public Builder(LootPoolEntryContainer.Builder<?>... children) {
            for (LootPoolEntryContainer.Builder<?> builder : children) {
                this.entries.add(builder.build());
            }
        }

        protected EntryGroup.Builder getThis() {
            return this;
        }

        @Override
        public EntryGroup.Builder append(LootPoolEntryContainer.Builder<?> childBuilder) {
            this.entries.add(childBuilder.build());
            return this;
        }

        @Override
        public LootPoolEntryContainer build() {
            return new EntryGroup(this.entries.toArray(new LootPoolEntryContainer[0]), this.getConditions());
        }
    }
}

