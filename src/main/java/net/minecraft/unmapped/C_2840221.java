package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

public final class C_2840221 implements C_1018704 {
    private final int f_3388122;
    private final float f_2239322;

    public C_2840221(int i, float f) {
        this.f_3388122 = i;
        this.f_2239322 = f;
    }

    @Override
    public int getInt(Random random) {
        int i = 0;

        for (int j = 0; j < this.f_3388122; j++) {
            if (random.nextFloat() < this.f_2239322) {
                i++;
            }
        }

        return i;
    }

    public static C_2840221 m_4195396(int i, float f) {
        return new C_2840221(i, f);
    }

    @Override
    public Identifier m_0832449() {
        return f_1947263;
    }

    public static class C_2285969 implements JsonDeserializer<C_2840221>, JsonSerializer<C_2840221> {
        public C_2840221 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            int i = JsonUtils.getInteger(jsonObject, "n");
            float f = JsonUtils.getFloat(jsonObject, "p");
            return new C_2840221(i, f);
        }

        public JsonElement serialize(C_2840221 c_2840221, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("n", c_2840221.f_3388122);
            jsonObject.addProperty("p", c_2840221.f_2239322);
            return jsonObject;
        }
    }
}

