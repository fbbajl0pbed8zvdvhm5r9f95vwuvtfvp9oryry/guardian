package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;

public class C_1214231 implements IntUnaryOperator {
    private final Integer f_5310455;
    private final Integer f_8924695;
    private final IntUnaryOperator f_7163602;

    private C_1214231(@Nullable Integer integer, @Nullable Integer integer2) {
        this.f_5310455 = integer;
        this.f_8924695 = integer2;
        if (integer == null) {
            if (integer2 == null) {
                this.f_7163602 = i -> i;
            } else {
                int i = integer2;
                this.f_7163602 = jx -> Math.min(i, jx);
            }
        } else {
            int j = integer;
            if (integer2 == null) {
                this.f_7163602 = jx -> Math.max(j, jx);
            } else {
                int k = integer2;
                this.f_7163602 = kx -> MathHelper.clamp(kx, j, k);
            }
        }
    }

    public static C_1214231 m_9250291(int i, int j) {
        return new C_1214231(i, j);
    }

    public static C_1214231 m_9476918(int i) {
        return new C_1214231(i, null);
    }

    public static C_1214231 m_6833477(int i) {
        return new C_1214231(null, i);
    }

    @Override
    public int applyAsInt(int i) {
        return this.f_7163602.applyAsInt(i);
    }

    public static class C_3505959 implements JsonDeserializer<C_1214231>, JsonSerializer<C_1214231> {
        public C_1214231 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            Integer integer = jsonObject.has("min") ? JsonUtils.getInteger(jsonObject, "min") : null;
            Integer integer2 = jsonObject.has("max") ? JsonUtils.getInteger(jsonObject, "max") : null;
            return new C_1214231(integer, integer2);
        }

        public JsonElement serialize(C_1214231 c_1214231, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (c_1214231.f_8924695 != null) {
                jsonObject.addProperty("max", c_1214231.f_8924695);
            }

            if (c_1214231.f_5310455 != null) {
                jsonObject.addProperty("min", c_1214231.f_5310455);
            }

            return jsonObject;
        }
    }
}

