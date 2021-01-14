package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.RandomIntGenerator;
import net.minecraft.world.level.storage.loot.RandomIntGenerators;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the stack's count based on a {@link NumberProvider}, optionally adding to any existing count.
 */
public class SetItemCountFunction extends LootItemConditionalFunction {
    private final RandomIntGenerator value;

    private SetItemCountFunction(LootItemCondition[] lootItemConditions, RandomIntGenerator randomIntGenerator) {
        super(lootItemConditions);
        this.value = randomIntGenerator;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_COUNT;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        stack.setCount(this.value.getInt(context.getRandom()));
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setCount(RandomIntGenerator randomIntGenerator) {
        return simpleBuilder(lootItemConditions -> new SetItemCountFunction(lootItemConditions, randomIntGenerator));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetItemCountFunction> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetItemCountFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            json.add("count", RandomIntGenerators.serialize(value.value, serializationContext));
        }

        public SetItemCountFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            RandomIntGenerator randomIntGenerator = RandomIntGenerators.deserialize(object.get("count"), deserializationContext);
            return new SetItemCountFunction(conditions, randomIntGenerator);
        }
    }
}

