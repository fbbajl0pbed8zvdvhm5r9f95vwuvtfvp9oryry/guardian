package net.minecraft.world.level.storage.loot.entries;

import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class EntryGroup extends CompositeEntryBase {
    EntryGroup(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions) {
        super(lootPoolEntryContainers, lootItemConditions);
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.GROUP;
    }

    protected ComposableEntryContainer compose(ComposableEntryContainer[] composableEntryContainers) {
        switch (composableEntryContainers.length) {
            case 0:
                return ALWAYS_TRUE;
            case 1:
                return composableEntryContainers[0];
            case 2:
                ComposableEntryContainer composableEntryContainer = composableEntryContainers[0];
                ComposableEntryContainer composableEntryContainer2 = composableEntryContainers[1];
                return (lootContext, consumer) -> {
                    composableEntryContainer.expand(lootContext, consumer);
                    composableEntryContainer2.expand(lootContext, consumer);
                    return true;
                };
            default:
                return (lootContext, consumer) -> {
                    ComposableEntryContainer[] var3 = composableEntryContainers;
                    int var4 = composableEntryContainers.length;

                    for(int var5 = 0; var5 < var4; ++var5) {
                        ComposableEntryContainer composableEntryContainer = var3[var5];
                        composableEntryContainer.expand(lootContext, consumer);
                    }

                    return true;
                };
        }
    }
}

