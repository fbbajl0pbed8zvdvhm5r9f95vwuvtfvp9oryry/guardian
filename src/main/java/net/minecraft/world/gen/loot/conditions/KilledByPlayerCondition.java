package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;

public class KilledByPlayerCondition implements LootItemCondition {
    private final boolean inverse;

    public KilledByPlayerCondition(boolean bl) {
        this.inverse = bl;
    }

    @Override
    public boolean test(Random random, LootContext lootContext) {
        boolean bl = lootContext.getKillerPlayer() != null;
        return bl == !this.inverse;
    }

    public static class Serializer extends LootItemCondition.Serializer<KilledByPlayerCondition> {
        protected Serializer() {
            super(new Identifier("killed_by_player"), KilledByPlayerCondition.class);
        }

        public void serialize(JsonObject jsonObject, KilledByPlayerCondition killedByPlayerCondition, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("inverse", killedByPlayerCondition.inverse);
        }

        public KilledByPlayerCondition deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            return new KilledByPlayerCondition(JsonUtils.getBooleanOrDefault(jsonObject, "inverse", false));
        }
    }
}

