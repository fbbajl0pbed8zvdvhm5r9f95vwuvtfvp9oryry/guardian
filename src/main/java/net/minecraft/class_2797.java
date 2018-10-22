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
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

public class class_2797 {
    private static final Map<Identifier, class_2795.class_2796<?>> field_13221 = Maps.newHashMap();
    private static final Map<Class<? extends class_2795>, class_2795.class_2796<?>> field_13222 = Maps.newHashMap();

    public static <T extends class_2795> void method_12034(class_2795.class_2796<? extends T> lvt0) {
        Identifier identifier = lvt0.method_12030();
        Class<T> class_ = (Class<T>)lvt0.method_12032();
        if (field_13221.containsKey(identifier)) {
            throw new IllegalArgumentException("Can't re-register item function name " + identifier);
        }

        if (field_13222.containsKey(class_)) {
            throw new IllegalArgumentException("Can't re-register item function class " + class_.getName());
        }

        field_13221.put(identifier, lvt0);
        field_13222.put(class_, lvt0);
    }

    public static class_2795.class_2796<?> method_12036(Identifier identifier) {
        class_2795.class_2796<?> lvt1 = field_13221.get(identifier);
        if (lvt1 == null) {
            throw new IllegalArgumentException("Unknown loot item function '" + identifier + "'");
        } else {
            return lvt1;
        }
    }

    public static <T extends class_2795> class_2795.class_2796<T> method_12035(T lvt0) {
        class_2795.class_2796<T> lvt1 = (class_2795.class_2796<T>)field_13222.get(lvt0.getClass());
        if (lvt1 == null) {
            throw new IllegalArgumentException("Unknown loot item function " + lvt0);
        } else {
            return lvt1;
        }
    }

    static {
        method_12034(new class_2804.class_2805());
        method_12034(new class_2793.class_2794());
        method_12034(new class_2791.class_2792());
        method_12034(new class_2810.class_2811());
        method_12034(new class_2812.class_2813());
        method_12034(new class_2799.class_2800());
        method_12034(new class_2806.class_2807());
        method_12034(new class_2801.class_2803());
        method_12034(new class_4076.class_4077());
        method_12034(new class_4071.class_4072());
    }

    public static class class_2798 implements JsonDeserializer<class_2795>, JsonSerializer<class_2795> {
        public class_2795 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonHelper.asObject(jsonElement, "function");
            Identifier identifier = new Identifier(JsonHelper.getString(jsonObject, "function"));

            class_2795.class_2796<?> lvt6;
            try {
                lvt6 = class_2797.method_12036(identifier);
            } catch (IllegalArgumentException illegalArgumentException) {
                throw new JsonSyntaxException("Unknown function '" + identifier + "'");
            }

            return lvt6.method_12033(
                jsonObject,
                jsonDeserializationContext,
                JsonHelper.deserialize(jsonObject, "conditions", new class_2816[0], jsonDeserializationContext, class_2816[].class)
            );
        }

        public JsonElement serialize(class_2795 lvt1, Type type, JsonSerializationContext jsonSerializationContext) {
            class_2795.class_2796<class_2795> lvt4 = class_2797.method_12035(lvt1);
            JsonObject jsonObject = new JsonObject();
            lvt4.method_12031(jsonObject, lvt1, jsonSerializationContext);
            jsonObject.addProperty("function", lvt4.method_12030().toString());
            if (lvt1.method_12028() != null && lvt1.method_12028().length > 0) {
                jsonObject.add("conditions", jsonSerializationContext.serialize(lvt1.method_12028()));
            }

            return jsonObject;
        }
    }
}

