package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2820 implements class_2816 {
    private final class_2829[] field_13245;
    private final class_2782.class_2784 field_13246;

    public class_2820(class_2829[] lvt1, class_2782.class_2784 enum_) {
        this.field_13245 = lvt1;
        this.field_13246 = enum_;
    }

    @Override
    public boolean method_12074(Random random, class_2782 lvt2) {
        Entity entity = lvt2.method_11988(this.field_13246);
        if (entity == null) {
            return false;
        }

        int i = 0;

        for (int j = this.field_13245.length; i < j; i++) {
            if (!this.field_13245[i].method_12102(random, entity)) {
                return false;
            }
        }

        return true;
    }

    public static class class_2821 extends class_2816.class_2817<class_2820> {
        protected class_2821() {
            super(new Identifier("entity_properties"), class_2820.class);
        }

        public void method_12087(JsonObject jsonObject, class_2820 lvt2, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject2 = new JsonObject();

            for (class_2829 lvt8 : lvt2.field_13245) {
                class_2829.class_2830<class_2829> lvt9 = class_2828.method_12100(lvt8);
                jsonObject2.add(lvt9.method_12103().toString(), lvt9.method_12104(lvt8, jsonSerializationContext));
            }

            jsonObject.add("properties", jsonObject2);
            jsonObject.add("entity", jsonSerializationContext.serialize(lvt2.field_13246));
        }

        public class_2820 method_12088(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Set<Entry<String, JsonElement>> set = JsonHelper.getObject(jsonObject, "properties").entrySet();
            class_2829[] lvt4 = new class_2829[set.size()];
            int i = 0;

            for (Entry<String, JsonElement> entry : set) {
                lvt4[i++] = class_2828.method_12101(new Identifier(entry.getKey())).method_12105(entry.getValue(), jsonDeserializationContext);
            }

            return new class_2820(lvt4, JsonHelper.deserialize(jsonObject, "entity", jsonDeserializationContext, class_2782.class_2784.class));
        }
    }
}

