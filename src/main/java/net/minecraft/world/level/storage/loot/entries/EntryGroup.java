package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class EntryGroup extends CompositeEntryBase {
    public static final Codec<EntryGroup> CODEC = createCodec(EntryGroup::new);

    EntryGroup(List<LootPoolEntryContainer> list, List<LootItemCondition> list2) {
        super(list, list2);
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.GROUP;
    }

    protected ComposableEntryContainer compose(List<? extends ComposableEntryContainer> list) {
        ComposableEntryContainer var10000;
        switch (list.size()) {
            case 0:
                var10000 = ALWAYS_TRUE;
                break;
            case 1:
                var10000 = (ComposableEntryContainer)list.get(0);
                break;
            case 2:
                ComposableEntryContainer composableEntryContainer = (ComposableEntryContainer)list.get(0);
                ComposableEntryContainer composableEntryContainer2 = (ComposableEntryContainer)list.get(1);
                var10000 = (lootContext, consumer) -> {
                    composableEntryContainer.expand(lootContext, consumer);
                    composableEntryContainer2.expand(lootContext, consumer);
                    return true;
                };
                break;
            default:
                var10000 = (lootContext, consumer) -> {
                    Iterator var3 = list.iterator();

                    while(var3.hasNext()) {
                        ComposableEntryContainer composableEntryContainer = (ComposableEntryContainer)var3.next();
                        composableEntryContainer.expand(lootContext, consumer);
                    }

                    return true;
                };
        }

        return var10000;
    }

    public static Builder list(LootPoolEntryContainer.Builder<?>... builders) {
        return new Builder(builders);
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

        public Builder append(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add((Object)builder.build());
            return this;
        }

        public LootPoolEntryContainer build() {
            return new EntryGroup(this.entries.build(), this.getConditions());
        }
    }
}

