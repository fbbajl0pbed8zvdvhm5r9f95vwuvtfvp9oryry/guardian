package net.minecraft.client.render.platform;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Quaternion;

@Environment(EnvType.CLIENT)
public class GlStateManager {
    private static final FloatBuffer MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
    private static GlStateManager.Alpha ALPHA_TEST = new GlStateManager.Alpha();
    private static GlStateManager.GlState LIGHTING = new GlStateManager.GlState(2896);
    private static GlStateManager.GlState[] LIGHT_STATES = new GlStateManager.GlState[8];
    private static GlStateManager.ColorMaterial COLOR_MATERIAL = new GlStateManager.ColorMaterial();
    private static GlStateManager.Blend BLEND = new GlStateManager.Blend();
    private static GlStateManager.Depth DEPTH = new GlStateManager.Depth();
    private static GlStateManager.Fog FOG = new GlStateManager.Fog();
    private static GlStateManager.Cull CULL = new GlStateManager.Cull();
    private static GlStateManager.PolygonOffset POLYGON_OFFSET = new GlStateManager.PolygonOffset();
    private static GlStateManager.ColorLogicOp COLOR_LOGIC = new GlStateManager.ColorLogicOp();
    private static GlStateManager.TexGen TEX_GEN = new GlStateManager.TexGen();
    private static GlStateManager.Clear CLEAR = new GlStateManager.Clear();
    private static GlStateManager.Stencil STENCIL = new GlStateManager.Stencil();
    private static GlStateManager.GlState NORMALIZE = new GlStateManager.GlState(2977);
    private static int texture = 0;
    private static GlStateManager.Texture[] TEXTURES = new GlStateManager.Texture[8];
    private static int shadeModel = 7425;
    private static GlStateManager.GlState RESCALE_NORMAL = new GlStateManager.GlState(32826);
    private static GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
    private static GlStateManager.Color COLOR = new GlStateManager.Color();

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

    public static void alphaFunc(int i, float f) {
        if (i != ALPHA_TEST.func || f != ALPHA_TEST.ref) {
            ALPHA_TEST.func = i;
            ALPHA_TEST.ref = f;
            GL11.glAlphaFunc(i, f);
        }
    }

    public static void enableLighting() {
        LIGHTING.enable();
    }

    public static void disableLighting() {
        LIGHTING.disable();
    }

    public static void enableLight(int i) {
        LIGHT_STATES[i].enable();
    }

    public static void disableLight(int i) {
        LIGHT_STATES[i].disable();
    }

    public static void enableColorMaterial() {
        COLOR_MATERIAL.state.enable();
    }

    public static void disableColorMaterial() {
        COLOR_MATERIAL.state.disable();
    }

    public static void colorMaterial(int i, int j) {
        if (i != COLOR_MATERIAL.face || j != COLOR_MATERIAL.mode) {
            COLOR_MATERIAL.face = i;
            COLOR_MATERIAL.mode = j;
            GL11.glColorMaterial(i, j);
        }
    }

    public static void disableDepthTest() {
        DEPTH.state.disable();
    }

    public static void enableDepthTest() {
        DEPTH.state.enable();
    }

    public static void depthFunc(int i) {
        if (i != DEPTH.func) {
            DEPTH.func = i;
            GL11.glDepthFunc(i);
        }
    }

    public static void depthMask(boolean bl) {
        if (bl != DEPTH.mask) {
            DEPTH.mask = bl;
            GL11.glDepthMask(bl);
        }
    }

    public static void disableBlend() {
        BLEND.state.disable();
    }

    public static void enableBlend() {
        BLEND.state.enable();
    }

