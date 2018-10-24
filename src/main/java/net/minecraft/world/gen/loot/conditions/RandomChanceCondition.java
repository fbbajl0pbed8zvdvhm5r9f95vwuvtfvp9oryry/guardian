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

    public static LootEntityProperty.C_4630898 m_7878467(float f) {
        return () -> new RandomChanceCondition(f);
    }

    public static class Serializer extends LootEntityProperty.C_8711434<RandomChanceCondition> {
        protected Serializer() {
            super(new Identifier("random_chance"), RandomChanceCondition.class);
        }

        public void m_7088413(JsonObject jsonObject, RandomChanceCondition randomChanceCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("chance", randomChanceCondition.chance);
        }

        public RandomChanceCondition m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new RandomChanceCondition(JsonUtils.getFloat(jsonObject, "chance"));
        }
    }
}

