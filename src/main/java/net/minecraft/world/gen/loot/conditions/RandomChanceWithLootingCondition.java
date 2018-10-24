package net.minecraft.world.gen.loot.conditions;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameter;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class RandomChanceWithLootingCondition implements LootEntityProperty {
    private final float chance;
    private final float lootingMultiplier;

    private RandomChanceWithLootingCondition(float f, float g) {
        this.chance = f;
        this.lootingMultiplier = g;
    }

    @Override
    public Set<LootContextParameter<?>> m_82123560() {
        return ImmutableSet.of(LootContextParameters.KILLER_ENTITY);
    }

    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.m_16290666(LootContextParameters.KILLER_ENTITY);
        int i = 0;
        if (entity instanceof LivingEntity) {
            i = EnchantmentHelper.getLootingLevel((LivingEntity)entity);
        }

        return lootContext.getRandom().nextFloat() < this.chance + i * this.lootingMultiplier;
    }

    public static LootEntityProperty.C_99902508 m_85487334(float f, float g) {
        return () -> new RandomChanceWithLootingCondition(f, g);
    }

    public static class Serializer extends LootEntityProperty.C_76358819<RandomChanceWithLootingCondition> {
        protected Serializer() {
            super(new Identifier("random_chance_with_looting"), RandomChanceWithLootingCondition.class);
        }

        public void m_77784663(
            JsonObject jsonObject, RandomChanceWithLootingCondition randomChanceWithLootingCondition, JsonSerializationContext jsonSerializationContext
        ) {
            jsonObject.addProperty("chance", randomChanceWithLootingCondition.chance);
            jsonObject.addProperty("looting_multiplier", randomChanceWithLootingCondition.lootingMultiplier);
        }

        public RandomChanceWithLootingCondition m_83515185(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new RandomChanceWithLootingCondition(JsonUtils.getFloat(jsonObject, "chance"), JsonUtils.getFloat(jsonObject, "looting_multiplier"));
        }
    }
}

