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
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_1372895;
import net.minecraft.unmapped.C_8477337;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LootTable EMPTY = new LootTable(C_8477337.f_4739272, new LootPool[0], new LootItemCondition[0]);
    public static final LootContextParameterSet f_5810440 = C_8477337.f_0783576;
    private final LootContextParameterSet f_3499193;
    private final LootPool[] pools;
    private final LootItemCondition[] f_4809013;
    private final BiFunction<ItemStack, LootContext, ItemStack> f_8347001;

    private LootTable(LootContextParameterSet lootContextParameterSet, LootPool[] lootPools, LootItemCondition[] lootItemConditions) {
        this.f_3499193 = lootContextParameterSet;
        this.pools = lootPools;
        this.f_4809013 = lootItemConditions;
        this.f_8347001 = LootItemFunctions.m_7446558(lootItemConditions);
    }

    public static Consumer<ItemStack> m_5439937(Consumer<ItemStack> consumer) {
        return itemStack -> {
            if (!itemStack.isEmpty()) {
                if (itemStack.getSize() < itemStack.getMaxSize()) {
                    consumer.accept(itemStack);
                } else {
                    int i = itemStack.getSize();

                    while (i > 0) {
                        ItemStack itemStack2 = itemStack.copy();
                        itemStack2.setSize(Math.min(itemStack.getMaxSize(), i));
                        i -= itemStack2.getSize();
                        consumer.accept(itemStack2);
                    }
                }
            }
        };
    }

    public void getRandomItems(LootContext lootContext, Consumer<ItemStack> consumer) {
        if (lootContext.addVisitedLootTable(this)) {
            Consumer<ItemStack> consumer2 = LootItemCondition.m_4611274(this.f_8347001, consumer, lootContext);

            for (LootPool lootPool : this.pools) {
                lootPool.addRandomItems(consumer2, lootContext);
            }

            lootContext.removeVisitedLootTable(this);
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
        }
    }

    public void m_2847134(LootContext lootContext, Consumer<ItemStack> consumer) {
        this.getRandomItems(lootContext, m_5439937(consumer));
    }

    public List<ItemStack> m_1949459(LootContext lootContext) {
        List<ItemStack> list = Lists.newArrayList();
        this.m_2847134(lootContext, list::add);
        return list;
    }

    public LootContextParameterSet m_5153971() {
        return this.f_3499193;
    }

    public void m_3291328(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        for (int i = 0; i < this.pools.length; i++) {
            this.pools[i].m_7105003(c_1059317.m_8655495(".pools[" + i + "]"), function, set, lootContextParameterSet);
        }

        for (int j = 0; j < this.f_4809013.length; j++) {
            this.f_4809013[j].m_9901852(c_1059317.m_8655495(".functions[" + j + "]"), function, set, lootContextParameterSet);
        }
    }

    public void fill(Inventory inventory, LootContext lootContext) {
        List<ItemStack> list = this.m_1949459(lootContext);
        Random random = lootContext.getRandom();
        List<Integer> list2 = this.getSlotCount(inventory, random);
        this.shuffleItems(list, list2.size(), random);

        for (ItemStack itemStack : list) {
            if (list2.isEmpty()) {
                LOGGER.warn("Tried to over-fill a container");
                return;
            }

            if (itemStack.isEmpty()) {
                inventory.setItem(list2.remove(list2.size() - 1), ItemStack.EMPTY);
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
            if (itemStack.isEmpty()) {
                iterator.remove();
            } else if (itemStack.getSize() > 1) {
                list2.add(itemStack);
                iterator.remove();
            }
        }

        while (i - list.size() - list2.size() > 0 && !list2.isEmpty()) {
            ItemStack itemStack2 = list2.remove(MathHelper.nextInt(random, 0, list2.size() - 1));
            int j = MathHelper.nextInt(random, 1, itemStack2.getSize() / 2);
            ItemStack itemStack3 = itemStack2.split(j);
            if (itemStack2.getSize() > 1 && random.nextBoolean()) {
                list2.add(itemStack2);
            } else {
                list.add(itemStack2);
            }

            if (itemStack3.getSize() > 1 && random.nextBoolean()) {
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
            if (inventory.getItem(i).isEmpty()) {
                list.add(i);
            }
        }

        Collections.shuffle(list, random);
        return list;
    }

    public static LootTable.C_7790605 m_5881852() {
        return new LootTable.C_7790605();
    }

    public static class C_7790605 implements C_1372895<LootTable.C_7790605> {
        private final List<LootPool> f_2840462 = Lists.newArrayList();
        private final List<LootItemCondition> f_8069265 = Lists.newArrayList();
        private LootContextParameterSet f_0141199 = LootTable.f_5810440;

        public LootTable.C_7790605 m_0503544(LootPool.C_4154009 c_4154009) {
            this.f_2840462.add(c_4154009.m_8410020());
            return this;
        }

        public LootTable.C_7790605 m_5693964(LootContextParameterSet lootContextParameterSet) {
            this.f_0141199 = lootContextParameterSet;
            return this;
        }

        public LootTable.C_7790605 m_3536775(LootItemCondition.C_8596756 c_8596756) {
            this.f_8069265.add(c_8596756.m_4840689());
            return this;
        }

        public LootTable.C_7790605 m_8253250() {
            return this;
        }

        public LootTable m_7935385() {
            return new LootTable(this.f_0141199, this.f_2840462.toArray(new LootPool[0]), this.f_8069265.toArray(new LootItemCondition[0]));
        }
    }

    public static class Serializer implements JsonDeserializer<LootTable>, JsonSerializer<LootTable> {
        public LootTable deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot table");
            LootPool[] lootPools = JsonUtils.deserializeOrDefault(jsonObject, "pools", new LootPool[0], jsonDeserializationContext, LootPool[].class);
            LootContextParameterSet lootContextParameterSet = null;
            if (jsonObject.has("type")) {
                String string = JsonUtils.getString(jsonObject, "type");
                lootContextParameterSet = C_8477337.m_7489265(new Identifier(string));
            }

            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "functions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            return new LootTable(lootContextParameterSet != null ? lootContextParameterSet : C_8477337.f_0783576, lootPools, lootItemConditions);
        }

        public JsonElement serialize(LootTable lootTable, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (lootTable.f_3499193 != LootTable.f_5810440) {
                Identifier identifier = C_8477337.m_1331772(lootTable.f_3499193);
                if (identifier != null) {
                    jsonObject.addProperty("type", identifier.toString());
                } else {
                    LootTable.LOGGER.warn("Failed to find id for param set " + lootTable.f_3499193);
                }
            }

            if (lootTable.pools.length > 0) {
                jsonObject.add("pools", jsonSerializationContext.serialize(lootTable.pools));
            }

            if (!ArrayUtils.isEmpty(lootTable.f_4809013)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootTable.f_4809013));
            }

            return jsonObject;
        }
    }
}

