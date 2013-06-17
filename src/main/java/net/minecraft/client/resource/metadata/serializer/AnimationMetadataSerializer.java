package net.minecraft.client.resource.metadata.serializer;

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
import net.minecraft.client.resource.metadata.AnimationFrame;
import net.minecraft.client.resource.metadata.AnimationMetadata;

@Environment(EnvType.CLIENT)
public class AnimationMetadataSerializer extends AbstractResourceMetadataSerializer implements JsonSerializer {
    public AnimationMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        ArrayList var4 = Lists.newArrayList();
        JsonObject var5 = (JsonObject)var1;
        int var6 = this.getIntOrDefault(var5.get("frametime"), "frametime", 1, 1, Integer.MAX_VALUE);
        if (var5.has("frames")) {
            try {
                JsonArray var7 = var5.getAsJsonArray("frames");

                for (int var8 = 0; var8 < var7.size(); var8++) {
                    JsonElement var9 = var7.get(var8);
                    AnimationFrame var10 = this.deserializeFrame(var8, var9);
                    if (var10 != null) {
                        var4.add(var10);
                    }
                }
            } catch (ClassCastException var11) {
                throw new JsonParseException("Invalid animation->frames: expected array, was " + var5.get("frames"), var11);
            }
        }

        int var12 = this.getIntOrDefault(var5.get("width"), "width", -1, 1, Integer.MAX_VALUE);
        int var13 = this.getIntOrDefault(var5.get("height"), "height", -1, 1, Integer.MAX_VALUE);
        return new AnimationMetadata(var4, var12, var13, var6);
    }

    private AnimationFrame deserializeFrame(int var1, JsonElement var2) {
        if (var2.isJsonPrimitive()) {
            try {
                return new AnimationFrame(var2.getAsInt());
            } catch (NumberFormatException var6) {
                throw new JsonParseException("Invalid animation->frames->" + var1 + ": expected number, was " + var2, var6);
            }
        } else if (var2.isJsonObject()) {
            JsonObject var3 = var2.getAsJsonObject();
            int var4 = this.getIntOrDefault(var3.get("time"), "frames->" + var1 + "->time", -1, 1, Integer.MAX_VALUE);
            int var5 = this.getIntOrDefault(var3.get("index"), "frames->" + var1 + "->index", null, 0, Integer.MAX_VALUE);
            return new AnimationFrame(var5, var4);
        } else {
            return null;
        }
    }

    public JsonElement serialize(AnimationMetadata var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("frametime", var1.getDefaultFrameTime());
        if (var1.getFrameWidth() != -1) {
            var4.addProperty("width", var1.getFrameWidth());
        }

        if (var1.getFrameHeight() != -1) {
            var4.addProperty("height", var1.getFrameHeight());
        }

        if (var1.getFrameCount() > 0) {
            JsonArray var5 = new JsonArray();

            for (int var6 = 0; var6 < var1.getFrameCount(); var6++) {
                if (var1.hasFrameTime(var6)) {
                    JsonObject var7 = new JsonObject();
                    var7.addProperty("index", var1.getFrameIndex(var6));
                    var7.addProperty("time", var1.getFrameTime(var6));
                    var5.add(var7);
                } else {
                    var5.add(new JsonPrimitive(var1.getFrameIndex(var6)));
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

