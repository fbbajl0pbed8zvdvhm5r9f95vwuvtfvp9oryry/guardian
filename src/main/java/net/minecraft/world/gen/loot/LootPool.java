package net.minecraft.world.gen.loot;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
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

    protected void addRandomItem(Collection<ItemStack> collection, Random random, float f, LootContext lootContext) {
        List<LootPoolEntry> list = Lists.newArrayList();
        int i = 0;

        for (LootPoolEntry lootPoolEntry : this.entryContainers) {
            if (LootItemConditions.test(lootPoolEntry.conditions, random, lootContext)) {
                list.add(lootPoolEntry);
                i += lootPoolEntry.getWeight(f);
            }
        }

        if (i != 0 && !list.isEmpty()) {
            int l = random.nextInt(i);

            for (LootPoolEntry lootPoolEntry2 : list) {
                l -= lootPoolEntry2.getWeight(f);
                if (l < 0) {
                    lootPoolEntry2.addItems(collection, random, lootContext);
                    return;
                }
            }
        }
    }

    public void addRandomItems(Collection<ItemStack> collection, Random random, float f, LootContext lootContext) {
        if (LootItemConditions.test(this.conditions, random, lootContext)) {
            int i = this.rools.getInt(random);

            for (int j = 0; j < i; j++) {
                this.addRandomItem(collection, random, f, lootContext);
            }
        }
    }

    public static class Serializer implements JsonDeserializer<LootPool>, JsonSerializer<LootPool> {
        public LootPool deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot pool");
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "entries", jsonDeserializationContext, LootPoolEntry[].class);
            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "conditions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            RandomNumberBounds randomNumberBounds = JsonUtils.deserialize(jsonObject, "rolls", jsonDeserializationContext, RandomNumberBounds.class);
            return new LootPool(lootPoolEntrys, lootItemConditions, randomNumberBounds);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entries", jsonSerializationContext.serialize(lootPool.entryContainers));
            jsonObject.add("rolls", jsonSerializationContext.serialize(lootPool.rools));
            if (!ArrayUtils.isEmpty(lootPool.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            return jsonObject;
        }
    }
}

