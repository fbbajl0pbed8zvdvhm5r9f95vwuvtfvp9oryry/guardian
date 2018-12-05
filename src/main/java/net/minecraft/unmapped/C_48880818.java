package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_48880818 extends LootItemFunction {
    private final List<LootPoolEntry> f_27736992;

    private C_48880818(LootEntityProperty[] lootEntityPropertys, List<LootPoolEntry> list) {
        super(lootEntityPropertys);
        this.f_27736992 = ImmutableList.copyOf(list);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }

        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();
        this.f_27736992
            .forEach(
                lootPoolEntry -> lootPoolEntry.m_25495678(
                    lootContext, c_55419898 -> c_55419898.m_45755635(LootTable.m_37674349(defaultedList::add), lootContext)
                )
            );
        NbtCompound nbtCompound = new NbtCompound();
        InventoryHelper.toNbt(nbtCompound, defaultedList);
        NbtCompound nbtCompound2 = itemStack.getOrCreateNbt();
        nbtCompound2.put("BlockEntityTag", nbtCompound.merge(nbtCompound2.getCompound("BlockEntityTag")));
        return itemStack;
    }

    @Override
    public void m_97027421(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        super.m_97027421(c_16997094, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_27736992.size(); i++) {
            this.f_27736992.get(i).m_45896906(c_16997094.m_45572165(".entry[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    public static C_48880818.C_65605711 m_68876525() {
        return new C_48880818.C_65605711();
    }

    public static class C_30989123 extends LootItemFunction.C_95443618<C_48880818> {
        protected C_30989123() {
            super(new Identifier("set_contents"), C_48880818.class);
        }

        public void m_52929147(JsonObject jsonObject, C_48880818 c_48880818, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_48880818, jsonSerializationContext);
            jsonObject.add("entries", jsonSerializationContext.serialize(c_48880818.f_27736992));
        }

        public C_48880818 m_86862982(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "entries", jsonDeserializationContext, LootPoolEntry[].class);
            return new C_48880818(lootEntityPropertys, Arrays.asList(lootPoolEntrys));
        }
    }

    public static class C_65605711 extends LootItemFunction.C_16118229<C_48880818.C_65605711> {
        private final List<LootPoolEntry> f_82475833 = Lists.newArrayList();

        protected C_48880818.C_65605711 m_77804366() {
            return this;
        }

        public C_48880818.C_65605711 m_61680471(LootPoolEntry.C_09689338<?> c_09689338) {
            this.f_82475833.add(c_09689338.m_28485357());
            return this;
        }

        @Override
        public LootItemCondition m_85566975() {
            return new C_48880818(this.m_16731334(), this.f_82475833);
        }
    }
}

