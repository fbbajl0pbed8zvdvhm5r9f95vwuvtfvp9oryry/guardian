package net.minecraft.world.level.storage.loot.predicates;

public class AllOfCondition extends CompositeLootItemCondition {
    AllOfCondition(LootItemCondition[] conditions) {
        super(conditions, LootItemConditions.andConditions(conditions));
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ALL_OF;
    }

    public static AllOfCondition.Builder allOf(LootItemCondition.Builder... conditions) {
        return new AllOfCondition.Builder(conditions);
    }

    public static class Builder extends CompositeLootItemCondition.Builder {
        public Builder(LootItemCondition.Builder... builders) {
            super(builders);
        }

        @Override
        public AllOfCondition.Builder and(LootItemCondition.Builder condition) {
            this.addTerm(condition);
            return this;
        }

        @Override
        protected LootItemCondition create(LootItemCondition[] conditions) {
            return new AllOfCondition(conditions);
        }
    }

    public static class Serializer extends CompositeLootItemCondition.Serializer<AllOfCondition> {
        protected AllOfCondition create(LootItemCondition[] lootItemConditions) {
            return new AllOfCondition(lootItemConditions);
        }
    }
}

