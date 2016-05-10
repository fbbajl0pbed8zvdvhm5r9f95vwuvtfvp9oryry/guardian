package net.minecraft;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.JsonSyntaxException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2818 {
    private static final Map<Identifier, class_2816.class_2817<?>> field_13243 = Maps.newHashMap();
    private static final Map<Class<? extends class_2816>, class_2816.class_2817<?>> field_13244 = Maps.newHashMap();

    public static <T extends class_2816> void method_12079(class_2816.class_2817<? extends T> lvt0) {
        Identifier identifier = lvt0.method_12075();
        Class<T> class_ = (Class<T>)lvt0.method_12077();
        if (field_13243.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item condition name " + identifier);
        }

        if (field_13244.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item condition class " + class_.getName());
        }

        field_13243.put(identifier, lvt0);
        field_13244.put(class_, lvt0);
    }

    public static boolean method_12082(@Nullable class_2816[] lvt0, Random random, class_2782 lvt2) {
        if (lvt0 == null) {
            return true;
        }

        int i = 0;

        for (int j = lvt0.length; i < j; i++) {
            class_2816 lvt5 = lvt0[i];
            if (!lvt5.method_12074(random, lvt2)) {
                return false;
            }
        }

        return true;
    }

    public static class_2816.class_2817<?> method_12081(Identifier identifier) {
        class_2816.class_2817<?> lvt1 = field_13243.get(identifier);
        if (lvt1 == null) {
            throw new IllegalArgumentException("Unknown loot item condition '" + identifier + "'");
        } else {
            return lvt1;
        }
    }

    public static <T extends class_2816> class_2816.class_2817<T> method_12080(T lvt0) {
        class_2816.class_2817<T> lvt1 = (class_2816.class_2817<T>)field_13244.get(lvt0.getClass());
        if (lvt1 == null) {
            throw new IllegalArgumentException("Unknown loot item condition " + lvt0);
        } else {
            return lvt1;
        }
    }

    static {
        method_12079(new class_2824.class_2825());
        method_12079(new class_2826.class_2827());
        method_12079(new class_2820.class_2821());
        method_12079(new class_2822.class_2823());
        method_12079(new class_2814.class_2815());
    }

    public static class class_2819 implements JsonDeserializer<class_2816>, JsonSerializer<class_2816> {
        public class_2816 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonHelper.asObject(jsonElement, "condition");
            Identifier identifier = new Identifier(JsonHelper.getString(jsonObject, "condition"));

            class_2816.class_2817<?> lvt6;
            try {
                lvt6 = class_2818.method_12081(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown condition '" + identifier + "'");
            }

            return lvt6.method_12078(jsonObject, jsonDeserializationContext);
        }

        public JsonElement serialize(class_2816 lvt1, Type type, JsonSerializationContext jsonSerializationContext) {
            class_2816.class_2817<class_2816> lvt4 = class_2818.method_12080(lvt1);
            JsonObject jsonObject = new JsonObject();
            lvt4.method_12076(jsonObject, lvt1, jsonSerializationContext);
            jsonObject.addProperty("condition", lvt4.method_12075().toString());
            return jsonObject;
        }
    }
}

