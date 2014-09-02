package net.minecraft;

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
import net.minecraft.client.render.model.json.BlockModel;
import net.minecraft.client.render.model.json.ModelElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class class_2447 implements JsonDeserializer {
    public BlockModel deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        List var5 = this.method_10024(var3, var4);
        String var6 = this.method_10028(var4);
        boolean var7 = StringUtils.isEmpty(var6);
        boolean var8 = var5.isEmpty();
        if (var8 && var7) {
            throw new JsonParseException("BlockModel requires either elements or parent, found neither");
        }

        if (!var7 && !var8) {
            throw new JsonParseException("BlockModel requires either elements or parent, found both");
        }

        Map var9 = this.method_10027(var4);
        boolean var10 = this.method_10026(var4);
        class_4801 var11 = class_4801.field_22372;
        if (var4.has("display")) {
            JsonObject var12 = JsonHelper.getObject(var4, "display");
            var11 = var3.deserialize(var12, class_4801.class);
        }

        return var8 ? new BlockModel(new Identifier(var6), var9, var10, true, var11) : new BlockModel(var5, var9, var10, true, var11);
    }

    private Map method_10027(JsonObject var1) {
        HashMap var2 = Maps.newHashMap();
        if (var1.has("textures")) {
            JsonObject var3 = var1.getAsJsonObject("textures");

            for (Entry var5 : var3.entrySet()) {
                var2.put(var5.getKey(), ((JsonElement)var5.getValue()).getAsString());
            }
        }

        return var2;
    }

    private String method_10028(JsonObject var1) {
        return JsonHelper.getString(var1, "parent", "");
    }

    protected boolean method_10026(JsonObject var1) {
        return JsonHelper.getBoolean(var1, "ambientocclusion", true);
    }

    protected List method_10024(JsonDeserializationContext var1, JsonObject var2) {
        ArrayList var3 = Lists.newArrayList();
        if (var2.has("elements")) {
            for (JsonElement var5 : JsonHelper.getArray(var2, "elements")) {
                var3.add((ModelElement)var1.deserialize(var5, ModelElement.class));
            }
        }

        return var3;
    }
}

