package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Collection;
import java.util.Random;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.conditions.LootItemConditions;
import net.minecraft.world.gen.loot.functions.LootItemFunction;

public class ItemLootEntry extends LootPoolEntry {
    protected final Item item;
    protected final LootItemFunction[] functions;

    public ItemLootEntry(Item item, int i, float f, LootItemFunction[] lootItemFunctions, LootItemCondition[] lootItemConditions) {
        super(i, f, lootItemConditions);
        this.item = item;
        this.functions = lootItemFunctions;
    }

    @Override
    public void addItems(Collection<ItemStack> collection, Random random, LootContext lootContext) {
        ItemStack itemStack = new ItemStack(this.item);
        int i = 0;

        for (int j = this.functions.length; i < j; i++) {
            LootItemFunction lootItemFunction = this.functions[i];
            if (LootItemConditions.test(lootItemFunction.getConditions(), random, lootContext)) {
                itemStack = lootItemFunction.run(itemStack, random, lootContext);
            }
        }

        if (itemStack.size > 0) {
            if (itemStack.size < this.item.getMaxStackSize()) {
                collection.add(itemStack);
            } else {
                i = itemStack.size;

                while (i > 0) {
                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.size = Math.min(itemStack.getMaxSize(), i);
                    i -= itemStack2.size;
                    collection.add(itemStack2);
                }
            }
        }
    }

    @Override
    protected void serialize(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
        if (this.functions != null && this.functions.length > 0) {
            jsonObject.add("functions", jsonSerializationContext.serialize(this.functions));
        }

        Identifier identifier = Item.REGISTRY.getKey(this.item);
        if (identifier == null) {
            throw new IllegalArgumentException("Can't serialize unknown item " + this.item);
        }

        jsonObject.addProperty("name", identifier.toString());
    }

    public static ItemLootEntry deserialize(
        JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, int i, float f, LootItemCondition[] lootItemConditions
    ) {
        Item item = JsonUtils.getItem(jsonObject, "name");
        LootItemFunction[] lootItemFunctions;
        if (jsonObject.has("functions")) {
            lootItemFunctions = JsonUtils.deserialize(jsonObject, "functions", jsonDeserializationContext, LootItemFunction[].class);
        } else {
            lootItemFunctions = new LootItemFunction[0];
        }

        return new ItemLootEntry(item, i, f, lootItemFunctions, lootItemConditions);
    }
}

