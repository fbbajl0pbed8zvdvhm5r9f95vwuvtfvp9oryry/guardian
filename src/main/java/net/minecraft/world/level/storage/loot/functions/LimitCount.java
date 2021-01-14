package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.IntLimiter;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * A LootItemFunction that limits the stack's count to fall within a given {@link IntRange}.
 */
public class LimitCount extends LootItemConditionalFunction {
    private final IntLimiter limiter;

    private LimitCount(LootItemCondition[] lootItemConditions, IntLimiter intLimiter) {
        super(lootItemConditions);
        this.limiter = intLimiter;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.LIMIT_COUNT;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        int i = this.limiter.applyAsInt(stack.getCount());
        stack.setCount(i);
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> limitCount(IntLimiter intLimiter) {
        return simpleBuilder(lootItemConditions -> new LimitCount(lootItemConditions, intLimiter));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<LimitCount> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, LimitCount value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            json.add("limit", serializationContext.serialize(value.limiter));
        }

        public LimitCount deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            IntLimiter intLimiter = GsonHelper.getAsObject(object, "limit", deserializationContext, IntLimiter.class);
            return new LimitCount(conditions, intLimiter);
        }
    }
}

