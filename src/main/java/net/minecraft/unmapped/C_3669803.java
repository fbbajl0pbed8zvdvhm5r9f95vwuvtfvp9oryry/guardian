package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.functions.LootItemFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_3669803 extends LootItemFunction {
    private final Text f_4395650;

    private C_3669803(LootEntityProperty[] lootEntityPropertys, @Nullable Text text) {
        super(lootEntityPropertys);
        this.f_4395650 = text;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (this.f_4395650 != null) {
            itemStack.setHoverName(this.f_4395650);
        }

        return itemStack;
    }

    public static class C_7279058 extends LootItemFunction.C_2184782<C_3669803> {
        public C_7279058() {
            super(new Identifier("set_name"), C_3669803.class);
        }

        public void m_3867471(JsonObject jsonObject, C_3669803 c_3669803, JsonSerializationContext jsonSerializationContext) {
            super.m_3867471(jsonObject, c_3669803, jsonSerializationContext);
            if (c_3669803.f_4395650 != null) {
                jsonObject.add("name", Text.Serializer.toJsonTree(c_3669803.f_4395650));
            }
        }

        public C_3669803 m_2226714(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Text text = Text.Serializer.fromJsonTree(jsonObject.get("name"));
            return new C_3669803(lootEntityPropertys, text);
        }
    }
}

