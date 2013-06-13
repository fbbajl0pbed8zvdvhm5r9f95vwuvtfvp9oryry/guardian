package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.FontMetadata;

@Environment(EnvType.CLIENT)
public class FontMetadataSerializer extends AbstractResourceMetadataSerializer {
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
                var8 = this.getFloatOrDefault(var12.get("width"), "characters->default->width", var8, 0.0F, 2.1474836E9F);
                var9 = this.getFloatOrDefault(var12.get("spacing"), "characters->default->spacing", var9, 0.0F, 2.1474836E9F);
                var10 = this.getFloatOrDefault(var12.get("left"), "characters->default->left", var10, 0.0F, 2.1474836E9F);
            }

            for (int var18 = 0; var18 < 256; var18++) {
                JsonElement var13 = var11.get(Integer.toString(var18));
                float var14 = var8;
                float var15 = var9;
                float var16 = var10;
                if (var13 != null) {
                    if (!var13.isJsonObject()) {
                        throw new JsonParseException("Invalid font->characters->" + var18 + ": expected object, was " + var13);
                    }

                    JsonObject var17 = var13.getAsJsonObject();
                    var14 = this.getFloatOrDefault(var17.get("width"), "characters->" + var18 + "->width", var14, 0.0F, 2.1474836E9F);
                    var15 = this.getFloatOrDefault(var17.get("spacing"), "characters->" + var18 + "->spacing", var15, 0.0F, 2.1474836E9F);
                    var16 = this.getFloatOrDefault(var17.get("left"), "characters->" + var18 + "->left", var16, 0.0F, 2.1474836E9F);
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

