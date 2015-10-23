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
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LootTable EMPTY = new LootTable(new LootPool[0]);
    private final LootPool[] pools;

    public LootTable(LootPool[] lootPools) {
        this.pools = lootPools;
    }

    public Collection<ItemStack> getRandomItems(Random random, float f, LootContext lootContext) {
        List<ItemStack> list = Lists.newArrayList();
        if (lootContext.addVisitedLootTable(this)) {
            for (LootPool lootPool : this.pools) {
                lootPool.addRandomItems(list, random, f, lootContext);
            }

            lootContext.removeVisitedLootTable(this);
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
        }

        return list;
    }

    public void fill(Inventory inventory, Random random, float f, LootContext lootContext) {
        for (ItemStack itemStack : this.getRandomItems(random, f, lootContext)) {
            if (itemStack == null) {
                inventory.setItem(random.nextInt(inventory.getSize()), null);
            } else if (itemStack.getMaxSize() >= itemStack.size) {
                inventory.setItem(random.nextInt(inventory.getSize()), itemStack);
            } else {
                int i = itemStack.size;

                while (i > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.size = Math.min(itemStack.getMaxSize(), i);
                    i -= itemStack2.size;
                    inventory.setItem(random.nextInt(inventory.getSize()), itemStack2);
                }
            }
        }
    }

    public static class Serializer implements JsonDeserializer<LootTable>, JsonSerializer<LootTable> {
        public LootTable deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot table");
            LootPool[] lootPools = JsonUtils.deserializeOrDefault(jsonObject, "pools", new LootPool[0], jsonDeserializationContext, LootPool[].class);
            return new LootTable(lootPools);
        }

        public JsonElement serialize(LootTable lootTable, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("pools", jsonSerializationContext.serialize(lootTable.pools));
            return jsonObject;
        }
    }
}

