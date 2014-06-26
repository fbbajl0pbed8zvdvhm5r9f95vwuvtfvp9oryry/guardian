package net.minecraft.client.render.platform;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GlStateManager {
    private static GlStateManager__Alpha ALPHA_TEST = new GlStateManager__Alpha(null);
    private static GlStateManager__GlState LIGHTING = new GlStateManager__GlState(2896);
    private static GlStateManager__GlState[] LIGHT_STATES = new GlStateManager__GlState[8];
    private static GlStateManager__ColorMaterial COLOR_MATERIAL = new GlStateManager__ColorMaterial(null);
    private static GlStateManager__Blend BLEND = new GlStateManager__Blend(null);
    private static GlStateManager__Depth DEPTH = new GlStateManager__Depth(null);
    private static GlStateManager__Fog FOG = new GlStateManager__Fog(null);
    private static GlStateManager__Cull CULL = new GlStateManager__Cull(null);
    private static int texture = 0;
    private static GlStateManager__Texture[] TEXTURES = new GlStateManager__Texture[8];
    private static int shadeModel = 7425;
    private static GlStateManager__GlState RESCALE_NORMAL = new GlStateManager__GlState(32826);

    public static void disableAlphaTest() {
        ALPHA_TEST.state.disable();
    }

    public static void enableAlphaTest() {
        ALPHA_TEST.state.enable();
    }

    public static void alphaFunc(int var0, float var1) {
        if (var0 != ALPHA_TEST.func || var1 != ALPHA_TEST.ref) {
            ALPHA_TEST.func = var0;
            ALPHA_TEST.ref = var1;
            GL11.glAlphaFunc(var0, var1);
        }
    }

    public static void enableLighting() {
        LIGHTING.enable();
    }

    public static void disableLighting() {
        LIGHTING.disable();
    }

    public static void enableLight(int var0) {
        LIGHT_STATES[var0].enable();
    }

    public static void disableLight(int var0) {
        LIGHT_STATES[var0].disable();
    }

    public static void enableColorMaterial() {
        COLOR_MATERIAL.state.enable();
    }

    public static void disableColorMaterial() {
        COLOR_MATERIAL.state.disable();
    }

    public static void colorMaterial(int var0, int var1) {
        if (var0 != COLOR_MATERIAL.face || var1 != COLOR_MATERIAL.mode) {
            COLOR_MATERIAL.face = var0;
            COLOR_MATERIAL.mode = var1;
            GL11.glColorMaterial(var0, var1);
        }
    }

    public static void disableDepthTest() {
        DEPTH.state.disable();
    }

    public static void enableDepthTest() {
        DEPTH.state.enable();
    }

    public static void depthFunc(int var0) {
        if (var0 != DEPTH.func) {
            DEPTH.func = var0;
            GL11.glDepthFunc(var0);
        }
    }

    public static void depthMask(boolean var0) {
        if (var0 != DEPTH.mask) {
            DEPTH.mask = var0;
            GL11.glDepthMask(var0);
        }
    }

    public static void disableBlend() {
        BLEND.state.disable();
    }

    public static void enableBlend() {
        BLEND.state.enable();
    }

    public static void blendFunc(int var0, int var1) {
        if (var0 != BLEND.sfactorRGB || var1 != BLEND.dfactorRGB) {
            BLEND.sfactorRGB = var0;
            BLEND.dfactorRGB = var1;
            GL11.glBlendFunc(var0, var1);
        }
    }

    public static void blendFuncSeparate(int var0, int var1, int var2, int var3) {
        if (var0 != BLEND.sfactorRGB || var1 != BLEND.dfactorRGB || var2 != BLEND.sfactorAlpha || var3 != BLEND.dfactorAlpha) {
            BLEND.sfactorRGB = var0;
            BLEND.dfactorRGB = var1;
            BLEND.sfactorAlpha = var2;
            BLEND.dfactorAlpha = var3;
            GLX.blendFuncSeparate(var0, var1, var2, var3);
        }
    }

    public static void enableFog() {
        FOG.state.enable();
    }

    public static void disableFog() {
        FOG.state.disable();
    }

    public static void fogMode(int var0) {
        if (var0 != FOG.mode) {
            FOG.mode = var0;
            GL11.glFogi(2917, var0);
        }
    }

    public static void fogDensity(float var0) {
        if (var0 != FOG.density) {
            FOG.density = var0;
            GL11.glFogf(2914, var0);
        }
    }

    public static void fogStart(float var0) {
        if (var0 != FOG.start) {
            FOG.start = var0;
            GL11.glFogf(2915, var0);
        }
    }

    public static void fogEnd(float var0) {
        if (var0 != FOG.end) {
            FOG.end = var0;
            GL11.glFogf(2916, var0);
        }
    }

    public static void enableCull() {
        CULL.state.enable();
    }

    public static void disableCull() {
        CULL.state.disable();
    }

    public static void cullFace(int var0) {
        if (var0 != CULL.mode) {
            CULL.mode = var0;
            GL11.glCullFace(var0);
        }
    }

    public static void activeTexture(int var0) {
        if (texture != var0 - GLX.GL_TEXTURE0) {
            texture = var0 - GLX.GL_TEXTURE0;
            GLX.activeTexture(var0);
        }
    }

    public static void enableTexture() {
        TEXTURES[texture].state.enable();
    }

    public static void disableTexture() {
        TEXTURES[texture].state.disable();
    }

    public static int genTextures() {
        return GL11.glGenTextures();
    }

    public static void deleteTextures(int var0) {
        GL11.glDeleteTextures(var0);

        for (GlStateManager__Texture var4 : TEXTURES) {
            if (var4.texture == var0) {
                var4.texture = -1;
            }
        }
    }

    public static void bindTexture(int var0) {
        if (var0 != TEXTURES[texture].texture) {
            TEXTURES[texture].texture = var0;
            GL11.glBindTexture(3553, var0);
        }
    }

    public static void shadeModel(int var0) {
        if (var0 != shadeModel) {
            shadeModel = var0;
            GL11.glShadeModel(var0);
        }
    }

    public static void enableRescaleNormal() {
        RESCALE_NORMAL.enable();
    }

    public static void disableRescaleNormal() {
        RESCALE_NORMAL.disable();
    }

    static {
        for (int var0 = 0; var0 < 8; var0++) {
            LIGHT_STATES[var0] = new GlStateManager__GlState(16384 + var0);
        }

        for (int var1 = 0; var1 < 8; var1++) {
            TEXTURES[var1] = new GlStateManager__Texture(null);
        }
    }
}