    public static void blendFunc(int i, int j) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            GL11.glBlendFunc(i, j);
        }
    }

    public static void blendFuncSeparate(int i, int j, int k, int l) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB || k != BLEND.sfactorAlpha || l != BLEND.dfactorAlpha) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            BLEND.sfactorAlpha = k;
            BLEND.dfactorAlpha = l;
            GLX.blendFuncSeparate(i, j, k, l);
        }
    }

    public static void enableFog() {
        FOG.state.enable();
    }

    public static void disableFog() {
        FOG.state.disable();
    }

    public static void fogMode(int i) {
        if (i != FOG.mode) {
            FOG.mode = i;
            GL11.glFogi(2917, i);
        }
    }

    public static void fogDensity(float f) {
        if (f != FOG.density) {
            FOG.density = f;
            GL11.glFogf(2914, f);
        }
    }

    public static void fogStart(float f) {
        if (f != FOG.start) {
            FOG.start = f;
            GL11.glFogf(2915, f);
        }
    }

    public static void fogEnd(float f) {
        if (f != FOG.end) {
            FOG.end = f;
            GL11.glFogf(2916, f);
        }
    }

    public static void enableCull() {
        CULL.state.enable();
    }

    public static void disableCull() {
        CULL.state.disable();
    }

    public static void cullFace(int i) {
        if (i != CULL.mode) {
            CULL.mode = i;
            GL11.glCullFace(i);
        }
    }

    public static void enablePolygonOffset() {
        POLYGON_OFFSET.fill.enable();
    }

    public static void disablePolygonOffset() {
        POLYGON_OFFSET.fill.disable();
    }

    public static void polygonOffset(float f, float g) {
        if (f != POLYGON_OFFSET.factor || g != POLYGON_OFFSET.units) {
            POLYGON_OFFSET.factor = f;
            POLYGON_OFFSET.units = g;
            GL11.glPolygonOffset(f, g);
        }
    }

    public static void enableColorLogicOp() {
        COLOR_LOGIC.state.enable();
    }

    public static void disableColorLogicOp() {
        COLOR_LOGIC.state.disable();
    }

    public static void logicOp(int i) {
        if (i != COLOR_LOGIC.op) {
            COLOR_LOGIC.op = i;
            GL11.glLogicOp(i);
        }
    }

    public static void enableTexGen(GlStateManager.TexGenMode texGenMode) {
        getTexGenCoord(texGenMode).state.enable();
    }

    public static void disableTexGen(GlStateManager.TexGenMode texGenMode) {
        getTexGenCoord(texGenMode).state.disable();
    }

    public static void texGenMode(GlStateManager.TexGenMode texGenMode, int i) {
        GlStateManager.TexGenCoord texGenCoord = getTexGenCoord(texGenMode);
        if (i != texGenCoord.mode) {
            texGenCoord.mode = i;
            GL11.glTexGeni(texGenCoord.coord, 9472, i);
        }
    }

    public static void texGenParam(GlStateManager.TexGenMode texGenMode, int i, FloatBuffer floatBuffer) {
        GL11.glTexGen(getTexGenCoord(texGenMode).coord, i, floatBuffer);
    }

    private static GlStateManager.TexGenCoord getTexGenCoord(GlStateManager.TexGenMode texGenMode) {
        switch (texGenMode) {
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

    public static void activeTexture(int i) {
        if (texture != i - GLX.GL_TEXTURE0) {
            texture = i - GLX.GL_TEXTURE0;
            GLX.activeTexture(i);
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

    public static void deleteTextures(int i) {
        GL11.glDeleteTextures(i);

        for (GlStateManager.Texture texture : TEXTURES) {
            if (texture.texture == i) {
                texture.texture = -1;
            }
        }
    }

    public static void bindTexture(int i) {
        if (i != TEXTURES[texture].texture) {
            TEXTURES[texture].texture = i;
            GL11.glBindTexture(3553, i);
        }
    }

    public static void enableNormalize() {
        NORMALIZE.enable();
    }

    public static void disableNormalize() {
        NORMALIZE.disable();
    }

    public static void shadeModel(int i) {
        if (i != shadeModel) {
            shadeModel = i;
            GL11.glShadeModel(i);
        }
    }

    public static void enableRescaleNormal() {
        RESCALE_NORMAL.enable();
    }

    public static void disableRescaleNormal() {
        RESCALE_NORMAL.disable();
    }

    public static void viewport(int i, int j, int k, int l) {
        GL11.glViewport(i, j, k, l);
    }

    public static void colorMask(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl != COLOR_MASK.r || bl2 != COLOR_MASK.g || bl3 != COLOR_MASK.b || bl4 != COLOR_MASK.a) {
            COLOR_MASK.r = bl;
            COLOR_MASK.g = bl2;
            COLOR_MASK.b = bl3;
            COLOR_MASK.a = bl4;
            GL11.glColorMask(bl, bl2, bl3, bl4);
        }
    }

    public static void clearDepth(double d) {
        if (d != CLEAR.depth) {
            CLEAR.depth = d;
            GL11.glClearDepth(d);
        }
    }

    public static void clearColor(float f, float g, float h, float i) {
        if (f != CLEAR.color.r || g != CLEAR.color.g || h != CLEAR.color.b || i != CLEAR.color.a) {
            CLEAR.color.r = f;
            CLEAR.color.g = g;
            CLEAR.color.b = h;
            CLEAR.color.a = i;
            GL11.glClearColor(f, g, h, i);
        }
    }

    public static void clear(int i) {
        GL11.glClear(i);
    }

    public static void matrixMode(int i) {
        GL11.glMatrixMode(i);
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

    public static void getFloat(int i, FloatBuffer floatBuffer) {
        GL11.glGetFloat(i, floatBuffer);
    }

    public static void ortho(double d, double e, double f, double g, double h, double i) {
        GL11.glOrtho(d, e, f, g, h, i);
    }

    public static void rotatef(float f, float g, float h, float i) {
        GL11.glRotatef(f, g, h, i);
    }

    public static void scalef(float f, float g, float h) {
        GL11.glScalef(f, g, h);
    }

    public static void scaled(double d, double e, double f) {
        GL11.glScaled(d, e, f);
    }

    public static void translatef(float f, float g, float h) {
        GL11.glTranslatef(f, g, h);
    }

    public static void translated(double d, double e, double f) {
        GL11.glTranslated(d, e, f);
    }

    public static void multMatrix(FloatBuffer floatBuffer) {
        GL11.glMultMatrix(floatBuffer);
    }

    public static void multMatrix(Quaternion quaternion) {
        multMatrix(store(MATRIX_BUFFER, quaternion));
    }

    public static FloatBuffer store(FloatBuffer floatBuffer, Quaternion quaternion) {
        ((Buffer)floatBuffer).clear();
        float f = quaternion.x * quaternion.x;
        float g = quaternion.x * quaternion.y;
        float h = quaternion.x * quaternion.z;
        float i = quaternion.x * quaternion.w;
        float j = quaternion.y * quaternion.y;
        float k = quaternion.y * quaternion.z;
        float l = quaternion.y * quaternion.w;
        float m = quaternion.z * quaternion.z;
        float n = quaternion.z * quaternion.w;
        floatBuffer.put(1.0F - 2.0F * (j + m));
        floatBuffer.put(2.0F * (g + n));
        floatBuffer.put(2.0F * (h - l));
        floatBuffer.put(0.0F);
        floatBuffer.put(2.0F * (g - n));
        floatBuffer.put(1.0F - 2.0F * (f + m));
        floatBuffer.put(2.0F * (k + i));
        floatBuffer.put(0.0F);
        floatBuffer.put(2.0F * (h + l));
        floatBuffer.put(2.0F * (k - i));
        floatBuffer.put(1.0F - 2.0F * (f + j));
        floatBuffer.put(0.0F);
        floatBuffer.put(0.0F);
        floatBuffer.put(0.0F);
        floatBuffer.put(0.0F);
        floatBuffer.put(1.0F);
        ((Buffer)floatBuffer).rewind();
        return floatBuffer;
    }

    public static void color4f(float f, float g, float h, float i) {
        if (f != COLOR.r || g != COLOR.g || h != COLOR.b || i != COLOR.a) {
            COLOR.r = f;
            COLOR.g = g;
            COLOR.b = h;
            COLOR.a = i;
            GL11.glColor4f(f, g, h, i);
        }
    }

    public static void color3f(float f, float g, float h) {
        color4f(f, g, h, 1.0F);
    }

    public static void clearColor() {
        COLOR.r = COLOR.g = COLOR.b = COLOR.a = -1.0F;
    }

    public static void callList(int i) {
        GL11.glCallList(i);
    }

    public static void setProfile(GlStateManager.Profile profile) {
        profile.apply();
    }

    public static void unsetProfile(GlStateManager.Profile profile) {
        profile.clean();
    }

    static {
        for (int i = 0; i < 8; i++) {
            LIGHT_STATES[i] = new GlStateManager.GlState(16384 + i);
        }

        for (int j = 0; j < 8; j++) {
            TEXTURES[j] = new GlStateManager.Texture();
        }
    }

    @Environment(EnvType.CLIENT)
    static class Alpha {
        public GlStateManager.GlState state = new GlStateManager.GlState(3008);
        public int func = 519;
        public float ref = -1.0F;

        private Alpha() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Blend {
        public GlStateManager.GlState state = new GlStateManager.GlState(3042);
        public int sfactorRGB = 1;
        public int dfactorRGB = 0;
        public int sfactorAlpha = 1;
        public int dfactorAlpha = 0;

        private Blend() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Clear {
        public double depth = 1.0;
        public GlStateManager.Color color = new GlStateManager.Color(0.0F, 0.0F, 0.0F, 0.0F);
        public int stencil = 0;

        private Clear() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Color {
        public float r = 1.0F;
        public float g = 1.0F;
        public float b = 1.0F;
        public float a = 1.0F;

        public Color() {
        }

        public Color(float f, float g, float h, float i) {
            this.r = f;
            this.g = g;
            this.b = h;
            this.a = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorLogicOp {
        public GlStateManager.GlState state = new GlStateManager.GlState(3058);
        public int op = 5379;

        private ColorLogicOp() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMask {
        public boolean r = true;
        public boolean g = true;
        public boolean b = true;
        public boolean a = true;

        private ColorMask() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMaterial {
        public GlStateManager.GlState state = new GlStateManager.GlState(2903);
        public int face = 1032;
        public int mode = 5634;

        private ColorMaterial() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Cull {
        public GlStateManager.GlState state = new GlStateManager.GlState(2884);
        public int mode = 1029;

        private Cull() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Depth {
        public GlStateManager.GlState state = new GlStateManager.GlState(2929);
        public boolean mask = true;
        public int func = 513;

        private Depth() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Fog {
        public GlStateManager.GlState state = new GlStateManager.GlState(2912);
        public int mode = 2048;
        public float density = 1.0F;
        public float start = 0.0F;
        public float end = 1.0F;

        private Fog() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class GlState {
        private final int cap;
        private boolean enabled = false;

        public GlState(int i) {
            this.cap = i;
        }

        public void disable() {
            this.setEnabled(false);
        }

        public void enable() {
            this.setEnabled(true);
        }

        public void setEnabled(boolean bl) {
            if (bl != this.enabled) {
                this.enabled = bl;
                if (bl) {
                    GL11.glEnable(this.cap);
                } else {
                    GL11.glDisable(this.cap);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class PolygonOffset {
        public GlStateManager.GlState fill = new GlStateManager.GlState(32823);
        public GlStateManager.GlState line = new GlStateManager.GlState(10754);
        public float factor = 0.0F;
        public float units = 0.0F;

        private PolygonOffset() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Profile {
        PLAYER_SKIN {
            @Override
            public void apply() {
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            }

            @Override
            public void clean() {
                GlStateManager.disableBlend();
            }
        },
        TRANSPARENT_MODEL {
            @Override
            public void apply() {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            @Override
            public void clean() {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.depthMask(true);
            }
        };

        Profile() {
        }

        public abstract void apply();

        public abstract void clean();
    }

    @Environment(EnvType.CLIENT)
    static class Stencil {
        public GlStateManager.StencilFunc func = new GlStateManager.StencilFunc();
        public int mask = -1;
        public int fail = 7680;
        public int zfail = 7680;
        public int zpass = 7680;

        private Stencil() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilFunc {
        public int func = 519;
        public int ref = 0;
        public int mask = -1;

        private StencilFunc() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class TexGen {
        public GlStateManager.TexGenCoord s = new GlStateManager.TexGenCoord(8192, 3168);
        public GlStateManager.TexGenCoord t = new GlStateManager.TexGenCoord(8193, 3169);
        public GlStateManager.TexGenCoord r = new GlStateManager.TexGenCoord(8194, 3170);
        public GlStateManager.TexGenCoord q = new GlStateManager.TexGenCoord(8195, 3171);

        private TexGen() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class TexGenCoord {
        public GlStateManager.GlState state;
        public int coord;
        public int mode = -1;

        public TexGenCoord(int i, int j) {
            this.coord = i;
            this.state = new GlStateManager.GlState(j);
        }
    }

    @Environment(EnvType.CLIENT)
    public enum TexGenMode {
        S,
        T,
        R,
        Q;
    }

    @Environment(EnvType.CLIENT)
    static class Texture {
        public GlStateManager.GlState state = new GlStateManager.GlState(3553);
        public int texture = 0;

        private Texture() {
        }
    }
}

