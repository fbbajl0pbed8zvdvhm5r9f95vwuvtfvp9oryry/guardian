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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SetDataFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RandomNumberBounds data;

    public SetDataFunction(LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds) {
        super(lootItemConditions);
        this.data = randomNumberBounds;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        if (itemStack.isDamageable()) {
            LOGGER.warn("Couldn't set data of loot item {}", new Object[]{itemStack});
        } else {
            itemStack.setDamage(this.data.getInt(random));
        }

        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<SetDataFunction> {
        protected Serializer() {
            super(new Identifier("set_data"), SetDataFunction.class);
        }

        public void serialize(JsonObject jsonObject, SetDataFunction setDataFunction, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("data", jsonSerializationContext.serialize(setDataFunction.data));
        }

        public SetDataFunction deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            return new SetDataFunction(lootItemConditions, JsonUtils.deserialize(jsonObject, "data", jsonDeserializationContext, RandomNumberBounds.class));
        }
    }
}

