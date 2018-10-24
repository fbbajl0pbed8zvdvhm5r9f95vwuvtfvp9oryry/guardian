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

public class C_9210434 extends LootItemFunction {
    private final Identifier f_7055426;
    private final long f_3163651;

    private C_9210434(LootEntityProperty[] lootEntityPropertys, Identifier identifier, long l) {
        super(lootEntityPropertys);
        this.f_7055426 = identifier;
        this.f_3163651 = l;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        }

        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("LootTable", this.f_7055426.toString());
        if (this.f_3163651 != 0L) {
            nbtCompound.putLong("LootTableSeed", this.f_3163651);
        }

        itemStack.getOrCreateNbt().put("BlockEntityTag", nbtCompound);
        return itemStack;
    }

    @Override
    public void m_9901852(C_1059317 c_1059317, Function<Identifier, LootTable> function, Set<Identifier> set, LootContextParameterSet lootContextParameterSet) {
        if (set.contains(this.f_7055426)) {
            c_1059317.m_8785516("Table " + this.f_7055426 + " is recursively called");
        } else {
            super.m_9901852(c_1059317, function, set, lootContextParameterSet);
            LootTable lootTable = function.apply(this.f_7055426);
            if (lootTable == null) {
                c_1059317.m_8785516("Unknown loot table called " + this.f_7055426);
            } else {
                Set<Identifier> set2 = ImmutableSet.<Identifier>builder().addAll(set).add(this.f_7055426).build();
                lootTable.m_3291328(c_1059317.m_8655495("->{" + this.f_7055426 + "}"), function, set2, lootContextParameterSet);
            }
        }
    }

    public static class C_4881986 extends LootItemFunction.C_2184782<C_9210434> {
        protected C_4881986() {
            super(new Identifier("set_loot_table"), C_9210434.class);
        }

        public void m_6694184(JsonObject jsonObject, C_9210434 c_9210434, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_9210434, jsonSerializationContext);
            jsonObject.addProperty("name", c_9210434.f_7055426.toString());
            if (c_9210434.f_3163651 != 0L) {
                jsonObject.addProperty("seed", c_9210434.f_3163651);
            }
        }

        public C_9210434 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Identifier identifier = new Identifier(JsonUtils.getString(jsonObject, "name"));
            long l = JsonUtils.m_3457871(jsonObject, "seed", 0L);
            return new C_9210434(lootEntityPropertys, identifier, l);
        }
    }
}

