package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.apache.commons.lang3.ArrayUtils;

/**
 * Base class for loot pool entry containers. This class just stores a list of conditions that are checked before the entry generates loot.
 */
public abstract class LootPoolEntryContainer implements ComposableEntryContainer {
    /**
     * Conditions for the loot entry to be applied.
     */
    protected final LootItemCondition[] conditions;
    private final Predicate<LootContext> compositeCondition;

    protected LootPoolEntryContainer(LootItemCondition[] conditions) {
        this.conditions = conditions;
        this.compositeCondition = LootItemConditions.andConditions(conditions);
    }

    public void validate(ValidationContext validationContext) {
        for (int i = 0; i < this.conditions.length; i++) {
            this.conditions[i].validate(validationContext.forChild(".condition[" + i + "]"));
        }
    }

    protected final boolean canRun(LootContext lootContext) {
        return this.compositeCondition.test(lootContext);
    }

    public abstract LootPoolEntryType getType();

    public abstract static class Builder<T extends LootPoolEntryContainer.Builder<T>> implements ConditionUserBuilder<T> {
        private final List<LootItemCondition> conditions = Lists.newArrayList();

        protected abstract T getThis();

        public T when(LootItemCondition.Builder conditionBuilder) {
            this.conditions.add(conditionBuilder.build());
            return this.getThis();
        }

        public final T unwrap() {
            return this.getThis();
        }

        protected LootItemCondition[] getConditions() {
            return this.conditions.toArray(new LootItemCondition[0]);
        }

        public AlternativesEntry.Builder otherwise(LootPoolEntryContainer.Builder<?> childBuilder) {
            return new AlternativesEntry.Builder(this, childBuilder);
        }

        public EntryGroup.Builder append(LootPoolEntryContainer.Builder<?> childBuilder) {
            return new EntryGroup.Builder(this, childBuilder);
        }

        public SequentialEntry.Builder then(LootPoolEntryContainer.Builder<?> childBuilder) {
            return new SequentialEntry.Builder(this, childBuilder);
        }

        public abstract LootPoolEntryContainer build();
    }

    public abstract static class Serializer<T extends LootPoolEntryContainer> implements net.minecraft.world.level.storage.loot.Serializer<T> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public final void serialize(JsonObject json, T value, JsonSerializationContext serializationContext) {
            if (!ArrayUtils.isEmpty(value.conditions)) {
                json.add("conditions", serializationContext.serialize(value.conditions));
            }

            this.serializeCustom(json, value, serializationContext);
        }

        /**
         * Deserialize a value by reading it from the JsonObject.
         */
        public final T deserialize(JsonObject json, JsonDeserializationContext serializationContext) {
            LootItemCondition[] lootItemConditions = GsonHelper.getAsObject(
                json, "conditions", new LootItemCondition[0], serializationContext, LootItemCondition[].class
            );
            return this.deserializeCustom(json, serializationContext, lootItemConditions);
        }

        public abstract void serializeCustom(JsonObject object, T context, JsonSerializationContext conditions);

        public abstract T deserializeCustom(JsonObject object, JsonDeserializationContext context, LootItemCondition[] conditions);
    }
}

