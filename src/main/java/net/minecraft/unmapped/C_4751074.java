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

public class C_4751074 extends LootItemFunction {
    private final List<LootPoolEntry> f_1565905;

    private C_4751074(LootEntityProperty[] lootEntityPropertys, List<LootPoolEntry> list) {
        super(lootEntityPropertys);
        this.f_1565905 = ImmutableList.copyOf(list);
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }

        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();
        this.f_1565905
            .forEach(lootPoolEntry -> lootPoolEntry.expand(lootContext, c_2686562 -> c_2686562.m_9680062(LootTable.m_5439937(defaultedList::add), lootContext)));
        NbtCompound nbtCompound = new NbtCompound();
        InventoryHelper.toNbt(nbtCompound, defaultedList);
        NbtCompound nbtCompound2 = itemStack.getOrCreateNbt();
        nbtCompound2.put("BlockEntityTag", nbtCompound.merge(nbtCompound2.getCompound("BlockEntityTag")));
        return itemStack;
    }

    @Override
    public void m_9901852(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        super.m_9901852(c_1059317, function, set, lootContextParameterSet);

        for (int i = 0; i < this.f_1565905.size(); i++) {
            this.f_1565905.get(i).m_3932842(c_1059317.m_8655495(".entry[" + i + "]"), function, set, lootContextParameterSet);
        }
    }

    public static C_4751074.C_7619500 m_3076380() {
        return new C_4751074.C_7619500();
    }

    public static class C_2921708 extends LootItemFunction.C_2184782<C_4751074> {
        protected C_2921708() {
            super(new Identifier("set_contents"), C_4751074.class);
        }

        public void m_6694184(JsonObject jsonObject, C_4751074 c_4751074, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_4751074, jsonSerializationContext);
            jsonObject.add("entries", jsonSerializationContext.serialize(c_4751074.f_1565905));
        }

        public C_4751074 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            LootPoolEntry[] lootPoolEntrys = JsonUtils.deserialize(jsonObject, "entries", jsonDeserializationContext, LootPoolEntry[].class);
            return new C_4751074(lootEntityPropertys, Arrays.asList(lootPoolEntrys));
        }
    }

    public static class C_7619500 extends LootItemFunction.C_0997128<C_4751074.C_7619500> {
        private final List<LootPoolEntry> f_6277877 = Lists.newArrayList();

        protected C_4751074.C_7619500 m_4423247() {
            return this;
        }

        public C_4751074.C_7619500 m_4597537(LootPoolEntry.C_6897528<?> c_6897528) {
            this.f_6277877.add(c_6897528.m_7349783());
            return this;
        }

        @Override
        public LootItemCondition m_4840689() {
            return new C_4751074(this.m_2146175(), this.f_6277877);
        }
    }
}

