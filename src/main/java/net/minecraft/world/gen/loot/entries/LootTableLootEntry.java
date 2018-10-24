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
import net.minecraft.unmapped.C_1059317;
import net.minecraft.unmapped.C_9043935;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class LootTableLootEntry extends C_9043935 {
    private final Identifier id;

    private LootTableLootEntry(Identifier identifier, int i, int j, LootEntityProperty[] lootEntityPropertys, LootItemCondition[] lootItemConditions) {
        super(i, j, lootEntityPropertys, lootItemConditions);
        this.id = identifier;
    }

    @Override
    public void m_7840150(Consumer<ItemStack> consumer, LootContext lootContext) {
        LootTable lootTable = lootContext.getLootTables().get(this.id);
        lootTable.getRandomItems(lootContext, consumer);
    }

    @Override
    public void m_3932842(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        if (set.contains(this.id)) {
            c_1059317.m_8785516("Table " + this.id + " is recursively called");
        } else {
            super.m_3932842(c_1059317, function, set, lootContextParameterSet);
            LootTable lootTable = function.apply(this.id);
            if (lootTable == null) {
                c_1059317.m_8785516("Unknown loot table called " + this.id);
            } else {
                Set<Identifier> set2 = ImmutableSet.<Identifier>builder().addAll(set).add(this.id).build();
                lootTable.m_3291328(c_1059317.m_8655495("->{" + this.id + "}"), function, set2, lootContextParameterSet);
            }
        }
    }

    public static C_9043935.C_2530295<?> m_8411805(Identifier identifier) {
        return m_7705867((i, j, lootEntityPropertys, lootItemConditions) -> new LootTableLootEntry(identifier, i, j, lootEntityPropertys, lootItemConditions));
    }

    public static class C_3955296 extends C_9043935.C_6635697<LootTableLootEntry> {
        public C_3955296() {
            super(new Identifier("loot_table"), LootTableLootEntry.class);
        }

        public void m_2031059(JsonObject jsonObject, LootTableLootEntry lootTableLootEntry, JsonSerializationContext jsonSerializationContext) {
            super.m_7975295(jsonObject, lootTableLootEntry, jsonSerializationContext);
            jsonObject.addProperty("name", lootTableLootEntry.id.toString());
        }

        protected LootTableLootEntry m_3918793(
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

