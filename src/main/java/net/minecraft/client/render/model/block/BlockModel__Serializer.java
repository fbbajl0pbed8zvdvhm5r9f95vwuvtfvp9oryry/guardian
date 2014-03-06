package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModel__Serializer implements JsonDeserializer {
    public static final Vector3f DEFAULT_TRANSLATION = new Vector3f(0.0F, 0.0F, 0.0F);
    public static final Vector3f DEFAULT_ORIGIN = new Vector3f(0.5F, 0.5F, 0.5F);
    public static final Vector3f DEFAULT_ROTATION = new Vector3f(0.0F, 0.0F, 0.0F);

    public BlockModel deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        if (!var4.has("elements")) {
            if (var4.has("inheritFrom")) {
                String var17 = JsonUtils.getString(var4, "inheritFrom");
                JsonArray var18 = JsonUtils.getJsonArrayOrDefault(var4, "translation", null);
                Vector3f var19 = new Vector3f(DEFAULT_TRANSLATION);
                label47:
                if (var18 == null) {
                    JsonArray var20 = JsonUtils.getJsonArrayOrDefault(var4, "rotationOrigin", null);
                    Vector3f var21 = new Vector3f(DEFAULT_ORIGIN);
                    label42:
                    if (var20 == null) {
                        JsonArray var22 = JsonUtils.getJsonArrayOrDefault(var4, "rotation", null);
                        Vector3f var23 = new Vector3f(DEFAULT_ROTATION);
                        if (var22 == null) {
                            return new BlockModel(var17, var19, var21, var23);
                        }

                        if (var22.size() != 3) {
                            throw new JsonParseException("Invalid 'rotation' array, expected 3 elements and got " + var22.size());
                        }

                        try {
                            var23.set(var22.get(0).getAsFloat(), var22.get(1).getAsFloat(), var22.get(2).getAsFloat());
                            return new BlockModel(var17, var19, var21, var23);
                        } catch (NumberFormatException var14) {
                            throw new JsonParseException("Bad number found in 'rotation' array.", var14);
                        }
                    } else {
                        if (var20.size() != 3) {
                            throw new JsonParseException("Invalid 'rotationOrigin' array, expected 3 elements and got " + var20.size());
                        }

                        try {
                            var21.set(var20.get(0).getAsFloat(), var20.get(1).getAsFloat(), var20.get(2).getAsFloat());
                            var21.scale(0.0625F);
                            break label42;
                        } catch (NumberFormatException var15) {
                            throw new JsonParseException("Bad number found in 'rotationOrigin' array.", var15);
                        }
                    }
                } else {
                    if (var18.size() != 3) {
                        throw new JsonParseException("Invalid 'translation' array, expected 3 elements and got " + var18.size());
                    }

                    try {
                        var19.set(var18.get(0).getAsFloat(), var18.get(1).getAsFloat(), var18.get(2).getAsFloat());
                        var19.scale(0.0625F);
                        break label47;
                    } catch (NumberFormatException var16) {
                        throw new JsonParseException("Bad number found in 'translation' array.", var16);
                    }
                }
            } else {
                throw new JsonParseException("Invalid model could neither find a list of elements nor a model name from which to inherit.");
            }
        } else {
            boolean var5 = JsonUtils.getBooleanOrDefault(var4, "useAmbientOcclusion", true);
            boolean var6 = JsonUtils.getBooleanOrDefault(var4, "randomOffsetX", false);
            boolean var7 = JsonUtils.getBooleanOrDefault(var4, "randomOffsetY", false);
            boolean var8 = JsonUtils.getBooleanOrDefault(var4, "randomOffsetZ", false);
            boolean var9 = JsonUtils.getBooleanOrDefault(var4, "inventoryRender3D", true);
            JsonArray var10 = JsonUtils.getJsonArray(var4, "elements");
            ArrayList var11 = Lists.newArrayList();

            for (JsonElement var13 : var10) {
                var11.add((BlockElement)var3.deserialize(var13, BlockElement.class));
            }

            return new BlockModel(var5, var6, var7, var8, var9, var11);
        }
    }
}

