package net.minecraft.world.gen.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.function.Consumer;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_45632107;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class EmptyLootEntry extends C_45632107 {
    private EmptyLootEntry(int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
    }

    @Override
    public void m_68996349(Consumer<ItemStack> consumer, LootContext lootContext) {
    }

    public static C_45632107.C_52270626<?> m_57810768() {
        return m_74389053(EmptyLootEntry::new);
    }

    public static class C_75976483 extends C_45632107.C_63459144<EmptyLootEntry> {
        public C_75976483() {
            super(new Identifier("empty"), EmptyLootEntry.class);
        }

        protected EmptyLootEntry m_59605835(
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

