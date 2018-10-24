package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SetDamageFunction extends LootItemFunction {
    private static final Logger LOGGER = LogManager.getLogger();
    private final RandomNumberBounds damage;

    private SetDamageFunction(LootEntityProperty[] lootEntityPropertys, RandomNumberBounds randomNumberBounds) {
        super(lootEntityPropertys);
        this.damage = randomNumberBounds;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isDamageable()) {
            float f = 1.0F - this.damage.getFloat(lootContext.getRandom());
            itemStack.setDamage(MathHelper.floor(f * itemStack.getMaxDamage()));
        } else {
            LOGGER.warn("Couldn't set damage of loot item {}", itemStack);
        }

        return itemStack;
    }

    public static LootItemFunction.C_0997128<?> m_7415380(RandomNumberBounds randomNumberBounds) {
        return m_8166050(lootEntityPropertys -> new SetDamageFunction(lootEntityPropertys, randomNumberBounds));
    }

    public static class Serializer extends LootItemFunction.C_2184782<SetDamageFunction> {
        protected Serializer() {
            super(new Identifier("set_damage"), SetDamageFunction.class);
        }

        public void m_6694184(JsonObject jsonObject, SetDamageFunction setDamageFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, setDamageFunction, jsonSerializationContext);
            jsonObject.add("damage", jsonSerializationContext.serialize(setDamageFunction.damage));
        }

        public SetDamageFunction m_2226714(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            return new SetDamageFunction(lootEntityPropertys, JsonUtils.deserialize(jsonObject, "damage", jsonDeserializationContext, RandomNumberBounds.class));
        }
    }
}

