package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import java.util.List;

public class AnyOfCondition extends CompositeLootItemCondition {
    public static final Codec<AnyOfCondition> CODEC = createCodec(AnyOfCondition::new);

    AnyOfCondition(List<LootItemCondition> list) {
        super(list, LootItemConditions.orConditions(list));
    }

    public LootItemConditionType getType() {
        return LootItemConditions.ANY_OF;
    }

    public static Builder anyOf(LootItemCondition.Builder... builders) {
        return new Builder(builders);
    }

    public static class Builder extends CompositeLootItemCondition.Builder {
        public Builder(LootItemCondition.Builder... builders) {
            super(builders);
        }

        public Builder or(LootItemCondition.Builder builder) {
            this.addTerm(builder);
            return this;
        }

        protected LootItemCondition create(List<LootItemCondition> list) {
            return new AnyOfCondition(list);
        }
    }
}

