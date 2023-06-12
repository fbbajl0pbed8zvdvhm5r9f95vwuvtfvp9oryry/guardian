package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetPotionFunction extends LootItemConditionalFunction {
    final Potion potion;

    SetPotionFunction(LootItemCondition[] conditions, Potion potion) {
        super(conditions);
        this.potion = potion;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_POTION;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        PotionUtils.setPotion(stack, this.potion);
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setPotion(Potion potion) {
        return simpleBuilder(conditions -> new SetPotionFunction(conditions, potion));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetPotionFunction> {
        /**
         * Serialize the {@link SetPotionFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetPotionFunction setPotionFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setPotionFunction, serializationContext);
            json.addProperty("id", BuiltInRegistries.POTION.getKey(setPotionFunction.potion).toString());
        }

        public SetPotionFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            String string = GsonHelper.getAsString(object, "id");
            Potion potion = BuiltInRegistries.POTION
                .getOptional(ResourceLocation.tryParse(string))
                .orElseThrow(() -> new JsonSyntaxException("Unknown potion '" + string + "'"));
            return new SetPotionFunction(conditions, potion);
        }
    }
}

