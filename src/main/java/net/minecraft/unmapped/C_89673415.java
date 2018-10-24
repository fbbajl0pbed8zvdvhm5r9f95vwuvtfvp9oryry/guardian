package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameterSet;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_89673415 extends LootItemFunction {
    private final Identifier f_26558633;
    private final long f_85602147;

    private C_89673415(LootEntityProperty[] lootEntityPropertys, Identifier identifier, long l) {
        super(lootEntityPropertys);
        this.f_26558633 = identifier;
        this.f_85602147 = l;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }

        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("LootTable", this.f_26558633.toString());
        if (this.f_85602147 != 0L) {
            nbtCompound.putLong("LootTableSeed", this.f_85602147);
        }

        itemStack.getOrCreateNbt().put("BlockEntityTag", nbtCompound);
        return itemStack;
    }

    @Override
    public void m_97027421(
        C_16997094 c_16997094, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet
    ) {
        if (set.contains(this.f_26558633)) {
            c_16997094.m_42554070("Table " + this.f_26558633 + " is recursively called");
        } else {
            super.m_97027421(c_16997094, function, set, lootContextParameterSet);
            LootTable lootTable = function.apply(this.f_26558633);
            if (lootTable == null) {
                c_16997094.m_42554070("Unknown loot table called " + this.f_26558633);
            } else {
                Set<Identifier> set2 = ImmutableSet.<Identifier>builder().addAll(set).add(this.f_26558633).build();
                lootTable.m_77994323(c_16997094.m_45572165("->{" + this.f_26558633 + "}"), function, set2, lootContextParameterSet);
            }
        }
    }

    public static class C_95225258 extends LootItemFunction.C_95443618<C_89673415> {
        protected C_95225258() {
            super(new Identifier("set_loot_table"), C_89673415.class);
        }

        public void m_76941113(JsonObject jsonObject, C_89673415 c_89673415, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_89673415, jsonSerializationContext);
            jsonObject.addProperty("name", c_89673415.f_26558633.toString());
            if (c_89673415.f_85602147 != 0L) {
                jsonObject.addProperty("seed", c_89673415.f_85602147);
            }
        }

        public C_89673415 m_13777416(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
            long l = JsonUtils.m_58060249(jsonObject, "seed", 0L);
            return new C_89673415(lootEntityPropertys, identifier, l);
        }
    }
}

