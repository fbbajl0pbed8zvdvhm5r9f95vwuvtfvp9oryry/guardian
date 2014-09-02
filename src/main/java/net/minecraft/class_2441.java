package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.ModelElementFace;
import net.minecraft.client.render.model.json.ModelElementTexture;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class class_2441 implements JsonDeserializer {
    public ModelElementFace deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Direction var5 = this.method_9998(var4);
        int var6 = this.method_9996(var4);
        String var7 = this.method_9997(var4);
        ModelElementTexture var8 = var3.deserialize(var4, ModelElementTexture.class);
        return new ModelElementFace(var5, var6, var7, var8);
    }

    protected int method_9996(JsonObject var1) {
        return JsonHelper.getInt(var1, "tintindex", -1);
    }

    private String method_9997(JsonObject var1) {
        return JsonHelper.getString(var1, "texture");
    }

    private Direction method_9998(JsonObject var1) {
        String var2 = JsonHelper.getString(var1, "cullface", "");
        return Direction.byName(var2);
    }
}

