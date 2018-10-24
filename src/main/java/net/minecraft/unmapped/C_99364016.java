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

public class C_99364016 extends LootItemFunction {
    private final Text f_65591238;

    private C_99364016(LootEntityProperty[] lootEntityPropertys, @Nullable Text text) {
        super(lootEntityPropertys);
        this.f_65591238 = text;
    }

    @Override
    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (this.f_65591238 != null) {
            itemStack.setHoverName(this.f_65591238);
        }

        return itemStack;
    }

    public static class C_69617555 extends LootItemFunction.C_95443618<C_99364016> {
        public C_69617555() {
            super(new Identifier("set_name"), C_99364016.class);
        }

        public void m_63636645(JsonObject jsonObject, C_99364016 c_99364016, JsonSerializationContext jsonSerializationContext) {
            super.m_11586994(jsonObject, c_99364016, jsonSerializationContext);
            if (c_99364016.f_65591238 != null) {
                jsonObject.add("name", Text.Serializer.toJsonTree(c_99364016.f_65591238));
            }
        }

        public C_99364016 m_71302967(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootEntityProperty[] lootEntityPropertys) {
            Text text = Text.Serializer.fromJsonTree(jsonObject.get("name"));
            return new C_99364016(lootEntityPropertys, text);
        }
    }
}

