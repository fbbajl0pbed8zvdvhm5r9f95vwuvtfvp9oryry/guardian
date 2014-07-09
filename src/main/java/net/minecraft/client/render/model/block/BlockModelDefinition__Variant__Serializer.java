package net.minecraft.client.render.model.block;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition__Variant__Serializer implements JsonDeserializer {
    public BlockModelDefinition__Variant deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        String var5 = this.deserializePath(var4);
        ModelRotation var6 = this.deserializeRotation(var4);
        boolean var7 = this.deserializeUvLock(var4);
        int var8 = this.deserializeWeight(var4);
        return new BlockModelDefinition__Variant(this.getLocation(var5), var6, var7, var8);
    }

    private Identifier getLocation(String var1) {
        Identifier var2 = new Identifier(var1);
        return new Identifier(var2.getNamespace(), "block/" + var2.getPath());
    }

    private boolean deserializeUvLock(JsonObject var1) {
        return JsonUtils.getBooleanOrDefault(var1, "uvlock", false);
    }

    protected ModelRotation deserializeRotation(JsonObject var1) {
        int var2 = JsonUtils.getIntegerOrDefault(var1, "x", 0);
        int var3 = JsonUtils.getIntegerOrDefault(var1, "y", 0);
        ModelRotation var4 = ModelRotation.by(var2, var3);
        if (var4 == null) {
            throw new JsonParseException("Invalid BlockModelRotation x: " + var2 + ", y: " + var3);
        } else {
            return var4;
        }
    }

    protected String deserializePath(JsonObject var1) {
        return JsonUtils.getString(var1, "model");
    }

    protected int deserializeWeight(JsonObject var1) {
        return JsonUtils.getIntegerOrDefault(var1, "weight", 1);
    }
}

