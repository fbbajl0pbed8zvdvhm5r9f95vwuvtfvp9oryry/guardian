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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import org.apache.commons.lang3.ArrayUtils;

public class LootPool {
    private final LootPoolEntry[] entryContainers;
    private final LootItemCondition[] conditions;
    private final RandomNumberBounds rools;
    private final RandomNumberBounds bonusRolls;

    public LootPool(
        LootPoolEntry[] lootPoolEntrys, LootItemCondition[] lootItemConditions, RandomNumberBounds randomNumberBounds, RandomNumberBounds randomNumberBounds2
    ) {
        this.entryContainers = lootPoolEntrys;
        this.conditions = lootItemConditions;
        this.rools = randomNumberBounds;
        this.bonusRolls = randomNumberBounds2;
    }

    protected void addRandomItem(Collection<ItemStack> collection, Random random, LootContext lootContext) {
        List<LootPoolEntry> list = Lists.newArrayList();
        int i = 0;

        for (LootPoolEntry lootPoolEntry : this.entryContainers) {
            if (LootItemConditions.test(lootPoolEntry.conditions, random, lootContext)) {
                int l = lootPoolEntry.getWeight(lootContext.getLuck());
                if (l > 0) {
                    list.add(lootPoolEntry);
                    i += l;
                }
            }
        }

        if (i != 0 && !list.isEmpty()) {
            int m = random.nextInt(i);

            for (LootPoolEntry lootPoolEntry2 : list) {
                m -= lootPoolEntry2.getWeight(lootContext.getLuck());
                if (m < 0) {
                    lootPoolEntry2.addItems(collection, random, lootContext);
                    return;
                }
            }
        }
    }

    public void addRandomItems(Collection<ItemStack> collection, Random random, LootContext lootContext) {
        if (LootItemConditions.test(this.conditions, random, lootContext)) {
            int i = this.rools.getInt(random) + MathHelper.floor(this.bonusRolls.getFloat(random) * lootContext.getLuck());

            for (int j = 0; j < i; j++) {
                this.addRandomItem(collection, random, lootContext);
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
            RandomNumberBounds randomNumberBounds2 = JsonUtils.deserializeOrDefault(
                jsonObject, "bonus_rolls", new RandomNumberBounds(0.0F, 0.0F), jsonDeserializationContext, RandomNumberBounds.class
            );
            return new LootPool(lootPoolEntrys, lootItemConditions, randomNumberBounds, randomNumberBounds2);
        }

        public JsonElement serialize(LootPool lootPool, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entries", jsonSerializationContext.serialize(lootPool.entryContainers));
            jsonObject.add("rolls", jsonSerializationContext.serialize(lootPool.rools));
            if (lootPool.bonusRolls.getMin() != 0.0F && lootPool.bonusRolls.getMax() != 0.0F) {
                jsonObject.add("bonus_rolls", jsonSerializationContext.serialize(lootPool.bonusRolls));
            }

            if (!ArrayUtils.isEmpty(lootPool.conditions)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lootPool.conditions));
            }

            return jsonObject;
        }
    }
}

