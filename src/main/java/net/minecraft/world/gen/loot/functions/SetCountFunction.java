package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1018704;
import net.minecraft.unmapped.C_5539692;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class SetCountFunction extends LootItemFunction {
    private final C_1018704 count;

    private SetCountFunction(LootEntityProperty[] lootEntityPropertys, C_1018704 c_1018704) {
        super(lootEntityPropertys);
        this.count = c_1018704;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        itemStack.setSize(this.count.getInt(lootContext.getRandom()));
        return itemStack;
    }

    public static LootItemFunction.C_0997128<?> m_6292668(C_1018704 c_1018704) {
        return m_8166050(lootEntityPropertys -> new SetCountFunction(lootEntityPropertys, c_1018704));
    }

    public static class Serializer extends LootItemFunction.C_2184782<SetCountFunction> {
        protected Serializer() {
            super(new Identifier("set_count"), SetCountFunction.class);
        }

        public void m_3867471(JsonObject jsonObject, SetCountFunction setCountFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, setCountFunction, jsonSerializationContext);
            jsonObject.add("count", C_5539692.m_2278500(setCountFunction.count, jsonSerializationContext));
        }

        public SetCountFunction m_2226714(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            C_1018704 c_1018704 = C_5539692.m_3257235(jsonObject.get("count"), jsonDeserializationContext);
            return new SetCountFunction(lootEntityPropertys, c_1018704);
        }
    }
}

