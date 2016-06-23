package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2799 extends class_2795 {
    private final class_2789 field_13223;
    private final int field_14891;

    public class_2799(class_2816[] lvt1, class_2789 lvt2, int i) {
        super(lvt1);
        this.field_13223 = lvt2;
        this.field_14891 = i;
    }

    @Override
    public ItemStack method_12029(ItemStack itemStack, Random random, class_2782 lvt3) {
        Entity entity = lvt3.method_11991();
        if (entity instanceof LivingEntity) {
            int i = EnchantmentHelper.getLooting((LivingEntity)entity);
            if (i == 0) {
                return itemStack;
            }

            float f = i * this.field_13223.method_12018(random);
            itemStack.count = itemStack.count + Math.round(f);
            if (this.field_14891 != 0 && itemStack.count > this.field_14891) {
                itemStack.count = this.field_14891;
            }
        }

        return itemStack;
    }

    public static class class_2800 extends class_2795.class_2796<class_2799> {
        protected class_2800() {
            super(new Identifier("looting_enchant"), class_2799.class);
        }

        public void method_12040(JsonObject jsonObject, class_2799 lvt2, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("count", jsonSerializationContext.serialize(lvt2.field_13223));
            if (lvt2.field_14891 > 0) {
                jsonObject.add("limit", jsonSerializationContext.serialize(lvt2.field_14891));
            }
        }

        public class_2799 method_12041(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, class_2816[] lvt3) {
            int i = JsonHelper.getInt(jsonObject, "limit", 0);
            return new class_2799(lvt3, JsonHelper.deserialize(jsonObject, "count", jsonDeserializationContext, class_2789.class), i);
        }
    }
}

