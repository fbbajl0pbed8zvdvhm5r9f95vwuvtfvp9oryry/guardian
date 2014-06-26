package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class ModelTransformation__Serializer implements JsonDeserializer {
    public ModelTransformation deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Vector3f var5 = this.deserializeVector3f(var4, "rotation");
        Vector3f var6 = this.deserializeVector3f(var4, "translation");
        var6.scale(0.0625F);
        MathHelper.clamp(var6.x, -1.5, 1.5);
        MathHelper.clamp(var6.y, -1.5, 1.5);
        MathHelper.clamp(var6.z, -1.5, 1.5);
        Vector3f var7 = this.deserializeVector3f(var4, "scale");
        MathHelper.clamp(var7.x, -1.5, 1.5);
        MathHelper.clamp(var7.y, -1.5, 1.5);
        MathHelper.clamp(var7.z, -1.5, 1.5);
        return new ModelTransformation(var5, var6, var7);
    }

    private Vector3f deserializeVector3f(JsonObject var1, String var2) {
        JsonArray var3 = JsonUtils.getJsonArray(var1, var2);
        if (var3.size() != 3) {
            throw new JsonParseException("Expected 3 " + var2 + " values, found: " + var3.size());
        }

        float[] var4 = new float[3];

        for (int var5 = 0; var5 < var4.length; var5++) {
            var4[var5] = JsonUtils.asFloat(var3.get(var5), var2 + "[" + var5 + "]");
        }

        return new Vector3f(var4);
    }
}

