package com.mojang.blaze3d.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOption;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class GLX {
    public static boolean gl21Supported;
    public static int textureUnit;
    public static int lightmapTextureUnit;
    public static boolean field_8388;
    public static int staticDraw;
    private static boolean arbMultitexture;
    private static boolean gl14Supported;
    public static boolean advanced;
    public static boolean shadersSupported;

    public static void createContext() {
        arbMultitexture = GLContext.getCapabilities().GL_ARB_multitexture && !GLContext.getCapabilities().OpenGL13;
        if (arbMultitexture) {
            textureUnit = 33984;
            lightmapTextureUnit = 33985;
        } else {
            textureUnit = 33984;
            lightmapTextureUnit = 33985;
        }

        gl14Supported = GLContext.getCapabilities().OpenGL14;
        advanced = gl14Supported && GLContext.getCapabilities().GL_ARB_framebuffer_object;
        field_8388 = GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic;
        staticDraw = (int)(field_8388 ? GL11.glGetFloat(34047) : 0.0F);
        GameOption.ANISOTROPIC_FILTERING.method_6658(staticDraw);
        gl21Supported = GLContext.getCapabilities().OpenGL21;
        shadersSupported = advanced && gl21Supported;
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

    /**
     * Specifies pixel arithmetic for RGB and alpha components separately
     */
    public static void glBlendFuncSeparate(int var0, int var1, int var2, int var3) {
        if (gl14Supported) {
            GL14.glBlendFuncSeparate(var0, var1, var2, var3);
        } else {
            GL11.glBlendFunc(var0, var1);
        }
    }

    /**
     * Returns whether OpenGl supports  Frame Buffer Objects
     */
    public static boolean supportsFbo() {
        return advanced && MinecraftClient.getInstance().options.fbo;
    }
}

