package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.FontMetadata;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class FontMetadataSerializer extends AbstractResourceMetadataSerializer<FontMetadata> {
    public FontMetadata deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        float[] fs = new float[256];
        float[] gs = new float[256];
        float[] hs = new float[256];
        float f = 1.0F;
        float g = 0.0F;
        float h = 0.0F;
        if (jsonObject.has("characters")) {
            if (!jsonObject.get("characters").isJsonObject()) {
                throw new JsonParseException("Invalid font->characters: expected object, was " + jsonObject.get("characters"));
            }

            JsonObject jsonObject2 = jsonObject.getAsJsonObject("characters");
            if (jsonObject2.has("default")) {
                if (!jsonObject2.get("default").isJsonObject()) {
                    throw new JsonParseException("Invalid font->characters->default: expected object, was " + jsonObject2.get("default"));
                }

                JsonObject jsonObject3 = jsonObject2.getAsJsonObject("default");
                f = JsonUtils.getFloatOrDefault(jsonObject3, "width", f);
                Validate.inclusiveBetween(0.0, Float.MAX_VALUE, f, "Invalid default width");
                g = JsonUtils.getFloatOrDefault(jsonObject3, "spacing", g);
                Validate.inclusiveBetween(0.0, Float.MAX_VALUE, g, "Invalid default spacing");
                h = JsonUtils.getFloatOrDefault(jsonObject3, "left", g);
                Validate.inclusiveBetween(0.0, Float.MAX_VALUE, h, "Invalid default left");
            }

            for (int i = 0; i < 256; i++) {
                JsonElement jsonElement2 = jsonObject2.get(Integer.toString(i));
                float j = f;
                float k = g;
                float l = h;
                if (jsonElement2 != null) {
                    JsonObject jsonObject4 = JsonUtils.asJsonObject(jsonElement2, "characters[" + i + "]");
                    j = JsonUtils.getFloatOrDefault(jsonObject4, "width", f);
                    Validate.inclusiveBetween(0.0, Float.MAX_VALUE, j, "Invalid width");
                    k = JsonUtils.getFloatOrDefault(jsonObject4, "spacing", g);
                    Validate.inclusiveBetween(0.0, Float.MAX_VALUE, k, "Invalid spacing");
                    l = JsonUtils.getFloatOrDefault(jsonObject4, "left", h);
                    Validate.inclusiveBetween(0.0, Float.MAX_VALUE, l, "Invalid left");
                }

                fs[i] = j;
                gs[i] = k;
                hs[i] = l;
            }
        }

        return new FontMetadata(fs, hs, gs);
    }

    @Override
    public String getName() {
        return "font";
    }
}

