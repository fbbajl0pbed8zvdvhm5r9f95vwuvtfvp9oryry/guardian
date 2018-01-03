package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.conditions.LootItemCondition;
import net.minecraft.world.gen.loot.functions.LootItemFunction;

public class C_99364016 extends LootItemFunction {
    private final Text f_65591238;

    public C_99364016(LootItemCondition[] lootItemConditions, @Nullable Text text) {
        super(lootItemConditions);
        this.f_65591238 = text;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        if (this.f_65591238 != null) {
            itemStack.setHoverName(this.f_65591238);
        }

        return itemStack;
    }

    public static class C_69617555 extends LootItemFunction.Serializer<C_99364016> {
        public C_69617555() {
            super(new Identifier("set_name"), C_99364016.class);
        }

        public void m_63636645(JsonObject jsonObject, C_99364016 c_99364016, JsonSerializationContext jsonSerializationContext) {
            if (c_99364016.f_65591238 != null) {
                jsonObject.add("name", Text.Serializer.toJsonTree(c_99364016.f_65591238));
            }
        }

        public C_99364016 m_71302967(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            Text text = Text.Serializer.fromJsonTree(jsonObject.get("name"));
            return new C_99364016(lootItemConditions, text);
        }
    }
}

