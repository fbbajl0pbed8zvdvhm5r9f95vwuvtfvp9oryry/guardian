package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.functions.LootItemFunction;

public class LootPoolEntry {
    private final Item f_0009997;
    private final LootItemFunction[] f_2648106;
    private final LootItemCondition[] f_5821887;
    private final int weight;
    private final float quality;

    public LootPoolEntry(Item item, int i, float f, LootItemFunction[] lootItemFunctions, LootItemCondition[] lootItemConditions) {
        this.f_0009997 = item;
        this.weight = i;
        this.quality = f;
        this.f_2648106 = lootItemFunctions;
        this.f_5821887 = lootItemConditions;
    }

    public LootPoolEntry(int i, float f) {
        this.f_0009997 = null;
        this.weight = i;
        this.quality = f;
        this.f_2648106 = null;
        this.f_5821887 = null;
    }

    public int getWeight(float f) {
        return MathHelper.floor(this.weight + this.weight * this.quality * f);
    }

    public ItemStack addItems(Random random, LootContext lootContext) {
        if (this.f_0009997 != null && this.f_2648106 != null) {
            if (!LootItemConditions.test(this.f_5821887, random, lootContext)) {
                return null;
            }

            ItemStack itemStack = new ItemStack(this.f_0009997);
            int i = 0;

            for (int j = this.f_2648106.length; i < j; i++) {
                LootItemFunction lootItemFunction = this.f_2648106[i];
                if (LootItemConditions.test(lootItemFunction.getConditions(), random, lootContext)) {
                    itemStack = lootItemFunction.run(itemStack, random, lootContext);
                }
            }

            return itemStack;
        } else {
            return null;
        }
    }

    public static class Serializer implements JsonDeserializer<LootPoolEntry>, JsonSerializer<LootPoolEntry> {
        public LootPoolEntry deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot item");
            int i = JsonUtils.getInteger(jsonObject, "weight");
            float f = JsonUtils.getFloatOrDefault(jsonObject, "luck_multiplier", 0.0F);
            if (jsonObject.has("item")) {
                Item item = JsonUtils.getItem(jsonObject, "item");
                LootItemFunction[] lootItemFunctions;
                if (jsonObject.has("functions")) {
                    lootItemFunctions = JsonUtils.deserialize(jsonObject, "functions", jsonDeserializationContext, LootItemFunction[].class);
                } else {
                    lootItemFunctions = new LootItemFunction[0];
                }

                LootItemCondition[] lootItemConditions;
                if (jsonObject.has("conditions")) {
                    lootItemConditions = JsonUtils.deserialize(jsonObject, "conditions", jsonDeserializationContext, LootItemCondition[].class);
                } else {
                    lootItemConditions = new LootItemCondition[0];
                }

                return new LootPoolEntry(item, i, f, lootItemFunctions, lootItemConditions);
            } else if (jsonObject.has("functions")) {
                throw new JsonParseException("Unexpected 'functions' for empty loot item");
            } else if (jsonObject.has("conditions")) {
                throw new JsonParseException("Unexpected 'conditions' for empty loot item");
            } else {
                return new LootPoolEntry(i, f);
            }
        }

        public JsonElement serialize(LootPoolEntry lootPoolEntry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (lootPoolEntry.f_0009997 != null) {
                Identifier identifier = Item.REGISTRY.getKey(lootPoolEntry.f_0009997);
                if (identifier == null) {
                    throw new IllegalArgumentException("Can't serialize unknown item " + lootPoolEntry.f_0009997);
                }

                jsonObject.addProperty("item", identifier.toString());
            }

            if (lootPoolEntry.f_2648106 != null && lootPoolEntry.f_2648106.length > 0) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootPoolEntry.f_2648106));
            }

            if (lootPoolEntry.f_5821887 != null && lootPoolEntry.f_5821887.length > 0) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPoolEntry.f_5821887));
            }

            jsonObject.addProperty("weight", lootPoolEntry.weight);
            jsonObject.addProperty("luck_multiplier", lootPoolEntry.quality);
            return jsonObject;
        }
    }
}

