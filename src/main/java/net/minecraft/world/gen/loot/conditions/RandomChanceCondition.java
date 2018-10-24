package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class RandomChanceCondition implements LootEntityProperty {
    private final float chance;

    private RandomChanceCondition(float f) {
        this.chance = f;
    }

    public boolean test(LootContext lootContext) {
        return lootContext.getRandom().nextFloat() < this.chance;
    }

    public static LootEntityProperty.C_99902508 m_73861721(float f) {
        return () -> new RandomChanceCondition(f);
    }

    public static class Serializer extends LootEntityProperty.C_76358819<RandomChanceCondition> {
        protected Serializer() {
            super(new Identifier("random_chance"), RandomChanceCondition.class);
        }

        public void m_05073551(JsonObject jsonObject, RandomChanceCondition randomChanceCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("chance", randomChanceCondition.chance);
        }

        public RandomChanceCondition m_60389314(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new RandomChanceCondition(JsonUtils.getFloat(jsonObject, "chance"));
        }
    }
}

