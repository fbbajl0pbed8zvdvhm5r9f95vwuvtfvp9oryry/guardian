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

public final class C_76037924 implements C_31499326 {
    private final int f_25632210;
    private final float f_63880182;

    public C_76037924(int i, float f) {
        this.f_25632210 = i;
        this.f_63880182 = f;
    }

    @Override
    public int getInt(Random random) {
        int i = 0;

        for (int j = 0; j < this.f_25632210; j++) {
            if (random.nextFloat() < this.f_63880182) {
                i++;
            }
        }

        return i;
    }

    public static C_76037924 m_18793891(int i, float f) {
        return new C_76037924(i, f);
    }

    @Override
    public Identifier m_97146588() {
        return f_51600594;
    }

    public static class C_69027753 implements JsonDeserializer<C_76037924>, JsonSerializer<C_76037924> {
        public C_76037924 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            int i = JsonUtils.getInteger(jsonObject, "n");
            float f = JsonUtils.getFloat(jsonObject, "p");
            return new C_76037924(i, f);
        }

        public JsonElement serialize(C_76037924 c_76037924, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("n", c_76037924.f_25632210);
            jsonObject.addProperty("p", c_76037924.f_63880182);
            return jsonObject;
        }
    }
}

