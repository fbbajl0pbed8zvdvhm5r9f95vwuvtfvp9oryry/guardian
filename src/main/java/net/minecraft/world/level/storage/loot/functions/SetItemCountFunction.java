package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

/**
 * LootItemFunction that sets the stack's count based on a {@link NumberProvider}, optionally adding to any existing count.
 */
public class SetItemCountFunction extends LootItemConditionalFunction {
    final NumberProvider value;
    final boolean add;

    SetItemCountFunction(LootItemCondition[] conditions, NumberProvider countValue, boolean add) {
        super(conditions);
        this.value = countValue;
        this.add = add;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_COUNT;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.value.getReferencedContextParams();
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        int i = this.add ? stack.getCount() : 0;
        stack.setCount(Mth.clamp(i + this.value.getInt(context), 0, stack.getMaxStackSize()));
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setCount(NumberProvider countValue) {
        return simpleBuilder(conditions -> new SetItemCountFunction(conditions, countValue, false));
    }

    public static LootItemConditionalFunction.Builder<?> setCount(NumberProvider countValue, boolean add) {
        return simpleBuilder(conditions -> new SetItemCountFunction(conditions, countValue, add));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetItemCountFunction> {
        /**
         * Serialize the {@link SetItemCountFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetItemCountFunction setItemCountFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setItemCountFunction, serializationContext);
            json.add("count", serializationContext.serialize(setItemCountFunction.value));
            json.addProperty("add", setItemCountFunction.add);
        }

        public SetItemCountFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            NumberProvider numberProvider = GsonHelper.getAsObject(object, "count", deserializationContext, NumberProvider.class);
            boolean bl = GsonHelper.getAsBoolean(object, "add", false);
            return new SetItemCountFunction(conditions, numberProvider, bl);
        }
    }
}

