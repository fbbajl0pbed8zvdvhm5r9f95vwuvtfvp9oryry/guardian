package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_2877 {
    private final List<Variant> field_13572;

    public class_2877(List<Variant> list) {
        this.field_13572 = list;
    }

    public List<Variant> method_12375() {
        return this.field_13572;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object instanceof class_2877) {
            class_2877 lvt2 = (class_2877)object;
            return this.field_13572.equals(lvt2.field_13572);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.field_13572.hashCode();
    }

    @Environment(EnvType.CLIENT)
    public static class class_2878 implements JsonDeserializer<class_2877> {
        public class_2877 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            List<Variant> list = Lists.newArrayList();
            if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                if (jsonArray.size() == 0) {
                    throw new JsonParseException("Empty variant array");
                }

                for (JsonElement jsonElement2 : jsonArray) {
                    list.add(jsonDeserializationContext.deserialize(jsonElement2, Variant.class));
                }
            } else {
                list.add(jsonDeserializationContext.deserialize(jsonElement, Variant.class));
            }

            return new class_2877(list);
        }
    }
}

