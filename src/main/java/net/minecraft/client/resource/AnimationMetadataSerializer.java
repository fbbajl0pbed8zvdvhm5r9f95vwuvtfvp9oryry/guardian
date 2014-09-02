package net.minecraft.client.resource;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.util.JsonHelper;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class AnimationMetadataSerializer extends ResourceMetadataSerializer implements JsonSerializer {
    public AnimationMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        ArrayList var4 = Lists.newArrayList();
        JsonObject var5 = JsonHelper.asObject(var1, "metadata section");
        int var6 = JsonHelper.getInt(var5, "frametime", 1);
        if (var6 != 1) {
            Validate.inclusiveBetween(1L, 2147483647L, var6, "Invalid default frame time");
        }

        if (var5.has("frames")) {
            try {
                JsonArray var7 = JsonHelper.getArray(var5, "frames");

                for (int var8 = 0; var8 < var7.size(); var8++) {
                    JsonElement var9 = var7.get(var8);
                    AnimationFrameResourceMetadata var10 = this.method_7048(var8, var9);
                    if (var10 != null) {
                        var4.add(var10);
                    }
                }
            } catch (ClassCastException var11) {
                throw new JsonParseException("Invalid animation->frames: expected array, was " + var5.get("frames"), var11);
            }
        }

        int var12 = JsonHelper.getInt(var5, "width", -1);
        int var13 = JsonHelper.getInt(var5, "height", -1);
        if (var12 != -1) {
            Validate.inclusiveBetween(1L, 2147483647L, var12, "Invalid width");
        }

        if (var13 != -1) {
            Validate.inclusiveBetween(1L, 2147483647L, var13, "Invalid height");
        }

        boolean var14 = JsonHelper.getBoolean(var5, "interpolate", false);
        return new AnimationMetadata(var4, var12, var13, var6, var14);
    }

    private AnimationFrameResourceMetadata method_7048(int var1, JsonElement var2) {
        if (var2.isJsonPrimitive()) {
            return new AnimationFrameResourceMetadata(JsonHelper.asInt(var2, "frames[" + var1 + "]"));
        }

        if (var2.isJsonObject()) {
            JsonObject var3 = JsonHelper.asObject(var2, "frames[" + var1 + "]");
            int var4 = JsonHelper.getInt(var3, "time", -1);
            if (var3.has("time")) {
                Validate.inclusiveBetween(1L, 2147483647L, var4, "Invalid frame time");
            }

            int var5 = JsonHelper.getInt(var3, "index");
            Validate.inclusiveBetween(0L, 2147483647L, var5, "Invalid frame index");
            return new AnimationFrameResourceMetadata(var5, var4);
        } else {
            return null;
        }
    }

    public JsonElement serialize(AnimationMetadata var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("frametime", var1.getTime());
        if (var1.getWidth() != -1) {
            var4.addProperty("width", var1.getWidth());
        }

        if (var1.getHeight() != -1) {
            var4.addProperty("height", var1.getHeight());
        }

        if (var1.getMetadataListSize() > 0) {
            JsonArray var5 = new JsonArray();

            for (int var6 = 0; var6 < var1.getMetadataListSize(); var6++) {
                if (var1.method_5964(var6)) {
                    JsonObject var7 = new JsonObject();
                    var7.addProperty("index", var1.getIndex(var6));
                    var7.addProperty("time", var1.getTime(var6));
                    var5.add(var7);
                } else {
                    var5.add(new JsonPrimitive(var1.getIndex(var6)));
                }
            }

            var4.add("frames", var5);
        }

        return var4;
    }

    @Override
    public String getName() {
        return "animation";
    }
}

