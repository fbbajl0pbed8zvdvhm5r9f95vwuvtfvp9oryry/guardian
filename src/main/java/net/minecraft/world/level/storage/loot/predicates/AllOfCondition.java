package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import java.util.List;

public class AllOfCondition extends CompositeLootItemCondition {
    public static final Codec<AllOfCondition> CODEC = createCodec(AllOfCondition::new);
    public static final Codec<AllOfCondition> INLINE_CODEC = createInlineCodec(AllOfCondition::new);

    AllOfCondition(List<LootItemCondition> list) {
        super(list, LootItemConditions.andConditions(list));
    }

    public static AllOfCondition allOf(List<LootItemCondition> list) {
        return new AllOfCondition(List.copyOf(list));
    }

    public LootItemConditionType getType() {
        return LootItemConditions.ALL_OF;
    }

    public static Builder allOf(LootItemCondition.Builder... builders) {
        return new Builder(builders);
    }

    public static class Builder extends CompositeLootItemCondition.Builder {
        public Builder(LootItemCondition.Builder... builders) {
            super(builders);
        }

        public Builder and(LootItemCondition.Builder builder) {
            this.addTerm(builder);
            return this;
        }

        protected LootItemCondition create(List<LootItemCondition> list) {
            return new AllOfCondition(list);
        }
    }
}

