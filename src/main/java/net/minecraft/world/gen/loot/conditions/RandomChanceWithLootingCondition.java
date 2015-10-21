package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;

public class RandomChanceWithLootingCondition implements LootItemCondition {
    private final float chance;
    private final float lootingMultiplier;

    public RandomChanceWithLootingCondition(float f, float g) {
        this.chance = f;
        this.lootingMultiplier = g;
    }

    @Override
    public boolean test(Random random, LootContext lootContext) {
        int i = 0;
        if (lootContext.getKiller() instanceof LivingEntity) {
            i = EnchantmentHelper.getLootingLevel((LivingEntity)lootContext.getKiller());
        }

        return random.nextFloat() < this.chance + i * this.lootingMultiplier;
    }

    public static class Serializer extends LootItemCondition.Serializer<RandomChanceWithLootingCondition> {
        protected Serializer() {
            super(new Identifier("random_chance_with_looting"), RandomChanceWithLootingCondition.class);
        }

        public void serialize(
            JsonObject jsonObject, RandomChanceWithLootingCondition randomChanceWithLootingCondition, JsonSerializationContext jsonSerializationContext
        ) {
            jsonObject.addProperty("chance", randomChanceWithLootingCondition.chance);
            jsonObject.addProperty("looting_multiplier", randomChanceWithLootingCondition.lootingMultiplier);
        }

        public RandomChanceWithLootingCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new RandomChanceWithLootingCondition(JsonUtils.getFloat(jsonObject, "chance"), JsonUtils.getFloat(jsonObject, "looting_multiplier"));
        }
    }
}

