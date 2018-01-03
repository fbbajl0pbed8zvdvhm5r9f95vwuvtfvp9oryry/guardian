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

public class C_3669803 extends LootItemFunction {
    private final Text f_4395650;

    public C_3669803(LootItemCondition[] lootItemConditions, @Nullable Text text) {
        super(lootItemConditions);
        this.f_4395650 = text;
    }

    @Override
    public ItemStack run(ItemStack itemStack, Random random, LootContext lootContext) {
        if (this.f_4395650 != null) {
            itemStack.setHoverName(this.f_4395650);
        }

        return itemStack;
    }

    public static class C_7279058 extends LootItemFunction.Serializer<C_3669803> {
        public C_7279058() {
            super(new Identifier("set_name"), C_3669803.class);
        }

        public void serialize(JsonObject jsonObject, C_3669803 c_3669803, JsonSerializationContext jsonSerializationContext) {
            if (c_3669803.f_4395650 != null) {
                jsonObject.add("name", Text.Serializer.toJsonTree(c_3669803.f_4395650));
            }
        }

        public C_3669803 deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, LootItemCondition[] lootItemConditions) {
            Text text = Text.Serializer.fromJsonTree(jsonObject.get("name"));
            return new C_3669803(lootItemConditions, text);
        }
    }
}

