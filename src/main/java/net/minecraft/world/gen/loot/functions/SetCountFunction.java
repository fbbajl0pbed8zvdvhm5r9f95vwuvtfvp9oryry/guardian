package net.minecraft.world.gen.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_31499326;
import net.minecraft.unmapped.C_85645591;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class SetCountFunction extends LootItemFunction {
    private final C_31499326 count;

    private SetCountFunction(LootEntityProperty[] lootEntityPropertys, C_31499326 c_31499326) {
        super(lootEntityPropertys);
        this.count = c_31499326;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        itemStack.setSize(this.count.getInt(lootContext.getRandom()));
        return itemStack;
    }

    public static LootItemFunction.C_16118229<?> m_58223469(C_31499326 c_31499326) {
        return m_79190698(lootEntityPropertys -> new SetCountFunction(lootEntityPropertys, c_31499326));
    }

    public static class Serializer extends LootItemFunction.C_95443618<SetCountFunction> {
        protected Serializer() {
            super(new Identifier("set_count"), SetCountFunction.class);
        }

        public void m_83315214(JsonObject jsonObject, SetCountFunction setCountFunction, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, setCountFunction, jsonSerializationContext);
            jsonObject.add("count", C_85645591.m_04300368(setCountFunction.count, jsonSerializationContext));
        }

        public SetCountFunction m_91386773(
            JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys
        ) {
            C_31499326 c_31499326 = C_85645591.m_14066402(jsonObject.get("count"), jsonDeserializationContext);
            return new SetCountFunction(lootEntityPropertys, c_31499326);
        }
    }
}

