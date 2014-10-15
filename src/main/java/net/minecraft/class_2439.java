package net.minecraft;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.json.ModelElement;
import net.minecraft.client.render.model.json.ModelElementFace;
import net.minecraft.client.render.model.json.ModelRotation;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
class class_2439 implements JsonDeserializer {
    public ModelElement deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Vector3f var5 = this.method_9994(var4);
        Vector3f var6 = this.method_9993(var4);
        ModelRotation var7 = this.method_9987(var4);
        Map var8 = this.method_9985(var3, var4);
        if (var4.has("shade") && !JsonHelper.hasBoolean(var4, "shade")) {
            throw new JsonParseException("Expected shade to be a Boolean");
        }

        boolean var9 = JsonHelper.getBoolean(var4, "shade", true);
        return new ModelElement(var5, var6, var8, var7, var9);
    }

    private ModelRotation method_9987(JsonObject var1) {
        ModelRotation var2 = null;
        if (var1.has("rotation")) {
            JsonObject var3 = JsonHelper.getObject(var1, "rotation");
            Vector3f var4 = this.method_9988(var3, "origin");
            var4.scale(0.0625F);
            class_2558 var5 = this.method_9992(var3);
            float var6 = this.method_9991(var3);
            boolean var7 = JsonHelper.getBoolean(var3, "rescale", false);
            var2 = new ModelRotation(var4, var5, var6, var7);
        }

        return var2;
    }

    private float method_9991(JsonObject var1) {
        float var2 = JsonHelper.getFloat(var1, "angle");
        if (var2 != 0.0F && MathHelper.abs(var2) != 22.5F && MathHelper.abs(var2) != 45.0F) {
            throw new JsonParseException("Invalid rotation " + var2 + " found, only -45/-22.5/0/22.5/45 allowed");
        } else {
            return var2;
        }
    }

    private class_2558 method_9992(JsonObject var1) {
        String var2 = JsonHelper.getString(var1, "axis");
        class_2558 var3 = class_2558.method_10544(var2.toLowerCase());
        if (var3 == null) {
            throw new JsonParseException("Invalid rotation axis: " + var2);
        } else {
            return var3;
        }
    }

    private Map method_9985(JsonDeserializationContext var1, JsonObject var2) {
        Map var3 = this.method_9990(var1, var2);
        if (var3.isEmpty()) {
            throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
        } else {
            return var3;
        }
    }

    private Map method_9990(JsonDeserializationContext var1, JsonObject var2) {
        EnumMap var3 = Maps.newEnumMap(Direction.class);
        JsonObject var4 = JsonHelper.getObject(var2, "faces");

        for (Entry var6 : var4.entrySet()) {
            Direction var7 = this.method_9989((String)var6.getKey());
            var3.put(var7, (ModelElementFace)var1.deserialize((JsonElement)var6.getValue(), ModelElementFace.class));
        }

        return var3;
    }

    private Direction method_9989(String var1) {
        Direction var2 = Direction.byName(var1);
        if (var2 == null) {
            throw new JsonParseException("Unknown facing: " + var1);
        } else {
            return var2;
        }
    }

    private Vector3f method_9993(JsonObject var1) {
        Vector3f var2 = this.method_9988(var1, "to");
        if (!(var2.x < -16.0F) && !(var2.y < -16.0F) && !(var2.z < -16.0F) && !(var2.x > 32.0F) && !(var2.y > 32.0F) && !(var2.z > 32.0F)) {
            return var2;
        } else {
            throw new JsonParseException("'to' specifier exceeds the allowed boundaries: " + var2);
        }
    }

    private Vector3f method_9994(JsonObject var1) {
        Vector3f var2 = this.method_9988(var1, "from");
        if (!(var2.x < -16.0F) && !(var2.y < -16.0F) && !(var2.z < -16.0F) && !(var2.x > 32.0F) && !(var2.y > 32.0F) && !(var2.z > 32.0F)) {
            return var2;
        } else {
            throw new JsonParseException("'from' specifier exceeds the allowed boundaries: " + var2);
        }
    }

    private Vector3f method_9988(JsonObject var1, String var2) {
        JsonArray var3 = JsonHelper.getArray(var1, var2);
        if (var3.size() != 3) {
            throw new JsonParseException("Expected 3 " + var2 + " values, found: " + var3.size());
        }

        float[] var4 = new float[3];

        for (int var5 = 0; var5 < var4.length; var5++) {
            var4[var5] = JsonHelper.asFloat(var3.get(var5), var2 + "[" + var5 + "]");
        }

        return new Vector3f(var4[0], var4[1], var4[2]);
    }
}

