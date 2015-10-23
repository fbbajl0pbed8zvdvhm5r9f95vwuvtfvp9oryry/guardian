package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public abstract class LootPoolEntry {
    protected final int weight;
    protected final float quality;
    protected final LootItemCondition[] conditions;

    protected LootPoolEntry(int i, float f, LootItemCondition[] lootItemConditions) {
        this.weight = i;
        this.quality = f;
        this.conditions = lootItemConditions;
    }

    public int getWeight(float f) {
        return MathHelper.floor(this.weight + this.weight * this.quality * f);
    }

    public abstract void addItems(Collection<ItemStack> collection, Random random, LootContext lootContext);

    protected abstract void serialize(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext);

    public static class Serializer implements JsonDeserializer<LootPoolEntry>, JsonSerializer<LootPoolEntry> {
        public LootPoolEntry deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot item");
            String string = JsonUtils.getString(jsonObject, "type");
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "weight", 1);
            float f = JsonUtils.getFloatOrDefault(jsonObject, "luck_multiplier", 0.0F);
            LootItemCondition[] lootItemConditions;
            if (jsonObject.has("conditions")) {
                lootItemConditions = JsonUtils.deserialize(jsonObject, "conditions", jsonDeserializationContext, LootItemCondition[].class);
            } else {
                lootItemConditions = new LootItemCondition[0];
            }

            if (string.equals("item")) {
                return ItemLootEntry.deserialize(jsonObject, jsonDeserializationContext, i, f, lootItemConditions);
            } else if (string.equals("loot_table")) {
                return LootTableLootEntry.deserialize(jsonObject, jsonDeserializationContext, i, f, lootItemConditions);
            } else if (string.equals("empty")) {
                return EmptyLootEntry.deserialize(jsonObject, jsonDeserializationContext, i, f, lootItemConditions);
            } else {
                throw new JsonSyntaxException("Unknown loot entry type '" + string + "'");
            }
        }

        public JsonElement serialize(LootPoolEntry lootPoolEntry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("weight", lootPoolEntry.weight);
            jsonObject.addProperty("luck_multiplier", lootPoolEntry.quality);
            if (lootPoolEntry.conditions.length > 0) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPoolEntry.conditions));
            }

            if (lootPoolEntry instanceof ItemLootEntry) {
                jsonObject.addProperty("type", "item");
            } else if (lootPoolEntry instanceof LootTableLootEntry) {
                jsonObject.addProperty("type", "item");
            } else {
                if (!(lootPoolEntry instanceof EmptyLootEntry)) {
                    throw new IllegalArgumentException("Don't know how to serialize " + lootPoolEntry);
                }

                jsonObject.addProperty("type", "empty");
            }

            lootPoolEntry.serialize(jsonObject, jsonSerializationContext);
            return jsonObject;
        }
    }
}

