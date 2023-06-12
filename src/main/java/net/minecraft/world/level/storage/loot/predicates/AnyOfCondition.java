package net.minecraft.world.level.storage.loot.predicates;

public class AnyOfCondition extends CompositeLootItemCondition {
    AnyOfCondition(LootItemCondition[] conditions) {
        super(conditions, LootItemConditions.orConditions(conditions));
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ANY_OF;
    }

    public static AnyOfCondition.Builder anyOf(LootItemCondition.Builder... conditions) {
        return new AnyOfCondition.Builder(conditions);
    }

    public static class Builder extends CompositeLootItemCondition.Builder {
        public Builder(LootItemCondition.Builder... builders) {
            super(builders);
        }

        @Override
        public AnyOfCondition.Builder or(LootItemCondition.Builder condition) {
            this.addTerm(condition);
            return this;
        }

        @Override
        protected LootItemCondition create(LootItemCondition[] conditions) {
            return new AnyOfCondition(conditions);
        }
    }

    public static class Serializer extends CompositeLootItemCondition.Serializer<AnyOfCondition> {
        protected AnyOfCondition create(LootItemCondition[] lootItemConditions) {
            return new AnyOfCondition(lootItemConditions);
        }
    }
}

