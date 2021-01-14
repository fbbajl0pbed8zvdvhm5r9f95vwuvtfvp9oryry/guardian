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
import java.util.function.BiFunction;
import java.util.function.Consumer;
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
    public static final LootTable EMPTY = new LootTable(LootContextParamSets.EMPTY, new LootPool[0], new LootItemFunction[0]);
    public static final LootContextParamSet DEFAULT_PARAM_SET = LootContextParamSets.ALL_PARAMS;
    private final LootContextParamSet paramSet;
    private final LootPool[] pools;
    private final LootItemFunction[] functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

    private LootTable(LootContextParamSet paramSet, LootPool[] pools, LootItemFunction[] functions) {
        this.paramSet = paramSet;
        this.pools = pools;
        this.functions = functions;
        this.compositeFunction = LootItemFunctions.compose(functions);
    }

    /**
     * Create a wrapped Consumer which will split stacks according to their maximum stack size before passing them on to the given stackConsumer.
     */
    public static Consumer<ItemStack> createStackSplitter(Consumer<ItemStack> stackConsumer) {
        return itemStack -> {
            if (itemStack.getCount() < itemStack.getMaxStackSize()) {
                stackConsumer.accept(itemStack);
            } else {
                int i = itemStack.getCount();

                while (i > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setCount(Math.min(itemStack.getMaxStackSize(), i));
                    i -= itemStack2.getCount();
                    stackConsumer.accept(itemStack2);
                }
            }
        };
    }

    /**
     * Generate items to the given Consumer, ignoring maximum stack size.
     */
    public void getRandomItemsRaw(LootContext context, Consumer<ItemStack> stacksOut) {
        if (context.addVisitedTable(this)) {
            Consumer<ItemStack> consumer = LootItemFunction.decorate(this.compositeFunction, stacksOut, context);

            for (LootPool lootPool : this.pools) {
                lootPool.addRandomItems(consumer, context);
            }

            context.removeVisitedTable(this);
        } else {
            LOGGER.warn("Detected infinite loop in loot tables");
        }
    }

    /**
     * Generate random items to the given Consumer, ensuring they do not exeed their maximum stack size.
     */
    public void getRandomItems(LootContext contextData, Consumer<ItemStack> stacksOut) {
        this.getRandomItemsRaw(contextData, createStackSplitter(stacksOut));
    }

    /**
     * Generate random items to a List.
     */
    public List<ItemStack> getRandomItems(LootContext context) {
        List<ItemStack> list = Lists.newArrayList();
        this.getRandomItems(context, list::add);
        return list;
    }

    /**
     * Get the parameter set for this LootTable.
     */
    public LootContextParamSet getParamSet() {
        return this.paramSet;
    }

    /**
     * Validate this LootTable using the given ValidationContext.
     */
    public void validate(ValidationContext validator) {
        for (int i = 0; i < this.pools.length; i++) {
            this.pools[i].validate(validator.forChild(".pools[" + i + "]"));
        }

        for (int j = 0; j < this.functions.length; j++) {
            this.functions[j].validate(validator.forChild(".functions[" + j + "]"));
        }
    }

    /**
     * Fill the given container with random items from this loot table.
     */
    public void fill(Container container, LootContext context) {
        List<ItemStack> list = this.getRandomItems(context);
        Random random = context.getRandom();
        List<Integer> list2 = this.getAvailableSlots(container, random);
        this.shuffleAndSplitItems(list, list2.size(), random);

        for (ItemStack itemStack : list) {
            if (list2.isEmpty()) {
                LOGGER.warn("Tried to over-fill a container");
                return;
            }

            if (itemStack.isEmpty()) {
                container.setItem(list2.remove(list2.size() - 1), ItemStack.EMPTY);
            } else {
                container.setItem(list2.remove(list2.size() - 1), itemStack);
            }
        }
    }

    /**
     * shuffles items by changing their order and splitting stacks
     */
    private void shuffleAndSplitItems(List<ItemStack> stacks, int emptySlotsCount, Random rand) {
        List<ItemStack> list = Lists.newArrayList();
        Iterator<ItemStack> iterator = stacks.iterator();

        while (iterator.hasNext()) {
            ItemStack itemStack = iterator.next();
            if (itemStack.isEmpty()) {
                iterator.remove();
            } else if (itemStack.getCount() > 1) {
                list.add(itemStack);
                iterator.remove();
            }
        }

        while (emptySlotsCount - stacks.size() - list.size() > 0 && !list.isEmpty()) {
            ItemStack itemStack2 = list.remove(Mth.nextInt(rand, 0, list.size() - 1));
            int i = Mth.nextInt(rand, 1, itemStack2.getCount() / 2);
            ItemStack itemStack3 = itemStack2.split(i);
            if (itemStack2.getCount() > 1 && rand.nextBoolean()) {
                list.add(itemStack2);
            } else {
                stacks.add(itemStack2);
            }

            if (itemStack3.getCount() > 1 && rand.nextBoolean()) {
                list.add(itemStack3);
            } else {
                stacks.add(itemStack3);
            }
        }

        stacks.addAll(list);
        Collections.shuffle(stacks, rand);
    }

    private List<Integer> getAvailableSlots(Container inventory, Random rand) {
        List<Integer> list = Lists.newArrayList();

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).isEmpty()) {
                list.add(i);
            }
        }

        Collections.shuffle(list, rand);
        return list;
    }

    public static LootTable.Builder lootTable() {
        return new LootTable.Builder();
    }

    public static class Builder implements FunctionUserBuilder<LootTable.Builder> {
        private final List<LootPool> pools = Lists.newArrayList();
        private final List<LootItemFunction> functions = Lists.newArrayList();
        private LootContextParamSet paramSet = LootTable.DEFAULT_PARAM_SET;

        public LootTable.Builder withPool(LootPool.Builder lootPool) {
            this.pools.add(lootPool.build());
            return this;
        }

        public LootTable.Builder setParamSet(LootContextParamSet parameterSet) {
            this.paramSet = parameterSet;
            return this;
        }

        public LootTable.Builder apply(LootItemFunction.Builder functionBuilder) {
            this.functions.add(functionBuilder.build());
            return this;
        }

        public LootTable.Builder unwrap() {
            return this;
        }

        public LootTable build() {
            return new LootTable(this.paramSet, this.pools.toArray(new LootPool[0]), this.functions.toArray(new LootItemFunction[0]));
        }
    }

    public static class Serializer implements JsonDeserializer<LootTable>, JsonSerializer<LootTable> {
        public LootTable deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "loot table");
            LootPool[] lootPools = GsonHelper.getAsObject(jsonObject, "pools", new LootPool[0], jsonDeserializationContext, LootPool[].class);
            LootContextParamSet lootContextParamSet = null;
            if (jsonObject.has("type")) {
                String string = GsonHelper.getAsString(jsonObject, "type");
                lootContextParamSet = LootContextParamSets.get(new ResourceLocation(string));
            }

            LootItemFunction[] lootItemFunctions = GsonHelper.getAsObject(
                jsonObject, "functions", new LootItemFunction[0], jsonDeserializationContext, LootItemFunction[].class
            );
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

            if (!ArrayUtils.isEmpty(lootTable.functions)) {
                jsonObject.add("functions", jsonSerializationContext.serialize(lootTable.functions));
            }

            return jsonObject;
        }
    }
}

