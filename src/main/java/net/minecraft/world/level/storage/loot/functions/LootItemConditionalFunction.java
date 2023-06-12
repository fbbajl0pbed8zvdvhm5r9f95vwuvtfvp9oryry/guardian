package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import org.apache.commons.lang3.ArrayUtils;

/**
 * A LootItemFunction that only modifies the stacks if a list of {@linkplain LootItemCondition predicates} passes.
 */
public abstract class LootItemConditionalFunction implements LootItemFunction {
    protected final LootItemCondition[] predicates;
    private final Predicate<LootContext> compositePredicates;

    protected LootItemConditionalFunction(LootItemCondition[] predicates) {
        this.predicates = predicates;
        this.compositePredicates = LootItemConditions.andConditions(predicates);
    }

    public final ItemStack apply(ItemStack stack, LootContext context) {
        return this.compositePredicates.test(context) ? this.run(stack, context) : stack;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    protected abstract ItemStack run(ItemStack stack, LootContext context);

    /**
     * Validate that this object is used correctly according to the given ValidationContext.
     */
    @Override
    public void validate(ValidationContext context) {
        LootItemFunction.super.validate(context);

        for (int i = 0; i < this.predicates.length; i++) {
            this.predicates[i].validate(context.forChild(".conditions[" + i + "]"));
        }
    }

    protected static LootItemConditionalFunction.Builder<?> simpleBuilder(Function<LootItemCondition[], LootItemFunction> constructor) {
        return new LootItemConditionalFunction.DummyBuilder(constructor);
    }

    public abstract static class Builder<T extends LootItemConditionalFunction.Builder<T>> implements LootItemFunction.Builder, ConditionUserBuilder<T> {
        private final List<LootItemCondition> conditions = Lists.newArrayList();

        public T when(LootItemCondition.Builder builder) {
            this.conditions.add(builder.build());
            return this.getThis();
        }

        public final T unwrap() {
            return this.getThis();
        }

        protected abstract T getThis();

        protected LootItemCondition[] getConditions() {
            return this.conditions.toArray(new LootItemCondition[0]);
        }
    }

    static final class DummyBuilder extends LootItemConditionalFunction.Builder<LootItemConditionalFunction.DummyBuilder> {
        private final Function<LootItemCondition[], LootItemFunction> constructor;

        public DummyBuilder(Function<LootItemCondition[], LootItemFunction> constructor) {
            this.constructor = constructor;
        }

        protected LootItemConditionalFunction.DummyBuilder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return this.constructor.apply(this.getConditions());
        }
    }

    public abstract static class Serializer<T extends LootItemConditionalFunction> implements net.minecraft.world.level.storage.loot.Serializer<T> {
        /**
         * Serialize the {@link LootItemConditionalFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, T lootItemConditionalFunction, JsonSerializationContext serializationContext) {
            if (!ArrayUtils.isEmpty(lootItemConditionalFunction.predicates)) {
                json.add("conditions", serializationContext.serialize(lootItemConditionalFunction.predicates));
            }
        }

        /**
         * Deserialize a value by reading it from the JsonObject.
         */
        public final T deserialize(JsonObject json, JsonDeserializationContext serializationContext) {
            LootItemCondition[] lootItemConditions = GsonHelper.getAsObject(
                json, "conditions", new LootItemCondition[0], serializationContext, LootItemCondition[].class
            );
            return this.deserialize(json, serializationContext, lootItemConditions);
        }

        public abstract T deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions);
    }
}

