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

public class C_41147915 implements IntUnaryOperator {
    private final Integer f_97404532;
    private final Integer f_66918553;
    private final IntUnaryOperator f_35784665;

    private C_41147915(@Nullable Integer integer, @Nullable Integer integer2) {
        this.f_97404532 = integer;
        this.f_66918553 = integer2;
        if (integer == null) {
            if (integer2 == null) {
                this.f_35784665 = i -> i;
            } else {
                int i = integer2;
                this.f_35784665 = jx -> Math.min(i, jx);
            }
        } else {
            int j = integer;
            if (integer2 == null) {
                this.f_35784665 = jx -> Math.max(j, jx);
            } else {
                int k = integer2;
                this.f_35784665 = kx -> MathHelper.clamp(kx, j, k);
            }
        }
    }

    public static C_41147915 m_43039920(int i, int j) {
        return new C_41147915(i, j);
    }

    public static C_41147915 m_77315725(int i) {
        return new C_41147915(i, null);
    }

    public static C_41147915 m_44876593(int i) {
        return new C_41147915(null, i);
    }

    @Override
    public int applyAsInt(int i) {
        return this.f_35784665.applyAsInt(i);
    }

    public static class C_72390847 implements JsonDeserializer<C_41147915>, JsonSerializer<C_41147915> {
        public C_41147915 deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            Integer integer = jsonObject.has("min") ? JsonUtils.getInteger(jsonObject, "min") : null;
            Integer integer2 = jsonObject.has("max") ? JsonUtils.getInteger(jsonObject, "max") : null;
            return new C_41147915(integer, integer2);
        }

        public JsonElement serialize(C_41147915 c_41147915, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            if (c_41147915.f_66918553 != null) {
                jsonObject.addProperty("max", c_41147915.f_66918553);
            }

            if (c_41147915.f_97404532 != null) {
                jsonObject.addProperty("min", c_41147915.f_97404532);
            }

            return jsonObject;
        }
    }
}

