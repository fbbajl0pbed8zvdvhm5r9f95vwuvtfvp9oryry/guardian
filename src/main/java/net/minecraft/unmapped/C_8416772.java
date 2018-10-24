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

public final class C_8416772 implements C_1018704 {
    private final int f_3888515;

    public C_8416772(int i) {
        this.f_3888515 = i;
    }

    @Override
    public int getInt(Random random) {
        return this.f_3888515;
    }

    @Override
    public Identifier m_0832449() {
        return f_1517870;
    }

    public static C_8416772 m_4862033(int i) {
        return new C_8416772(i);
    }

    public static class C_0023812 implements JsonDeserializer<C_8416772>, JsonSerializer<C_8416772> {
        public C_8416772 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return new C_8416772(JsonUtils.asInteger(jsonElement, "value"));
        }

        public JsonElement serialize(C_8416772 c_8416772, Type type, JsonSerializationContext jsonSerializationContext) {
            return new JsonPrimitive(c_8416772.f_3888515);
        }
    }
}

