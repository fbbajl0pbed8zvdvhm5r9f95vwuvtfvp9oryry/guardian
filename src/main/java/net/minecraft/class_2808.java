package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_2808 extends class_2795 {
    private static final Logger LOGGER = LogManager.getLogger();
    private final class_2789 field_13236;

    public class_2808(class_2816[] lvt1, class_2789 lvt2) {
        super(lvt1);
        this.field_13236 = lvt2;
    }

    @Override
    public ItemStack method_12029(ItemStack itemStack, Random random, class_2782 lvt3) {
        if (itemStack.isDamageable()) {
            LOGGER.warn("Couldn't set data of loot item {}", new Object[]{itemStack});
        } else {
            itemStack.setDamage(this.field_13236.method_12015(random));
        }

        return itemStack;
    }

    public static class class_2809 extends class_2795.class_2796<class_2808> {
        protected class_2809() {
            super(new Identifier("set_data"), class_2808.class);
        }

        public void method_12062(JsonObject jsonObject, class_2808 lvt2, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("data", jsonSerializationContext.serialize(lvt2.field_13236));
        }

        public class_2808 method_12063(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, class_2816[] lvt3) {
            return new class_2808(lvt3, JsonHelper.deserialize(jsonObject, "data", jsonDeserializationContext, class_2789.class));
        }
    }
}

