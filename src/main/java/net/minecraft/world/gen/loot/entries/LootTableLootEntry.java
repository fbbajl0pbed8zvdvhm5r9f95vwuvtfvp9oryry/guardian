package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Collection;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;

public class LootTableLootEntry extends LootPoolEntry {
    protected final Identifier id;

    public LootTableLootEntry(Identifier identifier, int i, float f, LootItemCondition[] lootItemConditions) {
        super(i, f, lootItemConditions);
        this.id = identifier;
    }

    @Override
    public void addItems(Collection<ItemStack> collection, Random random, LootContext lootContext) {
        LootTable lootTable = lootContext.getLootTables().get(this.id);
        Collection<ItemStack> collection2 = lootTable.getRandomItems(random, 0.0F, lootContext);
        collection.addAll(collection2);
    }

    @Override
    protected void serialize(JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
        jsonObject.addProperty("name", this.id.toString());
    }

    public static LootTableLootEntry deserialize(
        JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, int i, float f, LootItemCondition[] lootItemConditions
    ) {
        Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
        return new LootTableLootEntry(identifier, i, f, lootItemConditions);
    }
}

