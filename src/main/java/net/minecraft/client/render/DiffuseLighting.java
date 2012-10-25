package net.minecraft.client.render;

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
    private static final Vec3d field_5040 = Vec3d.fromXYZ(0.2F, 1.0, -0.7F).normalize();
    private static final Vec3d field_5041 = Vec3d.fromXYZ(-0.2F, 1.0, 0.7F).normalize();

    public static void disable() {
        GL11.glDisable(2896);
        GL11.glDisable(16384);
        GL11.glDisable(16385);
        GL11.glDisable(2903);
    }

    public static void enableNormally() {
        GL11.glEnable(2896);
        GL11.glEnable(16384);
        GL11.glEnable(16385);
        GL11.glEnable(2903);
        GL11.glColorMaterial(1032, 5634);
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
        GL11.glShadeModel(7424);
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
        GL11.glPushMatrix();
        GL11.glRotatef(-30.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(165.0F, 1.0F, 0.0F, 0.0F);
        enableNormally();
        GL11.glPopMatrix();
    }
}

