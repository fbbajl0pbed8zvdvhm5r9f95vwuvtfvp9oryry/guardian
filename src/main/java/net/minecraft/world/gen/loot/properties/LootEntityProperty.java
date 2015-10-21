package net.minecraft.world.gen.loot.properties;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

public interface LootEntityProperty {
    boolean matches(Random random, Entity entity);

    abstract class Serializer<T extends LootEntityProperty> {
        private final Identifier id;
        private final Class<T> type;

        protected Serializer(Identifier identifier, Class<T> class_) {
            this.id = identifier;
            this.type = class_;
        }

        public Identifier getId() {
            return this.id;
        }

        public Class<T> getType() {
            return this.type;
        }

        public abstract JsonElement serialize(T lootEntityProperty, JsonSerializationContext jsonSerializationContext);

        public abstract T deserialize(JsonElement jsonElement, JsonDeserializationContext jsonDeserializationContext);
    }
}

