package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.RandomValueBounds;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * LootItemFunction that sets the stack's damage based on a {@link NumberProvider}, optionally adding to any existing damage.
 */
public class SetItemDamageFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RandomValueBounds damage;

    private SetItemDamageFunction(LootItemCondition[] lootItemConditions, RandomValueBounds randomValueBounds) {
        super(lootItemConditions);
        this.damage = randomValueBounds;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_DAMAGE;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isDamageableItem()) {
            float f = 1.0F - this.damage.getFloat(context.getRandom());
            stack.setDamageValue(Mth.floor(f * stack.getMaxDamage()));
        } else {
            LOGGER.warn("Couldn't set damage of loot item {}", stack);
        }

        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(RandomValueBounds randomValueBounds) {
        return simpleBuilder(lootItemConditions -> new SetItemDamageFunction(lootItemConditions, randomValueBounds));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetItemDamageFunction> {
        /**
         * Serialize the value by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetItemDamageFunction value, JsonSerializationContext serializationContext) {
            super.serialize(json, value, serializationContext);
            json.add("damage", serializationContext.serialize(value.damage));
        }

        public SetItemDamageFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            return new SetItemDamageFunction(conditions, GsonHelper.getAsObject(object, "damage", deserializationContext, RandomValueBounds.class));
        }
    }
}

