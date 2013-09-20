package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions__Option;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class GLX {
    public static boolean openGl21;
    public static int GL_TEXTURE0;
    public static int GL_TEXTURE1;
    public static boolean anisotropicFiltering;
    public static int anisotropicFilteringMax;
    private static boolean useMultitextureArb;
    private static boolean separateBlend;
    public static boolean useFramebufferObjects;
    public static boolean usePostProcess;

    public static void init() {
        useMultitextureArb = GLContext.getCapabilities().GL_ARB_multitexture && !GLContext.getCapabilities().OpenGL13;
        if (useMultitextureArb) {
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
        } else {
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
        }

        separateBlend = GLContext.getCapabilities().OpenGL14;
        useFramebufferObjects = separateBlend && GLContext.getCapabilities().GL_ARB_framebuffer_object;
        anisotropicFiltering = GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic;
        anisotropicFilteringMax = (int)(anisotropicFiltering ? GL11.glGetFloat(34047) : 0.0F);
        GameOptions__Option.ANISOTROPIC_FILTERING.setMax(anisotropicFilteringMax);
        openGl21 = GLContext.getCapabilities().OpenGL21;
        usePostProcess = useFramebufferObjects && openGl21;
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

    public static void blendFuncSeparate(int var0, int var1, int var2, int var3) {
        if (separateBlend) {
            GL14.glBlendFuncSeparate(var0, var1, var2, var3);
        } else {
            GL11.glBlendFunc(var0, var1);
        }
    }

    public static boolean useFbo() {
        return useFramebufferObjects && Minecraft.getInstance().options.fboEnable;
    }
}

