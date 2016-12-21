package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2804 extends class_2795 {
    private final class_2789 field_13232;

    public class_2804(class_2816[] lvt1, class_2789 lvt2) {
        super(lvt1);
        this.field_13232 = lvt2;
    }

    @Override
    public ItemStack method_12029(ItemStack itemStack, Random random, class_2782 lvt3) {
        itemStack.setCount(this.field_13232.method_12015(random));
        return itemStack;
    }

    public static class class_2805 extends class_2795.class_2796<class_2804> {
        protected class_2805() {
            super(new Identifier("set_count"), class_2804.class);
        }

        public void method_12056(JsonObject jsonObject, class_2804 lvt2, JsonSerializationContext jsonSerializationContext) {
            jsonObject.add("count", jsonSerializationContext.serialize(lvt2.field_13232));
        }

        public class_2804 method_12057(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext, class_2816[] lvt3) {
            return new class_2804(lvt3, JsonHelper.deserialize(jsonObject, "count", jsonDeserializationContext, class_2789.class));
        }
    }
}

