package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;

public class RandomChanceCondition implements LootItemCondition {
    private final float chance;

    public RandomChanceCondition(float f) {
        this.chance = f;
    }

    @Override
    public boolean test(Random random, LootContext lootContext) {
        return random.nextFloat() < this.chance;
    }

    public static class Serializer extends LootItemCondition.Serializer<RandomChanceCondition> {
        protected Serializer() {
            super(new Identifier("random_chance"), RandomChanceCondition.class);
        }

        public void serialize(JsonObject jsonObject, RandomChanceCondition randomChanceCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("chance", randomChanceCondition.chance);
        }

        public RandomChanceCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new RandomChanceCondition(JsonUtils.getFloat(jsonObject, "chance"));
        }
    }
}

