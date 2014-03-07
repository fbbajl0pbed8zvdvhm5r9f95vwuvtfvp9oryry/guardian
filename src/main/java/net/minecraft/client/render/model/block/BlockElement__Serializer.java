package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Map.Entry;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BlockElement__Serializer implements JsonDeserializer {
    public BlockElement deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        String var5 = JsonUtils.getString(var4, "type");
        BlockModelElementType var6 = BlockModelElementType.byKey(var5);
        if (var6 == null) {
            throw new JsonParseException("Invalid block element type -> '" + var5 + "'");
        }

        JsonArray var7 = JsonUtils.getJsonArray(var4, "from");
        if (var7.size() != 3) {
            throw new JsonParseException("Invalid 'from' array, expected 3 elements and got " + var7.size());
        }

        JsonArray var8 = JsonUtils.getJsonArray(var4, "to");
        if (var8.size() != 3) {
            throw new JsonParseException("Invalid 'to' array, expected 3 elements and got " + var8.size());
        }

        Vector3f var9 = null;

        Vector3f var10;
        try {
            var9 = new Vector3f(var7.get(0).getAsFloat(), var7.get(1).getAsFloat(), var7.get(2).getAsFloat());
            var10 = new Vector3f(var8.get(0).getAsFloat(), var8.get(1).getAsFloat(), var8.get(2).getAsFloat());
        } catch (NumberFormatException var17) {
            throw new JsonParseException("Bad number found in '" + (var9 == null ? "from" : "to") + "' array.", var17);
        }

        JsonArray var11 = JsonUtils.getJsonArrayOrDefault(var4, "rotation", null);
        Vector3f var12 = new Vector3f();
        Vector3f var13 = new Vector3f(1.0F, 1.0F, 1.0F);
        boolean var14 = JsonUtils.getBooleanOrDefault(var4, "rescaleRotation", false);
        if (var11 != null) {
            if (var11.size() != 3) {
                throw new JsonParseException("Invalid 'rotation' array, expected 3 elements and got " + var11.size());
            }

            var12.x = var11.get(0).getAsFloat();
            if (var12.x != 0.0F && MathHelper.abs(var12.x) != 45.0F && MathHelper.abs(var12.x) != 22.5F) {
                throw new JsonParseException("Invalid x rotation angle, expected one of [0, 22.5, -22.5, 45, -45] and got " + var12.x);
            }

            var12.y = var11.get(1).getAsFloat();
            if (var12.y != 0.0F && MathHelper.abs(var12.y) != 45.0F && MathHelper.abs(var12.y) != 22.5F) {
                throw new JsonParseException("Invalid y rotation angle, expected one of [0, 22.5, -22.5, 45, -45] and got " + var12.y);
            }

            var12.z = var11.get(2).getAsFloat();
            if (var12.z != 0.0F && MathHelper.abs(var12.z) != 45.0F && MathHelper.abs(var12.z) != 22.5F) {
                throw new JsonParseException("Invalid z rotation angle, expected one of [0, 22.5, -22.5, 45, -45] and got " + var12.z);
            }

            int var15 = 0;
            float var16 = 0.0F;
            if (var12.x != 0.0F) {
                var16 = var12.x;
                var13.set(0.0F, 1.0F, 1.0F);
                var15++;
            }

            if (var12.y != 0.0F) {
                var16 = var12.y;
                var13.set(1.0F, 0.0F, 1.0F);
                var15++;
            }

            if (var12.z != 0.0F) {
                var16 = var12.z;
                var13.set(1.0F, 1.0F, 0.0F);
                var15++;
            }

            if (var15 != 1) {
                throw new JsonParseException("Invalid rotation angle of [" + var12.x + ", " + var12.y + ", " + var12.z + "], only one axis can be non-zero.");
            }

            if (var14) {
                if (MathHelper.abs(var16) == 22.5F) {
                    var13.scale(0.0824F);
                } else {
                    var13.scale(0.4142F);
                }

                var13.add(new Vector3f(1.0F, 1.0F, 1.0F));
            } else {
                var13.set(new Vector3f(1.0F, 1.0F, 1.0F));
            }
        }

        JsonArray var18 = JsonUtils.getJsonArrayOrDefault(var4, "origin", null);
        Vector3f var19 = new Vector3f(0.5F, 0.5F, 0.5F);
        if (var18 != null) {
            if (var18.size() != 3) {
                throw new JsonParseException("Invalid 'origin' array, expected 3 elements and got " + var18.size());
            }

            var19.x = var18.get(0).getAsFloat() / 16.0F;
            var19.y = var18.get(1).getAsFloat() / 16.0F;
            var19.z = var18.get(2).getAsFloat() / 16.0F;
        }

        switch (var6) {
            case CUBE:
                return this.deserializeCubeElement(var4, var9, var10, var19, var12, var13, var3);
            case PLANE:
                return this.deserializePlaneElement(var4, var9, var10, var19, var12, var13, var3);
            default:
                throw new JsonParseException("Unknown element type: " + var6.getKey());
        }
    }

    private CubeElement deserializeCubeElement(
        JsonObject var1, Vector3f var2, Vector3f var3, Vector3f var4, Vector3f var5, Vector3f var6, JsonDeserializationContext var7
    ) {
        int var8 = BlockModelElementType.CUBE.getFaceCount();
        boolean var9 = JsonUtils.getBooleanOrDefault(var1, "shade", true);
        JsonObject var10 = JsonUtils.getJsonObject(var1, "faceData");
        BlockElementFace[] var11 = new BlockElementFace[var8];

        for (Entry var13 : var10.entrySet()) {
            Direction var14 = Direction.byKey((String)var13.getKey());
            if (var14 == null) {
                throw new JsonParseException("Unknown facing: " + (String)var13.getKey());
            }

            var11[var14.getId()] = var7.deserialize((JsonElement)var13.getValue(), BlockElementFace.class);
        }

        return new CubeElement(var2, var3, var4, var5, var6, var11, var9);
    }

    private BlockElement deserializePlaneElement(
        JsonObject var1, Vector3f var2, Vector3f var3, Vector3f var4, Vector3f var5, Vector3f var6, JsonDeserializationContext var7
    ) {
        int var8 = 0;
        if (var2.x == var3.x) {
            var8++;
        }

        if (var2.y == var3.y) {
            var8++;
        }

        if (var2.z == var3.z) {
            var8++;
        }

        if (var8 != 1) {
            throw new JsonParseException("Invalid plane bounds, expected axis-aligned bounds but got bounds with " + var8 + " axes equal.");
        } else {
            float var9 = JsonUtils.getFloatOrDefault(var1, "shade", 1.0F);
            BlockElementFace var10 = var7.deserialize(var1.get("faceData"), BlockElementFace.class);
            boolean var11 = JsonUtils.getBooleanOrDefault(var1, "twoSided", false);
            String var12 = JsonUtils.getStringOrDefault(var1, "facing", "down");
            Direction var13 = Direction.byKey(var12);
            if (var13 == null) {
                throw new JsonParseException("Invalid 'facing' parameter specified: " + var12);
            } else {
                return new PlaneElement(var2, var3, var4, var5, var6, var10, var9, var13, var11);
            }
        }
    }
}

