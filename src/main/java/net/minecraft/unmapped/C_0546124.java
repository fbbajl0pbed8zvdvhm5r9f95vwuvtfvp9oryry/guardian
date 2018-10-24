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

public class C_0546124 extends LootItemFunction {
    private final C_1214231 f_0039095;

    private C_0546124(LootEntityProperty[] lootEntityPropertys, C_1214231 c_1214231) {
        super(lootEntityPropertys);
        this.f_0039095 = c_1214231;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        int i = this.f_0039095.applyAsInt(itemStack.getSize());
        itemStack.setSize(i);
        return itemStack;
    }

    public static LootItemFunction.C_0997128<?> m_1844475(C_1214231 c_1214231) {
        return m_8166050(lootEntityPropertys -> new C_0546124(lootEntityPropertys, c_1214231));
    }

    public static class C_5352212 extends LootItemFunction.C_2184782<C_0546124> {
        protected C_5352212() {
            super(new Identifier("limit_count"), C_0546124.class);
        }

        public void m_6694184(JsonObject jsonObject, C_0546124 c_0546124, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_0546124, jsonSerializationContext);
            jsonObject.add("limit", jsonSerializationContext.serialize(c_0546124.f_0039095));
        }

        public C_0546124 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            C_1214231 c_1214231 = JsonUtils.deserialize(jsonObject, "limit", jsonDeserializationContext, C_1214231.class);
            return new C_0546124(lootEntityPropertys, c_1214231);
        }
    }
}

