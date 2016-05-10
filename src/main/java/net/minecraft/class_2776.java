package net.minecraft;

import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.ArrayUtils;

public class class_2776 {
    private final class_2778[] field_13178;
    private final class_2816[] field_13179;
    private final class_2789 field_13180;
    private final class_2789 field_13181;

    public class_2776(class_2778[] lvt1, class_2816[] lvt2, class_2789 lvt3, class_2789 lvt4) {
        this.field_13178 = lvt1;
        this.field_13179 = lvt2;
        this.field_13180 = lvt3;
        this.field_13181 = lvt4;
    }

    protected void method_11967(Collection<ItemStack> collection, Random random, class_2782 lvt3) {
        List<class_2778> list = Lists.newArrayList();
        int i = 0;

        for (class_2778 lvt9 : this.field_13178) {
            if (class_2818.method_12082(lvt9.field_13184, random, lvt3)) {
                int l = lvt9.method_11974(lvt3.method_11993());
                if (l > 0) {
                    list.add(lvt9);
                    i += l;
                }
            }
        }

        if (i != 0 && !list.isEmpty()) {
            int m = random.nextInt(i);

            for (class_2778 lvt8 : list) {
                m -= lvt8.method_11974(lvt3.method_11993());
                if (m < 0) {
                    lvt8.method_11976(collection, random, lvt3);
                    return;
                }
            }
        }
    }

    public void method_11969(Collection<ItemStack> collection, Random random, class_2782 lvt3) {
        if (class_2818.method_12082(this.field_13179, random, lvt3)) {
            int i = this.field_13180.method_12015(random) + MathHelper.floor(this.field_13181.method_12018(random) * lvt3.method_11993());

            for (int j = 0; j < i; j++) {
                this.method_11967(collection, random, lvt3);
            }
        }
    }

    public static class class_2777 implements JsonDeserializer<class_2776>, JsonSerializer<class_2776> {
        public class_2776 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonHelper.asObject(jsonElement, "loot pool");
            class_2778[] lvt5 = JsonHelper.deserialize(jsonObject, "entries", jsonDeserializationContext, class_2778[].class);
            class_2816[] lvt6 = JsonHelper.deserialize(jsonObject, "conditions", new class_2816[0], jsonDeserializationContext, class_2816[].class);
            class_2789 lvt7 = JsonHelper.deserialize(jsonObject, "rolls", jsonDeserializationContext, class_2789.class);
            class_2789 lvt8 = JsonHelper.deserialize(jsonObject, "bonus_rolls", new class_2789(0.0F, 0.0F), jsonDeserializationContext, class_2789.class);
            return new class_2776(lvt5, lvt6, lvt7, lvt8);
        }

        public JsonElement serialize(class_2776 lvt1, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("entries", jsonSerializationContext.serialize(lvt1.field_13178));
            jsonObject.add("rolls", jsonSerializationContext.serialize(lvt1.field_13180));
            if (lvt1.field_13181.getMin() != 0.0F && lvt1.field_13181.getMax() != 0.0F) {
                jsonObject.add("bonus_rolls", jsonSerializationContext.serialize(lvt1.field_13181));
            }

            if (!ArrayUtils.isEmpty(lvt1.field_13179)) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lvt1.field_13179));
            }

            return jsonObject;
        }
    }
}

