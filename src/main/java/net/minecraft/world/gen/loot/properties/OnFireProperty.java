package net.minecraft.world.gen.loot.properties;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public class OnFireProperty implements LootEntityProperty {
    private final boolean onFire;

    public OnFireProperty(boolean bl) {
        this.onFire = bl;
    }

    @Override
    public boolean matches(Random random, Entity entity) {
        return entity.isOnFire() == this.onFire;
    }

    public static class Serializer extends LootEntityProperty.Serializer<OnFireProperty> {
        protected Serializer() {
            super(new Identifier("on_fire"), OnFireProperty.class);
        }

        public JsonElement serialize(OnFireProperty onFireProperty, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(onFireProperty.onFire);
        }

        public OnFireProperty deserialize(JsonElement jsonElement, JsonDeserializationContext jsonDeserializationContext) {
            return new OnFireProperty(JsonUtils.asBoolean(jsonElement, "on_fire"));
        }
    }
}

