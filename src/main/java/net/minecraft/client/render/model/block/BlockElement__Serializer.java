package net.minecraft.client.render.model.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Map.Entry;
import javax.vecmath.Vector3d;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;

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
        } catch (NumberFormatException var18) {
            throw new JsonParseException("Bad number found in '" + (var9 == null ? "from" : "to") + "' array.", var18);
        }

        JsonArray var11 = JsonUtils.getJsonArrayOrDefault(var4, "rotation", null);
        Vector3d var12 = new Vector3d();
        Vector3d var13 = new Vector3d(1.0, 1.0, 1.0);
        boolean var14 = JsonUtils.getBooleanOrDefault(var4, "rescaleRotation", false);
        if (var11 != null) {
            if (var11.size() != 3) {
                throw new JsonParseException("Invalid 'rotation' array, expected 3 elements and got " + var11.size());
            }

            var12.x = var11.get(0).getAsFloat();
            if (var12.x != 0.0 && Math.abs(var12.x) != 45.0 && Math.abs(var12.x) != 22.5) {
                throw new JsonParseException("Invalid x rotation angle, expected one of [0, 22.5, -22.5, 45, -45] and got " + var12.x);
            }

            var12.y = var11.get(1).getAsFloat();
            if (var12.y != 0.0 && Math.abs(var12.y) != 45.0 && Math.abs(var12.y) != 22.5) {
                throw new JsonParseException("Invalid y rotation angle, expected one of [0, 22.5, -22.5, 45, -45] and got " + var12.y);
            }

            var12.z = var11.get(2).getAsFloat();
            if (var12.z != 0.0 && Math.abs(var12.z) != 45.0 && Math.abs(var12.z) != 22.5) {
                throw new JsonParseException("Invalid z rotation angle, expected one of [0, 22.5, -22.5, 45, -45] and got " + var12.z);
            }

            int var15 = 0;
            double var16 = 0.0;
            if (var12.x != 0.0) {
                var16 = var12.x;
                var13.set(0.0, 1.0, 1.0);
                var15++;
            }

            if (var12.y != 0.0) {
                var16 = var12.y;
                var13.set(1.0, 0.0, 1.0);
                var15++;
            }

            if (var12.z != 0.0) {
                var16 = var12.z;
                var13.set(1.0, 1.0, 0.0);
                var15++;
            }

            if (var15 != 1) {
                throw new JsonParseException("Invalid rotation angle of [" + var12.x + ", " + var12.y + ", " + var12.z + "], only one axis can be non-zero.");
            }

            if (var14) {
                if (Math.abs(var16) == 22.5) {
                    var13.scale(0.0824);
                } else {
                    var13.scale(0.4142);
                }

                var13.add(new Vector3d(1.0, 1.0, 1.0));
            } else {
                var13.set(new Vector3d(1.0, 1.0, 1.0));
            }
        }

        JsonArray var19 = JsonUtils.getJsonArrayOrDefault(var4, "origin", null);
        Vector3d var20 = new Vector3d(0.5, 0.5, 0.5);
        if (var19 != null) {
            if (var19.size() != 3) {
                throw new JsonParseException("Invalid 'origin' array, expected 3 elements and got " + var19.size());
            }

            var20.x = var19.get(0).getAsDouble() / 16.0;
            var20.y = var19.get(1).getAsDouble() / 16.0;
            var20.z = var19.get(2).getAsDouble() / 16.0;
        }

        switch (var6) {
            case CUBE:
                return this.deserializeCubeElement(var4, var9, var10, var20, var12, var13, var3);
            case PLANE:
                return this.deserializePlaneElement(var4, var9, var10, var20, var12, var13, var3);
            default:
                throw new JsonParseException("Unknown element type: " + var6.getKey());
        }
    }

    private CubeElement deserializeCubeElement(
        JsonObject var1, Vector3f var2, Vector3f var3, Vector3d var4, Vector3d var5, Vector3d var6, JsonDeserializationContext var7
    ) {
        int var8 = BlockModelElementType.CUBE.getFaceCount();
        boolean var9 = JsonUtils.getBooleanOrDefault(var1, "shade", true);
        JsonObject var10 = JsonUtils.getJsonObject(var1, "faceData");
        BlockElementFace[] var11 = new BlockElementFace[var8];
        boolean var12 = false;

        for (Entry var14 : var10.entrySet()) {
            Direction var15 = Direction.byKey((String)var14.getKey());
            if (var15 == null) {
                throw new JsonParseException("Unknown facing: " + (String)var14.getKey());
            }

            var11[var15.getId()] = var7.deserialize((JsonElement)var14.getValue(), BlockElementFace.class);
            var12 = true;
        }

        if (!var12) {
            throw new JsonParseException("Expected to find at least one element of face data, but found none.");
        } else {
            return new CubeElement(var2, var3, var4, var5, var6, var11, var9);
        }
    }

    private BlockElement deserializePlaneElement(
        JsonObject var1, Vector3f var2, Vector3f var3, Vector3d var4, Vector3d var5, Vector3d var6, JsonDeserializationContext var7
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

