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
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_53726905;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunctions;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LootTable EMPTY = new LootTable(C_70034155.f_70667810, new LootPool[0], new LootItemCondition[0]);
    public static final LootContextParameterSet f_18030993 = C_70034155.f_72543012;
    private final LootContextParameterSet f_43990023;
    private final LootPool[] pools;
    private final LootItemCondition[] f_19072609;
    private final BiFunction<ItemStack, LootContext, ItemStack> f_66910449;

    private LootTable(LootContextParameterSet lootContextParameterSet, LootPool[] lootPools, LootItemCondition[] lootItemConditions) {
        this.f_43990023 = lootContextParameterSet;
        this.pools = lootPools;
        this.f_19072609 = lootItemConditions;
        this.f_66910449 = LootItemFunctions.m_56479855(lootItemConditions);
    }

    public static Consumer<ItemStack> m_37674349(Consumer<ItemStack> consumer) {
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
            Consumer<ItemStack> consumer2 = LootItemCondition.m_85963548(this.f_66910449, consumer, lootContext);

            for (LootPool lootPool : this.pools) {
                lootPool.addRandomItems(consumer2, lootContext);
            }

            lootContext.removeVisitedLootTable(this);
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
        }
    }

    public void m_97532956(LootContext lootContext, Consumer<ItemStack> consumer) {
        this.getRandomItems(lootContext, m_37674349(consumer));
    }

    public List<ItemStack> m_91464349(LootContext lootContext) {
        List<ItemStack> list = Lists.newArrayList();
        this.m_97532956(lootContext, list::add);
        return list;
    }

    public LootContextParameterSet m_83782031() {
        return this.f_43990023;
    }

    public void m_77994323(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        for (int i = 0; i < this.pools.length; i++) {
            this.pools[i].m_02278512(c_16997094.m_45572165(".pools[" + i + "]"), function, set, lootContextParameterSet);
        }

        for (int j = 0; j < this.f_19072609.length; j++) {
            this.f_19072609[j].m_97027421(c_16997094.m_45572165(".functions[" + j + "]"), function, set, lootContextParameterSet);
        }
    }

    public void fill(Inventory inventory, LootContext lootContext) {
        List<ItemStack> list = this.m_91464349(lootContext);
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

    public static LootTable.C_96647086 m_10529673() {
        return new LootTable.C_96647086();
    }

    public static class C_96647086 implements C_53726905<LootTable.C_96647086> {
        private final List<LootPool> f_39767636 = Lists.newArrayList();
        private final List<LootItemCondition> f_78264587 = Lists.newArrayList();
        private LootContextParameterSet f_47166593 = LootTable.f_18030993;

        public LootTable.C_96647086 m_97892346(LootPool.C_54232789 c_54232789) {
            this.f_39767636.add(c_54232789.m_02279211());
            return this;
        }

        public LootTable.C_96647086 m_88411316(LootContextParameterSet lootContextParameterSet) {
            this.f_47166593 = lootContextParameterSet;
            return this;
        }

        public LootTable.C_96647086 m_34194307(LootItemCondition.C_08154023 c_08154023) {
            this.f_78264587.add(c_08154023.m_85566975());
            return this;
        }

        public LootTable.C_96647086 m_69410835() {
            return this;
        }

        public LootTable m_74891066() {
            return new LootTable(this.f_47166593, this.f_39767636.toArray(new LootPool[0]), this.f_78264587.toArray(new LootItemCondition[0]));
        }
    }

    public static class Serializer implements JsonDeserializer<LootTable>, JsonSerializer<LootTable> {
        public LootTable deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "loot table");
            LootPool[] lootPools = JsonUtils.deserializeOrDefault(jsonObject, "pools", new LootPool[0], jsonDeserializationContext, LootPool[].class);
            LootContextParameterSet lootContextParameterSet = null;
            if (jsonObject.has("type")) {
                String string = JsonUtils.getString(jsonObject, "type");
                lootContextParameterSet = C_70034155.m_90853955(new Identifier(string));
            }

            LootItemCondition[] lootItemConditions = JsonUtils.deserializeOrDefault(
                jsonObject, "functions", new LootItemCondition[0], jsonDeserializationContext, LootItemCondition[].class
            );
            return new LootTable(lootContextParameterSet != null ? lootContextParameterSet : C_70034155.f_72543012, lootPools, lootItemConditions);
        }

        public JsonElement serialize(LootTable lootTable, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (lootTable.f_43990023 != LootTable.f_18030993) {
                Identifier identifier = C_70034155.m_20842723(lootTable.f_43990023);
                if (identifier != null) {
                    jsonObject.addProperty("type", identifier.toString());
                } else {
                    LootTable.LOGGER.warn("Failed to find id for param set " + lootTable.f_43990023);
                }
            }

            if (lootTable.pools.length > 0) {
                jsonObject.add("pools", jsonSerializationContext.serialize(lootTable.pools));
            }

            if (!ArrayUtils.isEmpty(lootTable.f_19072609)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootTable.f_19072609));
            }

            return jsonObject;
        }
    }
}

