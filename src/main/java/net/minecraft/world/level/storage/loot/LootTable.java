package net.minecraft.world.level.storage.loot;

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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LootTable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LootTable EMPTY;
    public static final LootContextParamSet DEFAULT_PARAM_SET;
    private final LootContextParamSet paramSet;
    private final LootPool[] pools;
    private final LootItemFunction[] functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

    private LootTable(LootContextParamSet lootContextParamSet, LootPool[] lootPools, LootItemFunction[] lootItemFunctions) {
        this.paramSet = lootContextParamSet;
        this.pools = lootPools;
        this.functions = lootItemFunctions;
        this.compositeFunction = LootItemFunctions.compose(lootItemFunctions);
    }

    public static Consumer<ItemStack> createStackSplitter(Consumer<ItemStack> consumer) {
        return (itemStack) -> {
            if (itemStack.getCount() < itemStack.getMaxStackSize()) {
                consumer.accept(itemStack);
            } else {
                int i = itemStack.getCount();

                while(i > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setCount(Math.min(itemStack.getMaxStackSize(), i));
                    i -= itemStack2.getCount();
                    consumer.accept(itemStack2);
                }
            }

        };
    }

    public void getRandomItemsRaw(LootContext lootContext, Consumer<ItemStack> consumer) {
        if (lootContext.addVisitedTable(this)) {
            Consumer<ItemStack> consumer2 = LootItemFunction.decorate(this.compositeFunction, consumer, lootContext);
            LootPool[] var4 = this.pools;
            int var5 = var4.length;

            for(int var6 = 0; var6 < var5; ++var6) {
                LootPool lootPool = var4[var6];
                lootPool.addRandomItems(consumer2, lootContext);
            }

            lootContext.removeVisitedTable(this);
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
        }

    }

    public void getRandomItems(LootContext lootContext, Consumer<ItemStack> consumer) {
        this.getRandomItemsRaw(lootContext, createStackSplitter(consumer));
    }

    public List<ItemStack> getRandomItems(LootContext lootContext) {
        List<ItemStack> list = Lists.newArrayList();
        this.getRandomItems(lootContext, list::add);
        return list;
    }

    public LootContextParamSet getParamSet() {
        return this.paramSet;
    }

    public void validate(LootTableProblemCollector lootTableProblemCollector, Function<ResourceLocation, LootTable> function, Set<ResourceLocation> set, LootContextParamSet lootContextParamSet) {
        int j;
        for(j = 0; j < this.pools.length; ++j) {
            this.pools[j].validate(lootTableProblemCollector.forChild(".pools[" + j + "]"), function, set, lootContextParamSet);
        }

        for(j = 0; j < this.functions.length; ++j) {
            this.functions[j].validate(lootTableProblemCollector.forChild(".functions[" + j + "]"), function, set, lootContextParamSet);
        }

    }

    public void fill(Container container, LootContext lootContext) {
        List<ItemStack> list = this.getRandomItems(lootContext);
        Random random = lootContext.getRandom();
        List<Integer> list2 = this.getAvailableSlots(container, random);
        this.shuffleAndSplitItems(list, list2.size(), random);
        Iterator var6 = list.iterator();

        while(var6.hasNext()) {
            ItemStack itemStack = (ItemStack)var6.next();
            if (list2.isEmpty()) {
                LOGGER.warn("Tried to over-fill a container");
                return;
            }

            if (itemStack.isEmpty()) {
                container.setItem((Integer)list2.remove(list2.size() - 1), ItemStack.EMPTY);
            } else {
                container.setItem((Integer)list2.remove(list2.size() - 1), itemStack);
            }
        }

    }

    private void shuffleAndSplitItems(List<ItemStack> list, int i, Random random) {
        List<ItemStack> list2 = Lists.newArrayList();
        Iterator<ItemStack> iterator = list.iterator();

        while(iterator.hasNext()) {
            ItemStack itemStack = (ItemStack)iterator.next();
            if (itemStack.isEmpty()) {
                iterator.remove();
            } else if (itemStack.getCount() > 1) {
                list2.add(itemStack);
                iterator.remove();
            }
        }

        while(i - list.size() - list2.size() > 0 && !list2.isEmpty()) {
            ItemStack itemStack2 = (ItemStack)list2.remove(Mth.nextInt(random, 0, list2.size() - 1));
            int j = Mth.nextInt(random, 1, itemStack2.getCount() / 2);
            ItemStack itemStack3 = itemStack2.split(j);
            if (itemStack2.getCount() > 1 && random.nextBoolean()) {
                list2.add(itemStack2);
            } else {
                list.add(itemStack2);
            }

            if (itemStack3.getCount() > 1 && random.nextBoolean()) {
                list2.add(itemStack3);
            } else {
                list.add(itemStack3);
            }
        }

        list.addAll(list2);
        Collections.shuffle(list, random);
    }

    private List<Integer> getAvailableSlots(Container container, Random random) {
        List<Integer> list = Lists.newArrayList();

        for(int i = 0; i < container.getContainerSize(); ++i) {
            if (container.getItem(i).isEmpty()) {
                list.add(i);
            }
        }

        Collections.shuffle(list, random);
        return list;
    }

    public static Builder lootTable() {
        return new Builder();
    }

    static {
        EMPTY = new LootTable(LootContextParamSets.EMPTY, new LootPool[0], new LootItemFunction[0]);
        DEFAULT_PARAM_SET = LootContextParamSets.ALL_PARAMS;
    }

    public static class Serializer implements JsonDeserializer<LootTable>, JsonSerializer<LootTable> {
        public LootTable deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "loot table");
            LootPool[] lootPools = (LootPool[])GsonHelper.getAsObject(jsonObject, "pools", new LootPool[0], jsonDeserializationContext, LootPool[].class);
            LootContextParamSet lootContextParamSet = null;
            if (jsonObject.has("type")) {
                String string = GsonHelper.getAsString(jsonObject, "type");
                lootContextParamSet = LootContextParamSets.get(new ResourceLocation(string));
            }

            LootItemFunction[] lootItemFunctions = (LootItemFunction[])GsonHelper.getAsObject(jsonObject, "functions", new LootItemFunction[0], jsonDeserializationContext, LootItemFunction[].class);
            return new LootTable(lootContextParamSet != null ? lootContextParamSet : LootContextParamSets.ALL_PARAMS, lootPools, lootItemFunctions);
        }

        public JsonElement serialize(LootTable lootTable, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (lootTable.paramSet != LootTable.DEFAULT_PARAM_SET) {
                ResourceLocation resourceLocation = LootContextParamSets.getKey(lootTable.paramSet);
                if (resourceLocation != null) {
                    jsonObject.addProperty("type", resourceLocation.toString());
                } else {
                    LootTable.LOGGER.warn("Failed to find id for param set " + lootTable.paramSet);
                }
            }

            if (lootTable.pools.length > 0) {
                jsonObject.add("pools", jsonSerializationContext.serialize(lootTable.pools));
            }

            if (!ArrayUtils.isEmpty((Object[])lootTable.functions)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootTable.functions));
            }

            return jsonObject;
        }
    }

    public static class Builder implements FunctionUserBuilder<Builder> {
        private final List<LootPool> pools = Lists.newArrayList();
        private final List<LootItemFunction> functions = Lists.newArrayList();
        private LootContextParamSet paramSet;

        public Builder() {
            this.paramSet = LootTable.DEFAULT_PARAM_SET;
        }

        public Builder withPool(LootPool.Builder builder) {
            this.pools.add(builder.build());
            return this;
        }

        public Builder setParamSet(LootContextParamSet lootContextParamSet) {
            this.paramSet = lootContextParamSet;
            return this;
        }

        public Builder apply(LootItemFunction.Builder builder) {
            this.functions.add(builder.build());
            return this;
        }

        public Builder unwrap() {
            return this;
        }

        public LootTable build() {
            return new LootTable(this.paramSet, (LootPool[])this.pools.toArray(new LootPool[0]), (LootItemFunction[])this.functions.toArray(new LootItemFunction[0]));
        }
    }
}

