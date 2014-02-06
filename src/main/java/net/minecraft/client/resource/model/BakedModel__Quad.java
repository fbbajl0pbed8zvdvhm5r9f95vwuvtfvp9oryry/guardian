package net.minecraft.client.resource.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.ByteOrder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BakedModel__Quad {
    private final Direction normal;
    private final float shade;
    private final boolean tint;
    private final boolean overlay;
    private final int[] f_89529337;
    private final int[] f_70976122;

    public BakedModel__Quad(BakedModel var1, JsonObject var2) {
        this.f_25711026 = var1;
        this.f_89529337 = new int[28];
        this.f_70976122 = new int[28];
        String var3 = JsonUtils.getStringOrDefault(var2, "cullFacing", "none").toLowerCase();
        this.normal = Direction.byKey(JsonUtils.getStringOrDefault(var2, "textureFacing", var3).toLowerCase());
        this.shade = JsonUtils.getFloatOrDefault(var2, "shade", 1.0F);
        this.tint = JsonUtils.getBooleanOrDefault(var2, "tint", false);
        this.overlay = JsonUtils.getBooleanOrDefault(var2, "overlay", false);
        JsonArray var4 = JsonUtils.getJsonArray(var2, "vertices");

        for (int var5 = 0; var5 < var4.size(); var5++) {
            this.m_79606308(var4.get(var5).getAsJsonObject(), var5);
        }
    }

    private void m_79606308(JsonObject var1, int var2) {
        int var3 = var2 * 7;

        for (JsonElement var6 : JsonUtils.getJsonArray(var1, "position")) {
            this.f_89529337[var3] = this.f_70976122[var3] = Float.floatToRawIntBits(var6.getAsFloat());
            var3++;
        }

        JsonArray var11 = JsonUtils.getJsonArrayOrDefault(var1, "color", null);
        int[] var12 = new int[4];
        if (var11 == null) {
            int var7 = (int)(this.shade * 255.0F);
            MathHelper.clamp(var7, 0, 255);
            var12[0] = var12[1] = var12[2] = 255;
            var12[3] = 255;
        } else {
            for (int var13 = 0; var13 < 4; var13++) {
                if (var13 >= var11.size()) {
                    var12[var13] = 255;
                } else {
                    var12[var13] = (int)(var11.get(var13).getAsFloat() * 255.0F);
                    MathHelper.clamp(var12[var13], 0, 255);
                }
            }
        }

        if (ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN) {
            this.f_89529337[var3] = this.f_70976122[var3] = var12[3] << 24 | var12[2] << 16 | var12[1] << 8 | var12[0];
        } else {
            this.f_89529337[var3] = this.f_70976122[var3] = var12[0] << 24 | var12[1] << 16 | var12[2] << 8 | var12[3];
        }

        var3++;

        for (JsonElement var9 : JsonUtils.getJsonArray(var1, "texcoord")) {
            this.f_89529337[var3] = this.f_70976122[var3] = Float.floatToRawIntBits(var9.getAsFloat());
            var3++;
        }
    }

    public final int[] m_57809181() {
        return this.f_89529337;
    }

    public final int[] m_74111210() {
        return this.f_70976122;
    }

    public final Direction getNormal() {
        return this.normal;
    }

    public final float m_13911788() {
        return this.shade;
    }

    public boolean hasTint() {
        return this.tint;
    }

    public boolean m_11858252() {
        return this.overlay;
    }
}

