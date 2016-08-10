package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class SetCountFunction extends LootItemFunction {
    private final RandomNumberBounds count;

    public SetCountFunction(LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds) {
        super(lootItemConditions);
        this.count = randomNumberBounds;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        itemStack.setSize(this.count.getInt(random));
        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<SetCountFunction> {
        protected Serializer() {
            super(new Identifier("set_count"), SetCountFunction.class);
        }

        public void serialize(JsonObject jsonObject, SetCountFunction setCountFunction, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("count", jsonSerializationContext.serialize(setCountFunction.count));
        }

        public SetCountFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            return new SetCountFunction(lootItemConditions, JsonUtils.deserialize(jsonObject, "count", jsonDeserializationContext, RandomNumberBounds.class));
        }
    }
}

