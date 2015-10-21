package net.minecraft.world.gen.loot.conditions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;

public interface LootItemCondition {
    boolean test(Random random, LootContext lootContext);

    abstract class Serializer<T extends LootItemCondition> {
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

        public abstract void serialize(JsonObject jsonObject, T lootItemCondition, JsonSerializationContext jsonSerializationContext);

        public abstract T deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext);
    }
}

