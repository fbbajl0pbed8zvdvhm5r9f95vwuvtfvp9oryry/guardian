package net.minecraft.world.gen.loot.entries;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16997094;
import net.minecraft.unmapped.C_45632107;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class LootTableLootEntry extends C_45632107 {
    private final Identifier id;

    private LootTableLootEntry(Identifier identifier, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.id = identifier;
    }

    @Override
    public void m_68996349(Consumer<ItemStack> consumer, LootContext lootContext) {
        LootTable lootTable = lootContext.getLootTables().get(this.id);
        lootTable.getRandomItems(lootContext, consumer);
    }

    @Override
    public void m_45896906(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        if (set.contains(this.id)) {
            c_16997094.m_42554070("Table " + this.id + " is recursively called");
        } else {
            super.m_45896906(c_16997094, function, set, lootContextParameterSet);
            LootTable lootTable = function.apply(this.id);
            if (lootTable == null) {
                c_16997094.m_42554070("Unknown loot table called " + this.id);
            } else {
                Set<Identifier> set2 = ImmutableSet.<Identifier>builder().addAll(set).add(this.id).build();
                lootTable.m_77994323(c_16997094.m_45572165("->{" + this.id + "}"), function, set2, lootContextParameterSet);
            }
        }
    }

    public static C_45632107.C_52270626<?> m_97448143(Identifier identifier) {
        return m_74389053((i, j, lootEntityPropertys, lootItemConditions) -> new LootTableLootEntry(identifier, i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_16678604 extends C_45632107.C_63459144<LootTableLootEntry> {
        public C_16678604() {
            super(new Identifier("loot_table"), LootTableLootEntry.class);
        }

        public void m_18098206(JsonObject jsonObject, LootTableLootEntry lootTableLootEntry, JsonSerializationContext jsonSerializationContext) {
            super.m_84310135(jsonObject, lootTableLootEntry, jsonSerializationContext);
            jsonObject.addProperty("name", lootTableLootEntry.id.toString());
        }

        protected LootTableLootEntry m_08869901(
            JsonObject jsonObject,
            JsonDeserializationContext jsonDeserializationContext,
            int i,
            int j,
            LootEntityProperty[] lootEntityPropertys,
            LootItemCondition[] lootItemConditions
        ) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
            return new LootTableLootEntry(identifier, i, j, lootEntityPropertys, lootItemConditions);
        }
    }
}

