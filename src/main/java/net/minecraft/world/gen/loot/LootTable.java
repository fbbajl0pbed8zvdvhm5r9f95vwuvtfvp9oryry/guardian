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
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LootTable EMPTY = new LootTable(new LootPool[0]);
    private final LootPool[] pools;

    public LootTable(LootPool[] lootPools) {
        this.pools = lootPools;
    }

    public List<ItemStack> getRandomItems(Random random, float f, LootContext lootContext) {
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
        List<ItemStack> list = this.getRandomItems(random, f, lootContext);
        List<Integer> list2 = this.getSlotCount(inventory, random);
        this.shuffleItems(list, list2.size(), random);

        for (ItemStack itemStack : list) {
            if (list2.isEmpty()) {
                LOGGER.warn("Tried to over-fill a container");
                return;
            }

            if (itemStack == null) {
                inventory.setItem(list2.remove(list2.size() - 1), null);
            } else {
                inventory.setItem(list2.remove(list2.size() - 1), itemStack);
            }
        }
    }

    private void shuffleItems(List<ItemStack> list, int i, Random random) {
        List<ItemStack> list2 = Lists.newArrayList();
        Iterator<ItemStack> iterator = list.iterator();

        while (iterator.hasNext()) {
            ItemStack itemStack = iterator.next();
            if (itemStack.size <= 0) {
                iterator.remove();
            } else if (itemStack.size > 1) {
                list2.add(itemStack);
                iterator.remove();
            }
        }

        i -= list.size();

        while (i > 0 && list2.size() > 0) {
            ItemStack itemStack2 = list2.remove(MathHelper.nextInt(random, 0, list2.size() - 1));
            int j = MathHelper.nextInt(random, 1, itemStack2.size / 2);
            itemStack2.size -= j;
            ItemStack itemStack3 = itemStack2.copy();
            itemStack3.size = j;
            if (itemStack2.size > 1 && random.nextBoolean()) {
                list2.add(itemStack2);
            } else {
                list.add(itemStack2);
            }

            if (itemStack3.size > 1 && random.nextBoolean()) {
                list2.add(itemStack3);
            } else {
                list.add(itemStack3);
            }
        }

        list.addAll(list2);
        Collections.shuffle(list, random);
    }

    private List<Integer> getSlotCount(Inventory inventory, Random random) {
        List<Integer> list = Lists.newArrayList();

        for (int i = 0; i < inventory.getSize(); i++) {
            if (inventory.getItem(i) == null) {
                list.add(i);
            }
        }

        Collections.shuffle(list, random);
        return list;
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

