package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Collection;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class EmptyLootEntry extends LootPoolEntry {
    public EmptyLootEntry(int i, float f, LootItemCondition[] lootItemConditions) {
        super(i, f, lootItemConditions);
    }

    @Override
    public void addItems(Collection<ItemStack> collection, Random random, LootContext lootContext) {
    }

    @Override
    protected void serialize(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
    }

    public static EmptyLootEntry deserialize(
        JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, int i, float f, LootItemCondition[] lootItemConditions
    ) {
        return new EmptyLootEntry(i, f, lootItemConditions);
    }
}

