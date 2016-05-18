package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class LootingEnchantFunction extends LootItemFunction {
    private final RandomNumberBounds count;
    private final int limit;

    public LootingEnchantFunction(LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds, int i) {
        super(lootItemConditions);
        this.count = randomNumberBounds;
        this.limit = i;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        Entity entity = lootContext.getKiller();
        if (entity instanceof LivingEntity) {
            int i = EnchantmentHelper.getLootingLevel((LivingEntity)entity);
            if (i == 0) {
                return itemStack;
            }

            float f = i * this.count.getFloat(random);
            itemStack.size = itemStack.size + Math.round(f);
            if (this.limit != 0 && itemStack.size > this.limit) {
                itemStack.size = this.limit;
            }
        }

        return itemStack;
    }

    public static class Serializer extends LootItemFunction.Serializer<LootingEnchantFunction> {
        protected Serializer() {
            super(new Identifier("looting_enchant"), LootingEnchantFunction.class);
        }

        public void serialize(JsonObject jsonObject, LootingEnchantFunction lootingEnchantFunction, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("count", jsonSerializationContext.serialize(lootingEnchantFunction.count));
            if (lootingEnchantFunction.limit > 0) {
                jsonObject.add("limit", jsonSerializationContext.serialize(lootingEnchantFunction.limit));
            }
        }

        public LootingEnchantFunction deserialize(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions
        ) {
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "limit", 0);
            return new LootingEnchantFunction(
                lootItemConditions, JsonUtils.deserialize(jsonObject, "count", jsonDeserializationContext, RandomNumberBounds.class), i
            );
        }
    }
}

