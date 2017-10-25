package net.minecraft.client.resource.metadata.serializer;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationFrame;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class AnimationMetadataSerializer implements ResourceMetadataSerializer<AnimationMetadata> {
    public AnimationMetadata deserialize(JsonObject jsonObject) {
        List<AnimationFrame> list = Lists.newArrayList();
        int i = JsonUtils.getIntegerOrDefault(jsonObject, "frametime", 1);
        if (i != 1) {
            Validate.inclusiveBetween(1L, 2147483647L, i, "Invalid default frame time");
        }

        if (jsonObject.has("frames")) {
            try {
                JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "frames");

                for (int j = 0; j < jsonArray.size(); j++) {
                    JsonElement jsonElement = jsonArray.get(j);
                    AnimationFrame animationFrame = this.deserializeFrame(j, jsonElement);
                    if (animationFrame != null) {
                        list.add(animationFrame);
                    }
                }
            } catch (ClassCastException classCastException) {
                throw new JsonParseException("Invalid animation->frames: expected array, was " + jsonObject.get("frames"), classCastException);
            }
        }

        int k = JsonUtils.getIntegerOrDefault(jsonObject, "width", -1);
        int l = JsonUtils.getIntegerOrDefault(jsonObject, "height", -1);
        if (k != -1) {
            Validate.inclusiveBetween(1L, 2147483647L, k, "Invalid width");
        }

        if (l != -1) {
            Validate.inclusiveBetween(1L, 2147483647L, l, "Invalid height");
        }

        boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "interpolate", false);
        return new AnimationMetadata(list, k, l, i, bl);
    }

    private AnimationFrame deserializeFrame(int i, JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            return new AnimationFrame(JsonUtils.asInteger(jsonElement, "frames[" + i + "]"));
        }

        if (jsonElement.isJsonObject()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "frames[" + i + "]");
            int j = JsonUtils.getIntegerOrDefault(jsonObject, "time", -1);
            if (jsonObject.has("time")) {
                Validate.inclusiveBetween(1L, 2147483647L, j, "Invalid frame time");
            }

            int k = JsonUtils.getInteger(jsonObject, "index");
            Validate.inclusiveBetween(0L, 2147483647L, k, "Invalid frame index");
            return new AnimationFrame(k, j);
        } else {
            return null;
        }
    }

    @Override
    public String getName() {
        return "animation";
    }
}

