package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * A LootItemFunction that limits the stack's count to fall within a given {@link IntRange}.
 */
public class LimitCount extends LootItemConditionalFunction {
    final IntRange limiter;

    LimitCount(LootItemCondition[] conditions, IntRange countLimit) {
        super(conditions);
        this.limiter = countLimit;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.LIMIT_COUNT;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.limiter.getReferencedContextParams();
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        int i = this.limiter.clamp(context, stack.getCount());
        stack.setCount(i);
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> limitCount(IntRange countLimit) {
        return simpleBuilder(conditions -> new LimitCount(conditions, countLimit));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<LimitCount> {
        /**
         * Serialize the {@link LimitCount} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, LimitCount limitCount, JsonSerializationContext serializationContext) {
            super.serialize(json, limitCount, serializationContext);
            json.add("limit", serializationContext.serialize(limitCount.limiter));
        }

        public LimitCount deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            IntRange intRange = GsonHelper.getAsObject(object, "limit", deserializationContext, IntRange.class);
            return new LimitCount(conditions, intRange);
        }
    }
}

