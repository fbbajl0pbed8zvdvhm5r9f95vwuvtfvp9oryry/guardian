package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
class ModelTransformation__Serializer implements JsonDeserializer {
    private static final Vector3f DEFAULT_ROTATION = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Vector3f DEFAULT_TRANSLATION = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Vector3f DEFAULT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);

    public ModelTransformation deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Vector3f var5 = this.deserializeVector3f(var4, "rotation", DEFAULT_ROTATION);
        Vector3f var6 = this.deserializeVector3f(var4, "translation", DEFAULT_TRANSLATION);
        var6.scale(0.0625F);
        MathHelper.clamp(var6.x, -1.5, 1.5);
        MathHelper.clamp(var6.y, -1.5, 1.5);
        MathHelper.clamp(var6.z, -1.5, 1.5);
        Vector3f var7 = this.deserializeVector3f(var4, "scale", DEFAULT_SCALE);
        MathHelper.clamp(var7.x, -1.5, 1.5);
        MathHelper.clamp(var7.y, -1.5, 1.5);
        MathHelper.clamp(var7.z, -1.5, 1.5);
        return new ModelTransformation(var5, var6, var7);
    }

    private Vector3f deserializeVector3f(JsonObject var1, String var2, Vector3f var3) {
        if (!var1.has(var2)) {
            return var3;
        }

        JsonArray var4 = JsonUtils.getJsonArray(var1, var2);
        if (var4.size() != 3) {
            throw new JsonParseException("Expected 3 " + var2 + " values, found: " + var4.size());
        }

        float[] var5 = new float[3];

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = JsonUtils.asFloat(var4.get(var6), var2 + "[" + var6 + "]");
        }

        return new Vector3f(var5[0], var5[1], var5[2]);
    }
}

