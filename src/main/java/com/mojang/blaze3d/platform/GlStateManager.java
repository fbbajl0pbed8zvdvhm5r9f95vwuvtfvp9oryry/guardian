package com.mojang.blaze3d.platform;

import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

/**
 * Helper for modifying OpenGL state.
 */
@Environment(EnvType.CLIENT)
public class GlStateManager {
    /**
     * Stores the alpha test state
     */
    private static GlStateManager.AlphaTestState ALPHA_TEST = new GlStateManager.AlphaTestState();
    /**
     * Stores the lighting state
     */
    private static GlStateManager.BooleanState LIGHTING = new GlStateManager.BooleanState(2896);
    /**
     * Stores all lighting states in an array
     */
    private static GlStateManager.BooleanState[] LIGHTING_STATES = new GlStateManager.BooleanState[8];
    /**
     * Stores the color material state
     */
    private static GlStateManager.ColorMaterialState COLOR_MATERIAL = new GlStateManager.ColorMaterialState();
    /**
     * Stores the blend state
     */
    private static GlStateManager.BlendFuncState BLEND = new GlStateManager.BlendFuncState();
    /**
     * Stores the depth testing state
     */
    private static GlStateManager.DepthTestState DEPTH = new GlStateManager.DepthTestState();
    /**
     * Stores the fog state
     */
    private static GlStateManager.FogState FOG = new GlStateManager.FogState();
    /**
     * Stores the cull state
     */
    private static GlStateManager.CullFaceState CULL = new GlStateManager.CullFaceState();
    /**
     * Stores the polygon offset state
     */
    private static GlStateManager.PolygonOffsetState POLY_OFFSET = new GlStateManager.PolygonOffsetState();
    /**
     * Stores the color logic state
     */
    private static GlStateManager.LogicOpState COLOR_LOGIC = new GlStateManager.LogicOpState();
    /**
     * Stores the texture coordinate generation state
     */
    private static GlStateManager.TexGenState TEX_GEN = new GlStateManager.TexGenState();
    /**
     * Stores the color clear state
     */
    private static GlStateManager.ClearState CLEAR = new GlStateManager.ClearState();
    /**
     * Stores the stencil state
     */
    private static GlStateManager.StencilState STENCIL = new GlStateManager.StencilState();
    /**
     * Stores the normalization state
     */
    private static GlStateManager.BooleanState NORMALIZE = new GlStateManager.BooleanState(2977);
    /**
     * Stores the currently active texture
     */
    private static int activeTexture = 0;
    /**
     * Stores all texture states in an array
     */
    private static GlStateManager.Texture2DState[] TEXTURES = new GlStateManager.Texture2DState[8];
    /**
     * Stores the shading mode
     */
    private static int modelShadeMode = 7425;
    /**
     * Stores the normal rescale state
     */
    private static GlStateManager.BooleanState RESCALE_NORMAL = new GlStateManager.BooleanState(32826);
    /**
     * Stores the color mask state
     */
    private static GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
    /**
     * Stores the color state in rgba
     */
    private static GlStateManager.Color4 COLOR = new GlStateManager.Color4();

    /**
     * Pushes the attribute stack
     */
    public static void pushLightingAttributes() {
        GL11.glPushAttrib(8256);
    }

    /**
     * Pops the attribute stack
     */
    public static void popAttributes() {
        GL11.glPopAttrib();
    }

    /**
     * Disables alpha testing
     */
    public static void disableAlphaTest() {
        ALPHA_TEST.capState.disable();
    }

    /**
     * Enables alpha testing
     */
    public static void enableAlphaTest() {
        ALPHA_TEST.capState.enable();
    }

    /**
     * Sets the alpha test function
     */
    public static void alphaFunc(int func, float ref) {
        if (func != ALPHA_TEST.func || ref != ALPHA_TEST.ref) {
            ALPHA_TEST.func = func;
            ALPHA_TEST.ref = ref;
            GL11.glAlphaFunc(func, ref);
        }
    }

    /**
     * Enables lighting
     */
    public static void enableLighting() {
        LIGHTING.enable();
    }

    /**
     * Disables lighting
     */
    public static void disableLighting() {
        LIGHTING.disable();
    }

    /**
     * Enables lighting for a certain element
     */
    public static void enableLight(int index) {
        LIGHTING_STATES[index].enable();
    }

