package net.minecraft.world.level.storage.loot.entries;

import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SequentialEntry extends CompositeEntryBase {
    SequentialEntry(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions) {
        super(lootPoolEntryContainers, lootItemConditions);
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.SEQUENCE;
    }

    protected ComposableEntryContainer compose(ComposableEntryContainer[] composableEntryContainers) {
        switch (composableEntryContainers.length) {
            case 0:
                return ALWAYS_TRUE;
            case 1:
                return composableEntryContainers[0];
            case 2:
                return composableEntryContainers[0].and(composableEntryContainers[1]);
            default:
                return (lootContext, consumer) -> {
                    ComposableEntryContainer[] var3 = composableEntryContainers;
                    int var4 = composableEntryContainers.length;

                    for(int var5 = 0; var5 < var4; ++var5) {
                        ComposableEntryContainer composableEntryContainer = var3[var5];
                        if (!composableEntryContainer.expand(lootContext, consumer)) {
                            return false;
                        }
                    }

                    return true;
                };
        }
    }
}

