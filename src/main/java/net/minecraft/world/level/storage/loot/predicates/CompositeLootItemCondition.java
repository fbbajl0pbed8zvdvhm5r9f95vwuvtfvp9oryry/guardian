package net.minecraft.world.level.storage.loot.predicates;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;

public abstract class CompositeLootItemCondition implements LootItemCondition {
    final LootItemCondition[] terms;
    private final Predicate<LootContext> composedPredicate;

    protected CompositeLootItemCondition(LootItemCondition[] terms, Predicate<LootContext> composedPredicate) {
        this.terms = terms;
        this.composedPredicate = composedPredicate;
    }

    public final boolean test(LootContext context) {
        return this.composedPredicate.test(context);
    }

    /**
     * Validate that this object is used correctly according to the given ValidationContext.
     */
    @Override
    public void validate(ValidationContext context) {
        LootItemCondition.super.validate(context);

        for (int i = 0; i < this.terms.length; i++) {
            this.terms[i].validate(context.forChild(".term[" + i + "]"));
        }
    }

    public abstract static class Builder implements LootItemCondition.Builder {
        private final List<LootItemCondition> terms = new ArrayList<>();

        public Builder(LootItemCondition.Builder... conditions) {
            for (LootItemCondition.Builder builder : conditions) {
                this.terms.add(builder.build());
            }
        }

        public void addTerm(LootItemCondition.Builder condition) {
            this.terms.add(condition.build());
        }

        @Override
        public LootItemCondition build() {
            LootItemCondition[] lootItemConditions = this.terms.toArray(LootItemCondition[]::new);
            return this.create(lootItemConditions);
        }

        protected abstract LootItemCondition create(LootItemCondition[] conditions);
    }

    public abstract static class Serializer<T extends CompositeLootItemCondition> implements net.minecraft.world.level.storage.loot.Serializer<T> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, CompositeLootItemCondition value, JsonSerializationContext serializationContext) {
            json.add("terms", serializationContext.serialize(value.terms));
        }

        /**
         * Deserialize a value by reading it from the JsonObject.
         */
        public T deserialize(JsonObject json, JsonDeserializationContext serializationContext) {
            LootItemCondition[] lootItemConditions = GsonHelper.getAsObject(json, "terms", serializationContext, LootItemCondition[].class);
            return this.create(lootItemConditions);
        }

        protected abstract T create(LootItemCondition[] conditions);
    }
}

