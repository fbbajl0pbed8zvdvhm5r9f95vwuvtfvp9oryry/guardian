package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_18321779 extends LootItemFunction {
    private final C_41147915 f_19767341;

    private C_18321779(LootEntityProperty[] lootEntityPropertys, C_41147915 c_41147915) {
        super(lootEntityPropertys);
        this.f_19767341 = c_41147915;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        int i = this.f_19767341.applyAsInt(itemStack.getSize());
        itemStack.setSize(i);
        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_01519936(C_41147915 c_41147915) {
        return m_79190698(lootEntityPropertys -> new C_18321779(lootEntityPropertys, c_41147915));
    }

    public static class C_79326572 extends LootItemFunction.C_95443618<C_18321779> {
        protected C_79326572() {
            super(new Identifier("limit_count"), C_18321779.class);
        }

        public void m_24829306(JsonObject jsonObject, C_18321779 c_18321779, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_18321779, jsonSerializationContext);
            jsonObject.add("limit", jsonSerializationContext.serialize(c_18321779.f_19767341));
        }

        public C_18321779 m_49017121(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            C_41147915 c_41147915 = JsonUtils.deserialize(jsonObject, "limit", jsonDeserializationContext, C_41147915.class);
            return new C_18321779(lootEntityPropertys, c_41147915);
        }
    }
}