    /**
     * Disables lighting for a certain element
     */
    public static void disableLight(int index) {
        LIGHTING_STATES[index].disable();
    }

    /**
     * Enables tracking of the current color by the material color
     */
    public static void enableColorMaterial() {
        COLOR_MATERIAL.capState.enable();
    }

    /**
     * Disables tracking of the current color by the material color
     */
    public static void disableColorMaterial() {
        COLOR_MATERIAL.capState.disable();
    }

    /**
     * Causes a material color to track the current color
     */
    public static void colorMaterial(int face, int mode) {
        if (face != COLOR_MATERIAL.face || mode != COLOR_MATERIAL.mode) {
            COLOR_MATERIAL.face = face;
            COLOR_MATERIAL.mode = mode;
            GL11.glColorMaterial(face, mode);
        }
    }

    /**
     * Disables depth testing
     */
    public static void disableDepthTest() {
        DEPTH.capState.disable();
    }

    /**
     * Enables depth testing
     */
    public static void enableDepthTest() {
        DEPTH.capState.enable();
    }

    /**
     * Sets the value used for depth buffer comparisons
     */
    public static void depthFunc(int func) {
        if (func != DEPTH.func) {
            DEPTH.func = func;
            GL11.glDepthFunc(func);
        }
    }

    /**
     * Enables or disables writing into the depth buffer
     */
    public static void depthMask(boolean mask) {
        if (mask != DEPTH.mask) {
            DEPTH.mask = mask;
            GL11.glDepthMask(mask);
        }
    }

    /**
     * Enables implementing transparency within objects
     */
    public static void disableBlend() {
        BLEND.capState.disable();
    }

    /**
     * Disables implementing transparency within objects
     */
    public static void enableBlend() {
        BLEND.capState.enable();
    }

    /**
     * Sets pixel arithmetic
     */
    public static void blendFunc(int srcFactor, int dstFactor) {
        if (srcFactor != BLEND.srcFactorRGB || dstFactor != BLEND.dstFactorRGB) {
            BLEND.srcFactorRGB = srcFactor;
            BLEND.dstFactorRGB = dstFactor;
            GL11.glBlendFunc(srcFactor, dstFactor);
        }
    }

    /**
     * Sets pixel arithmetic for RGB and alpha components separately
     */
    public static void blendFuncSeparate(int srcFactorRGB, int dstFactorRGB, int srcFactorAlpha, int dstFactorAlpha) {
        if (srcFactorRGB != BLEND.srcFactorRGB
            || dstFactorRGB != BLEND.dstFactorRGB
            || srcFactorAlpha != BLEND.srcFactorAlpha
            || dstFactorAlpha != BLEND.dstFactorAlpha) {
            BLEND.srcFactorRGB = srcFactorRGB;
            BLEND.dstFactorRGB = dstFactorRGB;
            BLEND.srcFactorAlpha = srcFactorAlpha;
            BLEND.dstFactorAlpha = dstFactorAlpha;
            GLX.glBlendFuncSeparate(srcFactorRGB, dstFactorRGB, srcFactorAlpha, dstFactorAlpha);
        }
    }

    /**
     * Enabled fog
     */
    public static void enableFog() {
        FOG.capState.enable();
    }

    /**
     * Disables fog
     */
    public static void disableFog() {
        FOG.capState.disable();
    }

    /**
     * Sets fog parameters
     */
    public static void fogMode(int mode) {
        if (mode != FOG.mode) {
            FOG.mode = mode;
            GL11.glFogi(2917, mode);
        }
    }

    /**
     * Sets fog parameters
     */
    public static void fogDensity(float density) {
        if (density != FOG.density) {
            FOG.density = density;
            GL11.glFogf(2914, density);
        }
    }

    /**
     * Sets fog parameters
     */
    public static void fogStart(float start) {
        if (start != FOG.start) {
            FOG.start = start;
            GL11.glFogf(2915, start);
        }
    }

    /**
     * Sets fog parameters
     */
    public static void fogEnd(float end) {
        if (end != FOG.end) {
            FOG.end = end;
            GL11.glFogf(2916, end);
        }
    }

    /**
     * Enables culling
     */
    public static void enableCull() {
        CULL.capState.enable();
    }

    /**
     * Disables Culling
     */
    public static void disableCull() {
        CULL.capState.disable();
    }

