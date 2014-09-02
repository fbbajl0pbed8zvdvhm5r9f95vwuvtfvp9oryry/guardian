package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DiffuseLighting {
    private static FloatBuffer field_910 = GlAllocationUtils.allocateFloatBuffer(16);
    private static final Vec3d field_5040 = new Vec3d(0.2F, 1.0, -0.7F).normalize();
    private static final Vec3d field_5041 = new Vec3d(-0.2F, 1.0, 0.7F).normalize();

    public static void disable() {
        GlStateManager.disableLighting();
        GlStateManager.disableLight(0);
        GlStateManager.disableLight(1);
        GlStateManager.disableColorMaterial();
    }

    public static void enableNormally() {
        GlStateManager.enableLighting();
        GlStateManager.enableLight(0);
        GlStateManager.enableLight(1);
        GlStateManager.enableColorMaterial();
        GlStateManager.colorMaterial(1032, 5634);
        float var0 = 0.4F;
        float var1 = 0.6F;
        float var2 = 0.0F;
        GL11.glLight(16384, 4611, method_844(field_5040.x, field_5040.y, field_5040.z, 0.0));
        GL11.glLight(16384, 4609, method_845(var1, var1, var1, 1.0F));
        GL11.glLight(16384, 4608, method_845(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(16384, 4610, method_845(var2, var2, var2, 1.0F));
        GL11.glLight(16385, 4611, method_844(field_5041.x, field_5041.y, field_5041.z, 0.0));
        GL11.glLight(16385, 4609, method_845(var1, var1, var1, 1.0F));
        GL11.glLight(16385, 4608, method_845(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(16385, 4610, method_845(var2, var2, var2, 1.0F));
        GlStateManager.shadeModel(7424);
        GL11.glLightModel(2899, method_845(var0, var0, var0, 1.0F));
    }

    private static FloatBuffer method_844(double var0, double var2, double var4, double var6) {
        return method_845((float)var0, (float)var2, (float)var4, (float)var6);
    }

    private static FloatBuffer method_845(float var0, float var1, float var2, float var3) {
        ((Buffer)field_910).clear();
        field_910.put(var0).put(var1).put(var2).put(var3);
        ((Buffer)field_910).flip();
        return field_910;
    }

    public static void enable() {
        GlStateManager.pushMatrix();
        GlStateManager.rotate(-30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(165.0F, 1.0F, 0.0F, 0.0F);
        enableNormally();
        GlStateManager.popMatrix();
    }
}

