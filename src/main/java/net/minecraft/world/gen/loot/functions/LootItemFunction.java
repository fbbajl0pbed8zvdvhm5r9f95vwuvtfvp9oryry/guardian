package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public abstract class LootItemFunction {
    private final LootItemCondition[] conditions;

    protected LootItemFunction(LootItemCondition[] lootItemConditions) {
        this.conditions = lootItemConditions;
    }

    public abstract ItemStack run(ItemStack itemStack, Random random, LootContext lootContext);

    public LootItemCondition[] getConditions() {
        return this.conditions;
    }

    public abstract static class Serializer<T extends LootItemFunction> {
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

        public abstract void serialize(JsonObject jsonObject, T lootItemFunction, JsonSerializationContext jsonSerializationContext);

        public abstract T deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions);
    }
}

