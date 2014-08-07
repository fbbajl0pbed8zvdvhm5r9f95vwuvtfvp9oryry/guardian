package net.minecraft.client.render.platform;

import java.nio.FloatBuffer;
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
    private static GlStateManager__PolygonOffset POLYGON_OFFSET = new GlStateManager__PolygonOffset(null);
    private static GlStateManager__ColorLogicOp COLOR_LOGIC = new GlStateManager__ColorLogicOp(null);
    private static GlStateManager__TexGen TEX_GEN = new GlStateManager__TexGen(null);
    private static GlStateManager__Clear CLEAR = new GlStateManager__Clear(null);
    private static GlStateManager__Stencil STENCIL = new GlStateManager__Stencil(null);
    private static GlStateManager__GlState NORMALIZE = new GlStateManager__GlState(2977);
    private static int texture = 0;
    private static GlStateManager__Texture[] TEXTURES = new GlStateManager__Texture[8];
    private static int shadeModel = 7425;
    private static GlStateManager__GlState RESCALE_NORMAL = new GlStateManager__GlState(32826);
    private static GlStateManager__ColorMask COLOR_MASK = new GlStateManager__ColorMask(null);
    private static GlStateManager__Color COLOR = new GlStateManager__Color();
    private static GlStateManager__Viewport VIEWPORT = new GlStateManager__Viewport(null);

    public static void pushLightingAttributes() {
        GL11.glPushAttrib(8256);
    }

    public static void popAttributes() {
        GL11.glPopAttrib();
    }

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

    public static void enablePolygonOffset() {
        POLYGON_OFFSET.fill.enable();
    }

    public static void disablePolygonOffset() {
        POLYGON_OFFSET.fill.disable();
    }

    public static void polygonOffset(float var0, float var1) {
        if (var0 != POLYGON_OFFSET.factor || var1 != POLYGON_OFFSET.units) {
            POLYGON_OFFSET.factor = var0;
            POLYGON_OFFSET.units = var1;
            GL11.glPolygonOffset(var0, var1);
        }
    }

    public static void enableColorLogicOp() {
        COLOR_LOGIC.state.enable();
    }

    public static void disableColorLogicOp() {
        COLOR_LOGIC.state.disable();
    }

    public static void logicOp(int var0) {
        if (var0 != COLOR_LOGIC.op) {
            COLOR_LOGIC.op = var0;
            GL11.glLogicOp(var0);
        }
    }

    public static void enableTexGen(GlStateManager__TexGenMode var0) {
        getTexGenCoord(var0).state.enable();
    }

    public static void disableTexGen(GlStateManager__TexGenMode var0) {
        getTexGenCoord(var0).state.disable();
    }

    public static void texGenMode(GlStateManager__TexGenMode var0, int var1) {
        GlStateManager__TexGenCoord var2 = getTexGenCoord(var0);
        if (var1 != var2.mode) {
            var2.mode = var1;
            GL11.glTexGeni(var2.coord, 9472, var1);
        }
    }

    public static void texGenParam(GlStateManager__TexGenMode var0, int var1, FloatBuffer var2) {
        GL11.glTexGen(getTexGenCoord(var0).coord, var1, var2);
    }

    private static GlStateManager__TexGenCoord getTexGenCoord(GlStateManager__TexGenMode var0) {
        switch (var0) {
            case S:
                return TEX_GEN.s;
            case T:
                return TEX_GEN.t;
            case R:
                return TEX_GEN.r;
            case Q:
                return TEX_GEN.q;
            default:
                return TEX_GEN.s;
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

    public static void enableNormalize() {
        NORMALIZE.enable();
    }

    public static void disableNormalize() {
        NORMALIZE.disable();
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

    public static void viewport(int var0, int var1, int var2, int var3) {
        if (var0 != VIEWPORT.x || var1 != VIEWPORT.y || var2 != VIEWPORT.width || var3 != VIEWPORT.height) {
            VIEWPORT.x = var0;
            VIEWPORT.y = var1;
            VIEWPORT.width = var2;
            VIEWPORT.height = var3;
            GL11.glViewport(var0, var1, var2, var3);
        }
    }

    public static void colorMask(boolean var0, boolean var1, boolean var2, boolean var3) {
        if (var0 != COLOR_MASK.r || var1 != COLOR_MASK.g || var2 != COLOR_MASK.b || var3 != COLOR_MASK.a) {
            COLOR_MASK.r = var0;
            COLOR_MASK.g = var1;
            COLOR_MASK.b = var2;
            COLOR_MASK.a = var3;
            GL11.glColorMask(var0, var1, var2, var3);
        }
    }

    public static void clearDepth(double var0) {
        if (var0 != CLEAR.depth) {
            CLEAR.depth = var0;
            GL11.glClearDepth(var0);
        }
    }

    public static void clearColor(float var0, float var1, float var2, float var3) {
        if (var0 != CLEAR.color.r || var1 != CLEAR.color.g || var2 != CLEAR.color.b || var3 != CLEAR.color.a) {
            CLEAR.color.r = var0;
            CLEAR.color.g = var1;
            CLEAR.color.b = var2;
            CLEAR.color.a = var3;
            GL11.glClearColor(var0, var1, var2, var3);
        }
    }

    public static void clear(int var0) {
        GL11.glClear(var0);
    }

    public static void matrixMode(int var0) {
        GL11.glMatrixMode(var0);
    }

    public static void loadIdentity() {
        GL11.glLoadIdentity();
    }

    public static void pushMatrix() {
        GL11.glPushMatrix();
    }

    public static void popMatrix() {
        GL11.glPopMatrix();
    }

    public static void getFloat(int var0, FloatBuffer var1) {
        GL11.glGetFloat(var0, var1);
    }

    public static void ortho(double var0, double var2, double var4, double var6, double var8, double var10) {
        GL11.glOrtho(var0, var2, var4, var6, var8, var10);
    }

    public static void rotatef(float var0, float var1, float var2, float var3) {
        GL11.glRotatef(var0, var1, var2, var3);
    }

    public static void scalef(float var0, float var1, float var2) {
        GL11.glScalef(var0, var1, var2);
    }

    public static void scaled(double var0, double var2, double var4) {
        GL11.glScaled(var0, var2, var4);
    }

    public static void translatef(float var0, float var1, float var2) {
        GL11.glTranslatef(var0, var1, var2);
    }

    public static void translated(double var0, double var2, double var4) {
        GL11.glTranslated(var0, var2, var4);
    }

    public static void multMatrix(FloatBuffer var0) {
        GL11.glMultMatrix(var0);
    }

    public static void color4f(float var0, float var1, float var2, float var3) {
        if (var0 != COLOR.r || var1 != COLOR.g || var2 != COLOR.b || var3 != COLOR.a) {
            COLOR.r = var0;
            COLOR.g = var1;
            COLOR.b = var2;
            COLOR.a = var3;
            GL11.glColor4f(var0, var1, var2, var3);
        }
    }

    public static void color3f(float var0, float var1, float var2) {
        color4f(var0, var1, var2, 1.0F);
    }

    public static void clearColor() {
        COLOR.r = COLOR.g = COLOR.b = COLOR.a = -1.0F;
    }

    public static void callList(int var0) {
        GL11.glCallList(var0);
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

