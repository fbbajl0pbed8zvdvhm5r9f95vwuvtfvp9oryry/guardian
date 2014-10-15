package net.minecraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
class class_2461 implements JsonDeserializer {
    private static final Vector3f field_10972 = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Vector3f field_10973 = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Vector3f field_10974 = new Vector3f(1.0F, 1.0F, 1.0F);

    public Transformation deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Vector3f var5 = this.method_10081(var4, "rotation", field_10972);
        Vector3f var6 = this.method_10081(var4, "translation", field_10973);
        var6.scale(0.0625F);
        MathHelper.clamp(var6.x, -1.5, 1.5);
        MathHelper.clamp(var6.y, -1.5, 1.5);
        MathHelper.clamp(var6.z, -1.5, 1.5);
        Vector3f var7 = this.method_10081(var4, "scale", field_10974);
        MathHelper.clamp(var7.x, -1.5, 1.5);
        MathHelper.clamp(var7.y, -1.5, 1.5);
        MathHelper.clamp(var7.z, -1.5, 1.5);
        return new Transformation(var5, var6, var7);
    }

    private Vector3f method_10081(JsonObject var1, String var2, Vector3f var3) {
        if (!var1.has(var2)) {
            return var3;
        }

        JsonArray var4 = JsonHelper.getArray(var1, var2);
        if (var4.size() != 3) {
            throw new JsonParseException("Expected 3 " + var2 + " values, found: " + var4.size());
        }

        float[] var5 = new float[3];

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = JsonHelper.asFloat(var4.get(var6), var2 + "[" + var6 + "]");
        }

        return new Vector3f(var5[0], var5[1], var5[2]);
    }
}

