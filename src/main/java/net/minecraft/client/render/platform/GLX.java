package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class GLX {
    public static int GL_TEXTURE0;
    public static int GL_TEXTURE1;
    private static boolean useMultitextureArb = false;

    public static void init() {
        useMultitextureArb = GLContext.getCapabilities().GL_ARB_multitexture && !GLContext.getCapabilities().OpenGL13;
        if (useMultitextureArb) {
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
        } else {
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
        }
    }

    public static void activeTexture(int var0) {
        if (useMultitextureArb) {
            ARBMultitexture.glActiveTextureARB(var0);
        } else {
            GL13.glActiveTexture(var0);
        }
    }

    public static void clientActiveTexture(int var0) {
        if (useMultitextureArb) {
            ARBMultitexture.glClientActiveTextureARB(var0);
        } else {
            GL13.glClientActiveTexture(var0);
        }
    }

    public static void multiTexCoord2f(int var0, float var1, float var2) {
        if (useMultitextureArb) {
            ARBMultitexture.glMultiTexCoord2fARB(var0, var1, var2);
        } else {
            GL13.glMultiTexCoord2f(var0, var1, var2);
        }
    }
}

