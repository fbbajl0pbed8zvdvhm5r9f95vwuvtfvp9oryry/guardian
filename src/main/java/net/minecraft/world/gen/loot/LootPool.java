package net.minecraft.world.gen.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import org.apache.commons.lang3.ArrayUtils;

public class LootPool {
    private final LootPoolEntry[] entryContainers;
    private final LootItemCondition[] conditions;
    private final RandomNumberBounds rools;

    public LootPool(LootPoolEntry[] lootPoolEntrys, LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds) {
        this.entryContainers = lootPoolEntrys;
        this.conditions = lootItemConditions;
        this.rools = randomNumberBounds;
    }

    protected int m_18382614(float f) {
        int i = 0;

        for (LootPoolEntry lootPoolEntry : this.entryContainers) {
            i += lootPoolEntry.getWeight(f);
        }

        return i;
    }

    protected ItemStack addRandomItem(Random random, float f, LootContext lootContext) {
        int i = random.nextInt(this.m_18382614(f));

        for (LootPoolEntry lootPoolEntry : this.entryContainers) {
            i -= lootPoolEntry.getWeight(f);
            if (i < 0) {
                return lootPoolEntry.addItems(random, lootContext);
            }
        }

        return null;
    }

    public void addRandomItems(Collection<ItemStack> collection, Random random, float f, LootContext lootContext) {
        if (LootItemConditions.test(this.conditions, random, lootContext)) {
            int i = this.rools.getInt(random);

            for (int j = 0; j < i; j++) {
                ItemStack itemStack = this.addRandomItem(random, f, lootContext);
                if (itemStack != null && itemStack.size >= 0) {
                    collection.add(itemStack);
                }
            }
        }
    }

    public static class Serializer implements JsonDeserializer<LootPool>, JsonSerializer<LootPool> {
        public LootPool deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot table");
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "items", jsonDeserializationContext, LootPoolEntry[].class);
            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "conditions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            RandomNumberBounds randomNumberBounds = JsonUtils.deserialize(jsonObject, "rolls", jsonDeserializationContext, RandomNumberBounds.class);
            return new LootPool(lootPoolEntrys, lootItemConditions, randomNumberBounds);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("items", jsonSerializationContext.serialize(lootPool.entryContainers));
            jsonObject.add("rolls", jsonSerializationContext.serialize(lootPool.rools));
            if (!ArrayUtils.isEmpty(lootPool.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            return jsonObject;
        }
    }
}

