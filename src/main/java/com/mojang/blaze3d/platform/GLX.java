package com.mojang.blaze3d.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class GLX {
    public static int textureUnit;
    public static int lightmapTextureUnit;
    private static boolean arbMultitexture = false;

    public static void createContext() {
        arbMultitexture = GLContext.getCapabilities().GL_ARB_multitexture && !GLContext.getCapabilities().OpenGL13;
        if (arbMultitexture) {
            textureUnit = 33984;
            lightmapTextureUnit = 33985;
        } else {
            textureUnit = 33984;
            lightmapTextureUnit = 33985;
        }
    }

    /**
     * Allows selecting the active texture unit
     */
    public static void gl13ActiveTexture(int var0) {
        if (arbMultitexture) {
            ARBMultitexture.glActiveTextureARB(var0);
        } else {
            GL13.glActiveTexture(var0);
        }
    }

    /**
     * Allows selecting the active texture unit
     */
    public static void gl13ClientActiveTexture(int var0) {
        if (arbMultitexture) {
            ARBMultitexture.glClientActiveTextureARB(var0);
        } else {
            GL13.glClientActiveTexture(var0);
        }
    }

    /**
     * Sets the current texture coordinates
     */
    public static void gl13MultiTexCoord2f(int var0, float var1, float var2) {
        if (arbMultitexture) {
            ARBMultitexture.glMultiTexCoord2fARB(var0, var1, var2);
        } else {
            GL13.glMultiTexCoord2f(var0, var1, var2);
        }
    }
}

