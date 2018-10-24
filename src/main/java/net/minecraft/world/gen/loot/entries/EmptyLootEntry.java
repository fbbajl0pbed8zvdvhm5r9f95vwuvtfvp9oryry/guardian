package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.function.Consumer;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_9043935;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EmptyLootEntry extends C_9043935 {
    private EmptyLootEntry(int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
    }

    @Override
    public void m_7840150(Consumer<ItemStack> consumer, LootContext lootContext) {
    }

    public static C_9043935.C_2530295<?> m_2876807() {
        return m_7705867(EmptyLootEntry::new);
    }

    public static class C_2405053 extends C_9043935.C_6635697<EmptyLootEntry> {
        public C_2405053() {
            super(new Identifier("empty"), EmptyLootEntry.class);
        }

        protected EmptyLootEntry m_3918793(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        ) {
            return new EmptyLootEntry(i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}

