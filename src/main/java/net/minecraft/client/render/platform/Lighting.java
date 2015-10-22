package net.minecraft.client.render.platform;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class Lighting {
    private static final FloatBuffer BUFFER = MemoryTracker.createFloatBuffer(16);
    private static final Vec3d LIGHT_0 = new Vec3d(0.2F, 1.0, -0.7F).normalize();
    private static final Vec3d LIGHT_1 = new Vec3d(-0.2F, 1.0, 0.7F).normalize();

    public static void turnOff() {
        GlStateManager.disableLighting();
        GlStateManager.disableLight(0);
        GlStateManager.disableLight(1);
        GlStateManager.disableColorMaterial();
    }

    public static void turnOn() {
        GlStateManager.enableLighting();
        GlStateManager.enableLight(0);
        GlStateManager.enableLight(1);
        GlStateManager.enableColorMaterial();
        GlStateManager.colorMaterial(1032, 5634);
        float f = 0.4F;
        float g = 0.6F;
        float h = 0.0F;
        GL11.glLight(16384, 4611, getBuffer(LIGHT_0.x, LIGHT_0.y, LIGHT_0.z, 0.0));
        GL11.glLight(16384, 4609, getBuffer(g, g, g, 1.0F));
        GL11.glLight(16384, 4608, getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(16384, 4610, getBuffer(h, h, h, 1.0F));
        GL11.glLight(16385, 4611, getBuffer(LIGHT_1.x, LIGHT_1.y, LIGHT_1.z, 0.0));
        GL11.glLight(16385, 4609, getBuffer(g, g, g, 1.0F));
        GL11.glLight(16385, 4608, getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
        GL11.glLight(16385, 4610, getBuffer(h, h, h, 1.0F));
        GlStateManager.shadeModel(7424);
        GL11.glLightModel(2899, getBuffer(f, f, f, 1.0F));
    }

    private static FloatBuffer getBuffer(double d, double e, double f, double g) {
        return getBuffer((float)d, (float)e, (float)f, (float)g);
    }

    private static FloatBuffer getBuffer(float f, float g, float h, float i) {
        ((Buffer)BUFFER).clear();
        BUFFER.put(f).put(g).put(h).put(i);
        ((Buffer)BUFFER).flip();
        return BUFFER;
    }

    public static void turnOnGui() {
        GlStateManager.pushMatrix();
        GlStateManager.rotatef(-30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(165.0F, 1.0F, 0.0F, 0.0F);
        turnOn();
        GlStateManager.popMatrix();
    }
}

