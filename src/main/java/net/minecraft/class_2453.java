package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Variant;
import net.minecraft.client.render.model.ModelRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

@Environment(EnvType.CLIENT)
public class class_2453 implements JsonDeserializer {
    public Variant deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        String var5 = this.method_10041(var4);
        ModelRotation var6 = this.method_10039(var4);
        boolean var7 = this.method_10043(var4);
        int var8 = this.method_10042(var4);
        return new Variant(this.method_10040(var5), var6, var7, var8);
    }

    private Identifier method_10040(String var1) {
        Identifier var2 = new Identifier(var1);
        return new Identifier(var2.getNamespace(), "block/" + var2.getPath());
    }

    private boolean method_10043(JsonObject var1) {
        return JsonHelper.getBoolean(var1, "uvlock", false);
    }

    protected ModelRotation method_10039(JsonObject var1) {
        int var2 = JsonHelper.getInt(var1, "x", 0);
        int var3 = JsonHelper.getInt(var1, "y", 0);
        ModelRotation var4 = ModelRotation.get(var2, var3);
        if (var4 == null) {
            throw new JsonParseException("Invalid BlockModelRotation x: " + var2 + ", y: " + var3);
        } else {
            return var4;
        }
    }

    protected String method_10041(JsonObject var1) {
        return JsonHelper.getString(var1, "model");
    }

    protected int method_10042(JsonObject var1) {
        return JsonHelper.getInt(var1, "weight", 1);
    }
}

