package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SetDamageFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RandomNumberBounds damage;

    public SetDamageFunction(LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds) {
        super(lootItemConditions);
        this.damage = randomNumberBounds;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        if (itemStack.isDamageable()) {
            float f = 1.0F - this.damage.getFloat(random);
            itemStack.setDamage(MathHelper.floor(f * itemStack.getMaxDamage()));
        } else {
            LOGGER.warn("Couldn't set damage of loot item {}", new Object[]{itemStack});
        }

        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<SetDamageFunction> {
        protected Serializer() {
            super(new Identifier("set_damage"), SetDamageFunction.class);
        }

        public void serialize(JsonObject jsonObject, SetDamageFunction setDamageFunction, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("damage", jsonSerializationContext.serialize(setDamageFunction.damage));
        }

        public SetDamageFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            return new SetDamageFunction(lootItemConditions, JsonUtils.deserialize(jsonObject, "damage", jsonDeserializationContext, RandomNumberBounds.class));
        }
    }
}

