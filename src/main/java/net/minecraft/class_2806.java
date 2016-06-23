package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_2806 extends class_2795 {
    private static final Logger field_13233 = LogManager.getLogger();
    private final class_2789 field_13234;

    public class_2806(class_2816[] lvt1, class_2789 lvt2) {
        super(lvt1);
        this.field_13234 = lvt2;
    }

    @Override
    public ItemStack method_12029(ItemStack itemStack, Random random, class_2782 lvt3) {
        if (itemStack.isDamageable()) {
            float f = 1.0F - this.field_13234.method_12018(random);
            itemStack.setDamage(MathHelper.floor(f * itemStack.getMaxDamage()));
        } else {
            field_13233.warn("Couldn't set damage of loot item {}", new Object[]{itemStack});
        }

        return itemStack;
    }

    public static class class_2807 extends class_2795.class_2796<class_2806> {
        protected class_2807() {
            super(new Identifier("set_damage"), class_2806.class);
        }

        public void method_12059(JsonObject jsonObject, class_2806 lvt2, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("damage", jsonSerializationContext.serialize(lvt2.field_13234));
        }

        public class_2806 method_12060(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, class_2816[] lvt3) {
            return new class_2806(lvt3, JsonHelper.deserialize(jsonObject, "damage", jsonDeserializationContext, class_2789.class));
        }
    }
}