    /**
     * Sets whether front- or back-facing facets can be culled
     */
    public static void cullFace(int mode) {
        if (mode != CULL.mode) {
            CULL.mode = mode;
            GL11.glCullFace(mode);
        }
    }

    /**
     * Enables Polygon Offset
     */
    public static void enablePolyOffset() {
        POLY_OFFSET.capFill.enable();
    }

    /**
     * Disables Polygon offset
     */
    public static void disablePolyOffset() {
        POLY_OFFSET.capFill.disable();
    }

    /**
     * Sets the scale and units used to calculate depth values
     */
    public static void polygonOffset(float factor, float units) {
        if (factor != POLY_OFFSET.factor || units != POLY_OFFSET.units) {
            POLY_OFFSET.factor = factor;
            POLY_OFFSET.units = units;
            GL11.glPolygonOffset(factor, units);
        }
    }

    /**
     * Enables color index rendering
     */
    public static void enableColorLogic() {
        COLOR_LOGIC.capState.enable();
    }

    /**
     * Disables color index rendering
     */
    public static void disableColorLogic() {
        COLOR_LOGIC.capState.disable();
    }

    /**
     * Sets a logical pixel operation for color index rendering
     */
    public static void logicOp(int op) {
        if (op != COLOR_LOGIC.op) {
            COLOR_LOGIC.op = op;
            GL11.glLogicOp(op);
        }
    }

    /**
     * Enables the generation of texture coordinates
     */
    public static void enableTexCoord(GlStateManager.TexCoord coord) {
        getGenCoordState(coord).capState.enable();
    }

    /**
     * Disables the generation of texture coordinates
     */
    public static void disableTexCoord(GlStateManager.TexCoord coord) {
        getGenCoordState(coord).capState.disable();
    }

    /**
     * Allows controlling the generation of texture coordinates
     */
    public static void genTex(GlStateManager.TexCoord coord, int mode) {
        GlStateManager.TexGenCoordState texGenCoordState = getGenCoordState(coord);
        if (mode != texGenCoordState.mode) {
            texGenCoordState.mode = mode;
            GL11.glTexGeni(texGenCoordState.coord, 9472, mode);
        }
    }

    /**
     * Allows controlling the generation of texture coordinates with a float buffer
     */
    public static void genTex(GlStateManager.TexCoord coord, int mode, FloatBuffer buffer) {
        GL11.glTexGen(getGenCoordState(coord).coord, mode, buffer);
    }

