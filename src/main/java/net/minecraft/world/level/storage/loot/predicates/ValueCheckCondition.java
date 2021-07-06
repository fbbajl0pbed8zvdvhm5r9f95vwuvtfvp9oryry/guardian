package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * LootItemCondition that checks if a number provided by a {@link NumberProvider} is within an {@link IntRange}.
 */
public class ValueCheckCondition implements LootItemCondition {
    final NumberProvider provider;
    final IntRange range;

    ValueCheckCondition(NumberProvider numberProvider, IntRange range) {
        this.provider = numberProvider;
        this.range = range;
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.VALUE_CHECK;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Sets.union(this.provider.getReferencedContextParams(), this.range.getReferencedContextParams());
    }

    public boolean test(LootContext lootContext) {
        return this.range.test(lootContext, this.provider.getInt(lootContext));
    }

    public static LootItemCondition.Builder hasValue(NumberProvider numberProvider, IntRange intRange) {
        return () -> new ValueCheckCondition(numberProvider, intRange);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<ValueCheckCondition> {
        public void serialize(JsonObject jsonObject, ValueCheckCondition valueCheckCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("value", jsonSerializationContext.serialize(valueCheckCondition.provider));
            jsonObject.add("range", jsonSerializationContext.serialize(valueCheckCondition.range));
        }

        public ValueCheckCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            NumberProvider numberProvider = GsonHelper.getAsObject(jsonObject, "value", jsonDeserializationContext, NumberProvider.class);
            IntRange intRange = GsonHelper.getAsObject(jsonObject, "range", jsonDeserializationContext, IntRange.class);
            return new ValueCheckCondition(numberProvider, intRange);
        }
    }
}

