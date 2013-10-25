package net.minecraft.client.resource;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonHelper;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class FontMetadataSerializer extends ResourceMetadataSerializer {
    public FontMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        float[] var5 = new float[256];
        float[] var6 = new float[256];
        float[] var7 = new float[256];
        float var8 = 1.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        if (var4.has("characters")) {
            if (!var4.get("characters").isJsonObject()) {
                throw new JsonParseException("Invalid font->characters: expected object, was " + var4.get("characters"));
            }

            JsonObject var11 = var4.getAsJsonObject("characters");
            if (var11.has("default")) {
                if (!var11.get("default").isJsonObject()) {
                    throw new JsonParseException("Invalid font->characters->default: expected object, was " + var11.get("default"));
                }

                JsonObject var12 = var11.getAsJsonObject("default");
                var8 = JsonHelper.getFloat(var12, "width", var8);
                Validate.inclusiveBetween(0.0F, Float.MAX_VALUE, var8, "Invalid default width");
                var9 = JsonHelper.getFloat(var12, "spacing", var9);
                Validate.inclusiveBetween(0.0F, Float.MAX_VALUE, var9, "Invalid default spacing");
                var10 = JsonHelper.getFloat(var12, "left", var9);
                Validate.inclusiveBetween(0.0F, Float.MAX_VALUE, var10, "Invalid default left");
            }

            for (int var18 = 0; var18 < 256; var18++) {
                JsonElement var13 = var11.get(Integer.toString(var18));
                float var14 = var8;
                float var15 = var9;
                float var16 = var10;
                if (var13 != null) {
                    JsonObject var17 = JsonHelper.asObject(var13, "characters[" + var18 + "]");
                    var14 = JsonHelper.getFloat(var17, "width", var8);
                    Validate.inclusiveBetween(0.0F, Float.MAX_VALUE, var14, "Invalid width");
                    var15 = JsonHelper.getFloat(var17, "spacing", var9);
                    Validate.inclusiveBetween(0.0F, Float.MAX_VALUE, var15, "Invalid spacing");
                    var16 = JsonHelper.getFloat(var17, "left", var10);
                    Validate.inclusiveBetween(0.0F, Float.MAX_VALUE, var16, "Invalid left");
                }

                var5[var18] = var14;
                var6[var18] = var15;
                var7[var18] = var16;
            }
        }

        return new FontMetadata(var5, var7, var6);
    }

    @Override
    public String getName() {
        return "font";
    }
}