    /**
     * Retrieves texture coordinate generation state
     */
    private static GlStateManager.TexGenCoordState getGenCoordState(GlStateManager.TexCoord coord) {
        switch (coord) {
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

    /**
     * Sets the active texture unit
     */
    public static void activeTexture(int texture) {
        if (activeTexture != texture - GLX.textureUnit) {
            activeTexture = texture - GLX.textureUnit;
            GLX.gl13ActiveTexture(texture);
        }
    }

    /**
     * Enables active texture units
     */
    public static void enableTexture() {
        TEXTURES[activeTexture].capState.enable();
    }

    /**
     * Disables active texture units
     */
    public static void disableTexture() {
        TEXTURES[activeTexture].capState.disable();
    }

    /**
     * Generates texture names
     */
    public static int getTexLevelParameter() {
        return GL11.glGenTextures();
    }

    /**
     * Deletes a certain specified texture
     */
    public static void deleteTexture(int texture) {
        GL11.glDeleteTextures(texture);

        for (GlStateManager.Texture2DState texture2DState : TEXTURES) {
            if (texture2DState.boundTexture == texture) {
                texture2DState.boundTexture = -1;
            }
        }
    }

    /**
     * Binds a certain specified texture to a texturing target
     */
    public static void bindTexture(int texture) {
        if (texture != TEXTURES[activeTexture].boundTexture) {
            TEXTURES[activeTexture].boundTexture = texture;
            GL11.glBindTexture(3553, texture);
        }
    }

    /**
     * Enables normalize
     */
    public static void enableNormalize() {
        NORMALIZE.enable();
    }

    /**
     * Disables Normalize
     */
    public static void disableNormalize() {
        NORMALIZE.disable();
    }

    /**
     * Sets shading mode as flat or smooth
     */
    public static void shadeModel(int mode) {
        if (mode != modelShadeMode) {
            modelShadeMode = mode;
            GL11.glShadeModel(mode);
        }
    }

    /**
     * Enables rescale
     */
    public static void enableRescaleNormal() {
        RESCALE_NORMAL.enable();
    }

    /**
     * Disables rescale
     */
    public static void disableRescaleNormal() {
        RESCALE_NORMAL.disable();
    }

    /**
     * Sets the viewport
     */
    public static void viewport(int x, int y, int width, int height) {
        GL11.glViewport(x, y, width, height);
    }

    /**
     * Enables or Disables writing of frame buffer color components
     */
    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        if (red != COLOR_MASK.red || green != COLOR_MASK.green || blue != COLOR_MASK.blue || alpha != COLOR_MASK.alpha) {
            COLOR_MASK.red = red;
            COLOR_MASK.green = green;
            COLOR_MASK.blue = blue;
            COLOR_MASK.alpha = alpha;
            GL11.glColorMask(red, green, blue, alpha);
        }
    }

    /**
     * Sets the clear value for the depth buffer
     */
    public static void clearDepth(double depth) {
        if (depth != CLEAR.clearDepth) {
            CLEAR.clearDepth = depth;
            GL11.glClearDepth(depth);
        }
    }

    /**
     * Sets clear values for the color buffers
     */
    public static void clearColor(float red, float green, float blue, float alpha) {
        if (red != CLEAR.color.red || green != CLEAR.color.green || blue != CLEAR.color.blue || alpha != CLEAR.color.alpha) {
            CLEAR.color.red = red;
            CLEAR.color.green = green;
            CLEAR.color.blue = blue;
            CLEAR.color.alpha = alpha;
            GL11.glClearColor(red, green, blue, alpha);
        }
    }

    /**
     * Clears buffers to preset values
     */
    public static void clear(int mode) {
        GL11.glClear(mode);
    }

    /**
     * Allows specifying which matrix is the current matrix
     */
    public static void matrixMode(int mode) {
        GL11.glMatrixMode(mode);
    }

    /**
     * Replaces the current matrix with the identity matrix
     */
    public static void loadIdentity() {
        GL11.glLoadIdentity();
    }

    /**
     * Pushes the current matrix stack
     */
    public static void pushMatrix() {
        GL11.glPushMatrix();
    }

    /**
     * Pops the current matrix stack
     */
    public static void popMatrix() {
        GL11.glPopMatrix();
    }

    /**
     * Gets a float for a float buffer
     */
    public static void getFloat(int mode, FloatBuffer buffer) {
        GL11.glGetFloat(mode, buffer);
    }

    /**
     * Multiplies the current matrix with an orthographic matrix
     */
    public static void ortho(double l, double r, double b, double t, double n, double f) {
        GL11.glOrtho(l, r, b, t, n, f);
    }

    /**
     * Multiplies the current matrix by a rotation matrix
     */
    public static void rotate(float angle, float x, float y, float z) {
        GL11.glRotatef(angle, x, y, z);
    }

    /**
     * Multiplies the current matrix by a general scaling matrix
     */
    public static void scale(float x, float y, float z) {
        GL11.glScalef(x, y, z);
    }

    /**
     * Multiplies the current matrix by a general scaling matrix
     */
    public static void scale(double x, double y, double z) {
        GL11.glScaled(x, y, z);
    }

    /**
     * Multiplies the current matrix by a translation matrix
     */
    public static void translate(float x, float y, float z) {
        GL11.glTranslatef(x, y, z);
    }

    /**
     * Multiplies the current matrix by a translation matrix
     */
    public static void translate(double x, double y, double z) {
        GL11.glTranslated(x, y, z);
    }

    /**
     * Multiplies the current matrix with the specified matrix
     */
    public static void multiMatrix(FloatBuffer buffer) {
        GL11.glMultMatrix(buffer);
    }

    /**
     * Sets the current color
     */
    public static void color(float red, float green, float blue, float alpha) {
        if (red != COLOR.red || green != COLOR.green || blue != COLOR.blue || alpha != COLOR.alpha) {
            COLOR.red = red;
            COLOR.green = green;
            COLOR.blue = blue;
            COLOR.alpha = alpha;
            GL11.glColor4f(red, green, blue, alpha);
        }
    }

    /**
     * Sets the current color without alpha
     */
    public static void color(float red, float green, float blue) {
        color(red, green, blue, 1.0F);
    }

    /**
     * Clears the current color
     */
    public static void clearColor() {
        COLOR.red = COLOR.green = COLOR.blue = COLOR.alpha = -1.0F;
    }

    /**
     * Executes a display list
     */
    public static void callList(int listId) {
        GL11.glCallList(listId);
    }

    static {
        for (int i = 0; i < 8; i++) {
            LIGHTING_STATES[i] = new GlStateManager.BooleanState(16384 + i);
        }

        for (int j = 0; j < 8; j++) {
            TEXTURES[j] = new GlStateManager.Texture2DState();
        }
    }

    @Environment(EnvType.CLIENT)
    static class AlphaTestState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(3008);
        public int func = 519;
        public float ref = -1.0F;

        private AlphaTestState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class BlendFuncState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(3042);
        public int srcFactorRGB = 1;
        public int dstFactorRGB = 0;
        public int srcFactorAlpha = 1;
        public int dstFactorAlpha = 0;

        private BlendFuncState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class BooleanState {
        private final int id;
        private boolean cachedState = false;

        public BooleanState(int i) {
            this.id = i;
        }

        public void disable() {
            this.setState(false);
        }

        public void enable() {
            this.setState(true);
        }

        public void setState(boolean state) {
            if (state != this.cachedState) {
                this.cachedState = state;
                if (state) {
                    GL11.glEnable(this.id);
                } else {
                    GL11.glDisable(this.id);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class ClearState {
        public double clearDepth = 1.0;
        public GlStateManager.Color4 color = new GlStateManager.Color4(0.0F, 0.0F, 0.0F, 0.0F);
        public int clearStencil = 0;

        private ClearState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Color4 {
        public float red = 1.0F;
        public float green = 1.0F;
        public float blue = 1.0F;
        public float alpha = 1.0F;

        public Color4() {
        }

        public Color4(float f, float g, float h, float i) {
            this.red = f;
            this.green = g;
            this.blue = h;
            this.alpha = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMask {
        public boolean red = true;
        public boolean green = true;
        public boolean blue = true;
        public boolean alpha = true;

        private ColorMask() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMaterialState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(2903);
        public int face = 1032;
        public int mode = 5634;

        private ColorMaterialState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class CullFaceState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(2884);
        public int mode = 1029;

        private CullFaceState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class DepthTestState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(2929);
        public boolean mask = true;
        public int func = 513;

        private DepthTestState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class FogState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(2912);
        public int mode = 2048;
        public float density = 1.0F;
        public float start = 0.0F;
        public float end = 1.0F;

        private FogState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class LogicOpState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(3058);
        public int op = 5379;

        private LogicOpState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class PolygonOffsetState {
        public GlStateManager.BooleanState capFill = new GlStateManager.BooleanState(32823);
        public GlStateManager.BooleanState capLine = new GlStateManager.BooleanState(10754);
        public float factor = 0.0F;
        public float units = 0.0F;

        private PolygonOffsetState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilState {
        public GlStateManager.StencilSubState capState = new GlStateManager.StencilSubState();
        public int mask = -1;
        public int sfail = 7680;
        public int dpfail = 7680;
        public int dppass = 7680;

        private StencilState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilSubState {
        public int func = 519;
        public int ref = 0;
        public int mask = -1;

        private StencilSubState() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum TexCoord {
        S,
        T,
        R,
        Q;
    }

    @Environment(EnvType.CLIENT)
    static class TexGenCoordState {
        public GlStateManager.BooleanState capState;
        public int coord;
        public int mode = -1;

        public TexGenCoordState(int i, int j) {
            this.coord = i;
            this.capState = new GlStateManager.BooleanState(j);
        }
    }

    @Environment(EnvType.CLIENT)
    static class TexGenState {
        public GlStateManager.TexGenCoordState s = new GlStateManager.TexGenCoordState(8192, 3168);
        public GlStateManager.TexGenCoordState t = new GlStateManager.TexGenCoordState(8193, 3169);
        public GlStateManager.TexGenCoordState r = new GlStateManager.TexGenCoordState(8194, 3170);
        public GlStateManager.TexGenCoordState q = new GlStateManager.TexGenCoordState(8195, 3171);

        private TexGenState() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Texture2DState {
        public GlStateManager.BooleanState capState = new GlStateManager.BooleanState(3553);
        public int boundTexture = 0;

        private Texture2DState() {
        }
    }
}

