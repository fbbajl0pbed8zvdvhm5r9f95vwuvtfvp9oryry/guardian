package net.minecraft.client.resources.metadata.animation;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class AnimationMetadataSectionSerializer implements MetadataSectionSerializer<AnimationMetadataSection> {
    public AnimationMetadataSection fromJson(JsonObject jsonObject) {
        Builder<AnimationFrame> builder = ImmutableList.builder();
        int i = GsonHelper.getAsInt(jsonObject, "frametime", 1);
        if (i != 1) {
            Validate.inclusiveBetween(1L, 2147483647L, i, "Invalid default frame time");
        }

        if (jsonObject.has("frames")) {
            try {
                JsonArray jsonArray = GsonHelper.getAsJsonArray(jsonObject, "frames");

                for (int j = 0; j < jsonArray.size(); j++) {
                    JsonElement jsonElement = jsonArray.get(j);
                    AnimationFrame animationFrame = this.getFrame(j, jsonElement);
                    if (animationFrame != null) {
                        builder.add(animationFrame);
                    }
                }
            } catch (ClassCastException classCastException) {
                throw new JsonParseException("Invalid animation->frames: expected array, was " + jsonObject.get("frames"), classCastException);
            }
        }

        int k = GsonHelper.getAsInt(jsonObject, "width", -1);
        int l = GsonHelper.getAsInt(jsonObject, "height", -1);
        if (k != -1) {
            Validate.inclusiveBetween(1L, 2147483647L, k, "Invalid width");
        }

        if (l != -1) {
            Validate.inclusiveBetween(1L, 2147483647L, l, "Invalid height");
        }

        boolean bl = GsonHelper.getAsBoolean(jsonObject, "interpolate", false);
        return new AnimationMetadataSection(builder.build(), k, l, i, bl);
    }

    @Nullable
    private AnimationFrame getFrame(int i, JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            return new AnimationFrame(GsonHelper.convertToInt(jsonElement, "frames[" + i + "]"));
        }

        if (jsonElement.isJsonObject()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "frames[" + i + "]");
            int j = GsonHelper.getAsInt(jsonObject, "time", -1);
            if (jsonObject.has("time")) {
                Validate.inclusiveBetween(1L, 2147483647L, j, "Invalid frame time");
            }

            int k = GsonHelper.getAsInt(jsonObject, "index");
            Validate.inclusiveBetween(0L, 2147483647L, k, "Invalid frame index");
            return new AnimationFrame(k, j);
        } else {
            return null;
        }
    }

    @Override
    public String getMetadataSectionName() {
        return "animation";
    }
}

