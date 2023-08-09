package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SequentialEntry extends CompositeEntryBase {
    public static final Codec<SequentialEntry> CODEC = createCodec(SequentialEntry::new);

    SequentialEntry(List<LootPoolEntryContainer> list, List<LootItemCondition> list2) {
        super(list, list2);
    }

    public LootPoolEntryType getType() {
        return LootPoolEntries.SEQUENCE;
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
                var10000 = ((ComposableEntryContainer)list.get(0)).and((ComposableEntryContainer)list.get(1));
                break;
            default:
                var10000 = (lootContext, consumer) -> {
                    Iterator var3 = list.iterator();

                    ComposableEntryContainer composableEntryContainer;
                    do {
                        if (!var3.hasNext()) {
                            return true;
                        }

                        composableEntryContainer = (ComposableEntryContainer)var3.next();
                    } while(composableEntryContainer.expand(lootContext, consumer));

                    return false;
                };
        }

        return var10000;
    }

    public static Builder sequential(LootPoolEntryContainer.Builder<?>... builders) {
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

        public Builder then(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add((Object)builder.build());
            return this;
        }

        public LootPoolEntryContainer build() {
            return new SequentialEntry(this.entries.build(), this.getConditions());
        }
    }
}

