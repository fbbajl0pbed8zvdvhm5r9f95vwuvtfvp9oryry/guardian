package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.Consumer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_9043935;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class ItemLootEntry extends C_9043935 {
    private final Item item;

    private ItemLootEntry(Item item, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.item = item;
    }

    @Override
    public void m_7840150(Consumer<ItemStack> consumer, LootContext lootContext) {
        consumer.accept(new ItemStack(this.item));
    }

    public static C_9043935.C_2530295<?> m_5494999(ItemLike itemLike) {
        return m_7705867((i, j, lootEntityPropertys, lootItemConditions) -> new ItemLootEntry(itemLike.asItem(), i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_1895971 extends C_9043935.C_6635697<ItemLootEntry> {
        public C_1895971() {
            super(new Identifier("item"), ItemLootEntry.class);
        }

        public void m_7975295(JsonObject jsonObject, ItemLootEntry itemLootEntry, JsonSerializationContext jsonSerializationContext) {
            super.m_7975295(jsonObject, itemLootEntry, jsonSerializationContext);
            Identifier identifier = Registry.ITEM.getKey(itemLootEntry.item);
            if (identifier == null) {
                throw new IllegalArgumentException("Can't serialize unknown item " + itemLootEntry.item);
            }

            jsonObject.addProperty("name", identifier.toString());
        }

        protected ItemLootEntry m_3918793(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        ) {
            Item item = JsonUtils.getItem(jsonObject, "name");
            return new ItemLootEntry(item, i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}

