package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public final class C_47931295 implements C_31499326 {
    private final int f_02913108;

    public C_47931295(int i) {
        this.f_02913108 = i;
    }

    @Override
    public int getInt(Random random) {
        return this.f_02913108;
    }

    @Override
    public Identifier m_97146588() {
        return f_18349335;
    }

    public static C_47931295 m_03945948(int i) {
        return new C_47931295(i);
    }

    public static class C_16230877 implements JsonDeserializer<C_47931295>, JsonSerializer<C_47931295> {
        public C_47931295 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new C_47931295(JsonUtils.asInteger(jsonElement, "value"));
        }

        public JsonElement serialize(C_47931295 c_47931295, Type type, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(c_47931295.f_02913108);
        }
    }
}

