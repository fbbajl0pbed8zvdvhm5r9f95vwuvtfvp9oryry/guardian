package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2793 extends class_2795 {
    private final class_2789 field_13216;
    private final boolean field_13217;

    public class_2793(class_2816[] lvt1, class_2789 lvt2, boolean bl) {
        super(lvt1);
        this.field_13216 = lvt2;
        this.field_13217 = bl;
    }

    @Override
    public ItemStack method_12029(ItemStack itemStack, Random random, class_2782 lvt3) {
        EnchantmentHelper.enchant(random, itemStack, this.field_13216.method_12015(random), this.field_13217);
        return itemStack;
    }

    public static class class_2794 extends class_2795.class_2796<class_2793> {
        public class_2794() {
            super(new Identifier("enchant_with_levels"), class_2793.class);
        }

        public void method_12026(JsonObject jsonObject, class_2793 lvt2, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("levels", jsonSerializationContext.serialize(lvt2.field_13216));
            jsonObject.addProperty("treasure", lvt2.field_13217);
        }

        public class_2793 method_12027(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, class_2816[] lvt3) {
            class_2789 lvt4 = JsonHelper.deserialize(jsonObject, "levels", jsonDeserializationContext, class_2789.class);
            boolean bl = JsonHelper.getBoolean(jsonObject, "treasure", false);
            return new class_2793(lvt3, lvt4, bl);
        }
    }
}

