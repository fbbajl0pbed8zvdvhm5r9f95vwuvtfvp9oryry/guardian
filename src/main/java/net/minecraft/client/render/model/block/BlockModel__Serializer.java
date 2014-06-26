package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class BlockModel__Serializer implements JsonDeserializer {
    public BlockModel deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        List var5 = this.deserializeElements(var3, var4);
        String var6 = this.getParentName(var4);
        boolean var7 = StringUtils.isEmpty(var6);
        boolean var8 = var5.isEmpty();
        if (var8 && var7) {
            throw new JsonParseException("BlockModel requires either elements or parent, found neither");
        }

        if (!var7 && !var8) {
            throw new JsonParseException("BlockModel requires either elements or parent, found both");
        }

        Map var9 = this.deserializeTextures(var4);
        boolean var10 = this.getAmbientOcclusion(var4);
        ModelTransformations var11 = ModelTransformations.NONE;
        if (var4.has("display")) {
            JsonObject var12 = JsonUtils.getJsonObject(var4, "display");
            var11 = var3.deserialize(var12, ModelTransformations.class);
        }

        return var8 ? new BlockModel(new Identifier(var6), var9, var10, true, var11) : new BlockModel(var5, var9, var10, true, var11);
    }

    private Map deserializeTextures(JsonObject var1) {
        HashMap var2 = Maps.newHashMap();
        if (var1.has("textures")) {
            JsonObject var3 = var1.getAsJsonObject("textures");

            for (Entry var5 : var3.entrySet()) {
                var2.put(var5.getKey(), ((JsonElement)var5.getValue()).getAsString());
            }
        }

        return var2;
    }

    private String getParentName(JsonObject var1) {
        return JsonUtils.getStringOrDefault(var1, "parent", "");
    }

    protected boolean getAmbientOcclusion(JsonObject var1) {
        return JsonUtils.getBooleanOrDefault(var1, "ambientocclusion", true);
    }

    protected List deserializeElements(JsonDeserializationContext var1, JsonObject var2) {
        ArrayList var3 = Lists.newArrayList();
        if (var2.has("elements")) {
            for (JsonElement var5 : JsonUtils.getJsonArray(var2, "elements")) {
                var3.add((BlockElement)var1.deserialize(var5, BlockElement.class));
            }
        }

        return var3;
    }
}

