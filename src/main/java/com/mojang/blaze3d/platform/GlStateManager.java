package com.mojang.blaze3d.platform;

import com.mojang.math.Matrix4f;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class GlStateManager {
    private static final int LIGHT_COUNT = 8;
    private static final int TEXTURE_COUNT = 8;
    private static final FloatBuffer MATRIX_BUFFER = GLX.configure(
        MemoryUtil.memAllocFloat(16), floatBuffer -> DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer))
    );
    private static final FloatBuffer COLOR_BUFFER = GLX.configure(
        MemoryUtil.memAllocFloat(4), floatBuffer -> DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer))
    );
    private static final GlStateManager.Alpha ALPHA_FUNC = new GlStateManager.Alpha();
    private static final GlStateManager.GlState CAP_LIGHTING = new GlStateManager.GlState(2896);
    private static final GlStateManager.GlState[] LIGHTS = IntStream.range(0, 8)
        .mapToObj(i -> new GlStateManager.GlState(16384 + i))
        .toArray(GlStateManager.GlState[]::new);
    private static final GlStateManager.ColorMaterial COLOR_MATERIAL = new GlStateManager.ColorMaterial();
    private static final GlStateManager.Blend BLEND = new GlStateManager.Blend();
    private static final GlStateManager.Depth DEPTH = new GlStateManager.Depth();
    private static final GlStateManager.Fog FOG = new GlStateManager.Fog();
    private static final GlStateManager.Cull CULL = new GlStateManager.Cull();
    private static final GlStateManager.PolygonOffset POLYGON_OFFSET = new GlStateManager.PolygonOffset();
    private static final GlStateManager.ColorLogicOp COLOR_LOGIC_OP = new GlStateManager.ColorLogicOp();
    private static final GlStateManager.TexGen TEXT_GEN = new GlStateManager.TexGen();
    private static final GlStateManager.Clear CLEAR = new GlStateManager.Clear();
    private static final GlStateManager.Stencil STENCIL = new GlStateManager.Stencil();
    private static final GlStateManager.GlState CAP_NORMALIZE = new GlStateManager.GlState(2977);
    private static int boundTexture;
    private static final GlStateManager.Texture[] TEXTURES = IntStream.range(0, 8)
        .mapToObj(i -> new GlStateManager.Texture())
        .toArray(GlStateManager.Texture[]::new);
    private static int shadeModelMode = 7425;
    private static final GlStateManager.GlState RESCALE_NORMAL = new GlStateManager.GlState(32826);
    private static final GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
    private static final GlStateManager.Color COLOR_STATE = new GlStateManager.Color();
    private static final float DEFAULT_ALPHA_CUTOFF = 0.1F;

    public static void pushLightingAttributes() {
        GL11.glPushAttrib(8256);
    }

    public static void pushTextureAttributes() {
        GL11.glPushAttrib(270336);
    }

    public static void pushAttrib() {
        GL11.glPopAttrib();
    }

    public static void disableAlphaFunc() {
        ALPHA_FUNC.state.disable();
    }

    public static void enableAlphaFunc() {
        ALPHA_FUNC.state.enable();
    }

    public static void alphaFunc(int i, float f) {
        if (i != ALPHA_FUNC.func || f != ALPHA_FUNC.ref) {
            ALPHA_FUNC.func = i;
            ALPHA_FUNC.ref = f;
            GL11.glAlphaFunc(i, f);
        }
    }

    public static void enableLighting() {
        CAP_LIGHTING.enable();
    }

    public static void disableLighting() {
        CAP_LIGHTING.disable();
    }

    public static void enableLight(int i) {
        LIGHTS[i].enable();
    }

    public static void disableLight(int i) {
        LIGHTS[i].disable();
    }

    public static void enableColorMaterial() {
        COLOR_MATERIAL.state.enable();
    }

    public static void diableColorMaterial() {
        COLOR_MATERIAL.state.disable();
    }

    public static void colorMaterial(int i, int j) {
        if (i != COLOR_MATERIAL.face || j != COLOR_MATERIAL.mode) {
            COLOR_MATERIAL.face = i;
            COLOR_MATERIAL.mode = j;
            GL11.glColorMaterial(i, j);
        }
    }

    public static void light(int i, int j, FloatBuffer floatBuffer) {
        GL11.glLightfv(i, j, floatBuffer);
    }

    public static void lightModel(int i, FloatBuffer floatBuffer) {
        GL11.glLightModelfv(i, floatBuffer);
    }

    public static void normal(float f, float g, float h) {
        GL11.glNormal3f(f, g, h);
    }

    public static void disableDepth() {
        DEPTH.state.disable();
    }

    public static void enableDepth() {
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

    public static void blendFactor(GlStateManager.SourceFactor sourceFactor, GlStateManager.DestFactor destFactor) {
        blendFunc(sourceFactor.value, destFactor.value);
    }

    public static void blendFunc(int i, int j) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            GL11.glBlendFunc(i, j);
        }
    }

    public static void blendFunc(
        GlStateManager.SourceFactor sourceFactor,
        GlStateManager.DestFactor destFactor,
        GlStateManager.SourceFactor sourceFactor2,
        GlStateManager.DestFactor destFactor2
    ) {
        blendFunc(sourceFactor.value, destFactor.value, sourceFactor2.value, destFactor2.value);
    }

    public static void blendFunc(int i, int j, int k, int l) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB || k != BLEND.sfactorAlpha || l != BLEND.dfactorAlpha) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            BLEND.sfactorAlpha = k;
            BLEND.dfactorAlpha = l;
            GLX.blendFuncSeparate(i, j, k, l);
        }
    }

    public static void blendEquation(int i) {
        GL14.glBlendEquation(i);
    }

    public static void setupSolidRenderingTextureCombine(int i) {
        COLOR_BUFFER.put(0, (i >> 16 & 0xFF) / 255.0F);
        COLOR_BUFFER.put(1, (i >> 8 & 0xFF) / 255.0F);
        COLOR_BUFFER.put(2, (i >> 0 & 0xFF) / 255.0F);
        COLOR_BUFFER.put(3, (i >> 24 & 0xFF) / 255.0F);
        texEnv(8960, 8705, COLOR_BUFFER);
        texEnv(8960, 8704, 34160);
        texEnv(8960, 34161, 7681);
        texEnv(8960, 34176, 34166);
        texEnv(8960, 34192, 768);
        texEnv(8960, 34162, 7681);
        texEnv(8960, 34184, 5890);
        texEnv(8960, 34200, 770);
    }

    public static void tearDownSolidRenderingTextureCombine() {
        texEnv(8960, 8704, 8448);
        texEnv(8960, 34161, 8448);
        texEnv(8960, 34162, 8448);
        texEnv(8960, 34176, 5890);
        texEnv(8960, 34184, 5890);
        texEnv(8960, 34192, 768);
        texEnv(8960, 34200, 770);
    }

    public static void enableFog() {
        FOG.state.enable();
    }

    public static void disableFog() {
        FOG.state.disable();
    }

    public static void setFogMode(GlStateManager.FogMode fogMode) {
        setFogMode(fogMode.value);
    }

    private static void setFogMode(int i) {
        if (i != FOG.mode) {
            FOG.mode = i;
            GL11.glFogi(2917, i);
        }
    }

    public static void setFogDensity(float f) {
        if (f != FOG.density) {
            FOG.density = f;
            GL11.glFogf(2914, f);
        }
    }

    public static void setFogStart(float f) {
        if (f != FOG.start) {
            FOG.start = f;
            GL11.glFogf(2915, f);
        }
    }

    public static void setFogEnd(float f) {
        if (f != FOG.end) {
            FOG.end = f;
            GL11.glFogf(2916, f);
        }
    }

    public static void fog(int i, FloatBuffer floatBuffer) {
        GL11.glFogfv(i, floatBuffer);
    }

    public static void fog(int i, int j) {
        GL11.glFogi(i, j);
    }

    public static void enableCull() {
        CULL.state.enable();
    }

    public static void disableCull() {
        CULL.state.disable();
    }

    public static void setCullFace(GlStateManager.CullFace cullFace) {
        setCullFace(cullFace.value);
    }

    private static void setCullFace(int i) {
        if (i != CULL.face) {
            CULL.face = i;
            GL11.glCullFace(i);
        }
    }

    public static void polygonMode(int i, int j) {
        GL11.glPolygonMode(i, j);
    }

    public static void enablePolygonOffset() {
        POLYGON_OFFSET.state.enable();
    }

    public static void disablePolygonOffset() {
        POLYGON_OFFSET.state.disable();
    }

    public static void enablePolygonOffsetFill() {
        POLYGON_OFFSET.fill.enable();
    }

    public static void disablePolygonOffsetFill() {
        POLYGON_OFFSET.fill.disable();
    }

    public static void polygonOffset(float f, float g) {
        if (f != POLYGON_OFFSET.factor || g != POLYGON_OFFSET.units) {
            POLYGON_OFFSET.factor = f;
            POLYGON_OFFSET.units = g;
            GL11.glPolygonOffset(f, g);
        }
    }

    public static void enableColorLogOp() {
        COLOR_LOGIC_OP.state.enable();
    }

    public static void disableColorLogOp() {
        COLOR_LOGIC_OP.state.disable();
    }

    public static void logicOp(GlStateManager.LogicOp logicOp) {
        logicOp(logicOp.value);
    }

    public static void logicOp(int i) {
        if (i != COLOR_LOGIC_OP.op) {
            COLOR_LOGIC_OP.op = i;
            GL11.glLogicOp(i);
        }
    }

    public static void enableTexGenMode(GlStateManager.TexGenMode texGenMode) {
        texGenStateFor(texGenMode).state.enable();
    }

    public static void disableTexGenMode(GlStateManager.TexGenMode texGenMode) {
        texGenStateFor(texGenMode).state.disable();
    }

    public static void texGen(GlStateManager.TexGenMode texGenMode, int i) {
        GlStateManager.TexGenCoord texGenCoord = texGenStateFor(texGenMode);
        if (i != texGenCoord.mode) {
            texGenCoord.mode = i;
            GL11.glTexGeni(texGenCoord.coord, 9472, i);
        }
    }

    public static void texGen(GlStateManager.TexGenMode texGenMode, int i, FloatBuffer floatBuffer) {
        GL11.glTexGenfv(texGenStateFor(texGenMode).coord, i, floatBuffer);
    }

    private static GlStateManager.TexGenCoord texGenStateFor(GlStateManager.TexGenMode texGenMode) {
        switch (texGenMode) {
            case S:
                return TEXT_GEN.s;
            case T:
                return TEXT_GEN.t;
            case R:
                return TEXT_GEN.r;
            case Q:
                return TEXT_GEN.q;
            default:
                return TEXT_GEN.s;
        }
    }

    public static void activeTexture(int i) {
        if (boundTexture != i - GLX.GL_TEXTURE0) {
            boundTexture = i - GLX.GL_TEXTURE0;
            GLX.activeTexture(i);
        }
    }

    public static void enableBoundTexture() {
        TEXTURES[boundTexture].state.enable();
    }

    public static void disableBoundTexture() {
        TEXTURES[boundTexture].state.disable();
    }

    public static void texEnv(int i, int j, FloatBuffer floatBuffer) {
        GL11.glTexEnvfv(i, j, floatBuffer);
    }

    public static void texEnv(int i, int j, int k) {
        GL11.glTexEnvi(i, j, k);
    }

    public static void texEnv(int i, int j, float f) {
        GL11.glTexEnvf(i, j, f);
    }

    public static void texParam(int i, int j, float f) {
        GL11.glTexParameterf(i, j, f);
    }

    public static void texParam(int i, int j, int k) {
        GL11.glTexParameteri(i, j, k);
    }

    public static int getTexLevelParam(int i, int j, int k) {
        return GL11.glGetTexLevelParameteri(i, j, k);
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
        if (i != TEXTURES[boundTexture].texture) {
            TEXTURES[boundTexture].texture = i;
            GL11.glBindTexture(3553, i);
        }
    }

    public static void texImage2D(int i, int j, int k, int l, int m, int n, int o, int p, @Nullable IntBuffer intBuffer) {
        GL11.glTexImage2D(i, j, k, l, m, n, o, p, intBuffer);
    }

    public static void texSubImage2D(int i, int j, int k, int l, int m, int n, int o, int p, long q) {
        GL11.glTexSubImage2D(i, j, k, l, m, n, o, p, q);
    }

    public static void copyTexSubImage2D(int i, int j, int k, int l, int m, int n, int o, int p) {
        GL11.glCopyTexSubImage2D(i, j, k, l, m, n, o, p);
    }

    public static void getTexImage(int i, int j, int k, int l, long m) {
        GL11.glGetTexImage(i, j, k, l, m);
    }

    public static void enableNormalize() {
        CAP_NORMALIZE.enable();
    }

    public static void disableNormalize() {
        CAP_NORMALIZE.disable();
    }

    public static void shadeModel(int i) {
        if (i != shadeModelMode) {
            shadeModelMode = i;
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
        GlStateManager.Viewport.INSTANCE.x = i;
        GlStateManager.Viewport.INSTANCE.y = j;
        GlStateManager.Viewport.INSTANCE.width = k;
        GlStateManager.Viewport.INSTANCE.height = l;
        GL11.glViewport(i, j, k, l);
    }

    public static void colorMask(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl != COLOR_MASK.red || bl2 != COLOR_MASK.green || bl3 != COLOR_MASK.blue || bl4 != COLOR_MASK.alpha) {
            COLOR_MASK.red = bl;
            COLOR_MASK.green = bl2;
            COLOR_MASK.blue = bl3;
            COLOR_MASK.alpha = bl4;
            GL11.glColorMask(bl, bl2, bl3, bl4);
        }
    }

    public static void stencilFunc(int i, int j, int k) {
        if (i != STENCIL.state.func || i != STENCIL.state.ref || i != STENCIL.state.mask) {
            STENCIL.state.func = i;
            STENCIL.state.ref = j;
            STENCIL.state.mask = k;
            GL11.glStencilFunc(i, j, k);
        }
    }

    public static void stencilMask(int i) {
        if (i != STENCIL.mask) {
            STENCIL.mask = i;
            GL11.glStencilMask(i);
        }
    }

    public static void stencilOp(int i, int j, int k) {
        if (i != STENCIL.sfail || j != STENCIL.dpfail || k != STENCIL.dppass) {
            STENCIL.sfail = i;
            STENCIL.dpfail = j;
            STENCIL.dppass = k;
            GL11.glStencilOp(i, j, k);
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

    public static void clearStenci(int i) {
        if (i != CLEAR.stencil) {
            CLEAR.stencil = i;
            GL11.glClearStencil(i);
        }
    }

    public static void clear(int i, boolean bl) {
        GL11.glClear(i);
        if (bl) {
            getError();
        }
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
        GL11.glGetFloatv(i, floatBuffer);
    }

    public static Matrix4f m_18469628(int i) {
        GL11.glGetFloatv(i, MATRIX_BUFFER);
        ((Buffer)MATRIX_BUFFER).rewind();
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.load(MATRIX_BUFFER);
        ((Buffer)MATRIX_BUFFER).rewind();
        return matrix4f;
    }

    public static void ortho(double d, double e, double f, double g, double h, double i) {
        GL11.glOrtho(d, e, f, g, h, i);
    }

    public static void rotate(float f, float g, float h, float i) {
        GL11.glRotatef(f, g, h, i);
    }

    public static void roate(double d, double e, double f, double g) {
        GL11.glRotated(d, e, f, g);
    }

    public static void scale(float f, float g, float h) {
        GL11.glScalef(f, g, h);
    }

    public static void scale(double d, double e, double f) {
        GL11.glScaled(d, e, f);
    }

    public static void translate(float f, float g, float h) {
        GL11.glTranslatef(f, g, h);
    }

    public static void translate(double d, double e, double f) {
        GL11.glTranslated(d, e, f);
    }

    public static void multMatrix(FloatBuffer floatBuffer) {
        GL11.glMultMatrixf(floatBuffer);
    }

    public static void multMatrix(Matrix4f matrix4f) {
        matrix4f.store(MATRIX_BUFFER);
        ((Buffer)MATRIX_BUFFER).rewind();
        GL11.glMultMatrixf(MATRIX_BUFFER);
    }

    public static void color(float f, float g, float h, float i) {
        if (f != COLOR_STATE.r || g != COLOR_STATE.g || h != COLOR_STATE.b || i != COLOR_STATE.a) {
            COLOR_STATE.r = f;
            COLOR_STATE.g = g;
            COLOR_STATE.b = h;
            COLOR_STATE.a = i;
            GL11.glColor4f(f, g, h, i);
        }
    }

    public static void color(float f, float g, float h) {
        color(f, g, h, 1.0F);
    }

    public static void texCoord(float f, float g) {
        GL11.glTexCoord2f(f, g);
    }

    public static void vertex(float f, float g, float h) {
        GL11.glVertex3f(f, g, h);
    }

    public static void invalidateColorState() {
        COLOR_STATE.r = -1.0F;
        COLOR_STATE.g = -1.0F;
        COLOR_STATE.b = -1.0F;
        COLOR_STATE.a = -1.0F;
    }

    public static void normalPointer(int i, int j, int k) {
        GL11.glNormalPointer(i, j, k);
    }

    public static void nomralPointer(int i, int j, ByteBuffer byteBuffer) {
        GL11.glNormalPointer(i, j, byteBuffer);
    }

    public static void texCoordPointer(int i, int j, int k, int l) {
        GL11.glTexCoordPointer(i, j, k, l);
    }

    public static void texCoordPointer(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glTexCoordPointer(i, j, k, byteBuffer);
    }

    public static void vertexPointer(int i, int j, int k, int l) {
        GL11.glVertexPointer(i, j, k, l);
    }

    public static void vertexPointer(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glVertexPointer(i, j, k, byteBuffer);
    }

    public static void colorPointer(int i, int j, int k, int l) {
        GL11.glColorPointer(i, j, k, l);
    }

    public static void colorPointer(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glColorPointer(i, j, k, byteBuffer);
    }

    public static void disableClientState(int i) {
        GL11.glDisableClientState(i);
    }

    public static void enableClientState(int i) {
        GL11.glEnableClientState(i);
    }

    public static void begin(int i) {
        GL11.glBegin(i);
    }

    public static void end() {
        GL11.glEnd();
    }

    public static void drawArrays(int i, int j, int k) {
        GL11.glDrawArrays(i, j, k);
    }

    public static void lineWidth(float f) {
        GL11.glLineWidth(f);
    }

    public static void callList(int i) {
        GL11.glCallList(i);
    }

    public static void deleteList(int i, int j) {
        GL11.glDeleteLists(i, j);
    }

    public static void newList(int i, int j) {
        GL11.glNewList(i, j);
    }

    public static void endList() {
        GL11.glEndList();
    }

    public static int genLists(int i) {
        return GL11.glGenLists(i);
    }

    public static void pixelStore(int i, int j) {
        GL11.glPixelStorei(i, j);
    }

    public static void pixelTransfer(int i, float f) {
        GL11.glPixelTransferf(i, f);
    }

    public static void readPixels(int i, int j, int k, int l, int m, int n, ByteBuffer byteBuffer) {
        GL11.glReadPixels(i, j, k, l, m, n, byteBuffer);
    }

    public static void readPixels(int i, int j, int k, int l, int m, int n, long o) {
        GL11.glReadPixels(i, j, k, l, m, n, o);
    }

    public static int getError() {
        return GL11.glGetError();
    }

    public static String getString(int i) {
        return GL11.glGetString(i);
    }

    public static void getInteger(int i, IntBuffer intBuffer) {
        GL11.glGetIntegerv(i, intBuffer);
    }

    public static int getInteger(int i) {
        return GL11.glGetInteger(i);
    }

    public static void setProfile(GlStateManager.Profile profile) {
        profile.enable();
    }

    public static void unsetProfile(GlStateManager.Profile profile) {
        profile.disable();
    }

    @Environment(EnvType.CLIENT)
    static class Alpha {
        public final GlStateManager.GlState state = new GlStateManager.GlState(3008);
        public int func = 519;
        public float ref = -1.0F;

        private Alpha() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Blend {
        public final GlStateManager.GlState state = new GlStateManager.GlState(3042);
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
        public final GlStateManager.Color color = new GlStateManager.Color(0.0F, 0.0F, 0.0F, 0.0F);
        public int stencil;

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
            this(1.0F, 1.0F, 1.0F, 1.0F);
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
        public final GlStateManager.GlState state = new GlStateManager.GlState(3058);
        public int op = 5379;

        private ColorLogicOp() {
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
    static class ColorMaterial {
        public final GlStateManager.GlState state = new GlStateManager.GlState(2903);
        public int face = 1032;
        public int mode = 5634;

        private ColorMaterial() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Cull {
        public final GlStateManager.GlState state = new GlStateManager.GlState(2884);
        public int face = 1029;

        private Cull() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum CullFace {
        FRONT(1028),
        BACK(1029),
        FRONT_AND_BACK(1032);

        public final int value;

        CullFace(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Depth {
        public final GlStateManager.GlState state = new GlStateManager.GlState(2929);
        public boolean mask = true;
        public int func = 513;

        private Depth() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum DestFactor {
        CONSTANT_ALPHA(32771),
        CONSTANT_COLOR(32769),
        DST_ALPHA(772),
        DST_COLOR(774),
        ONE(1),
        ONE_MINUS_CONSTANT_ALPHA(32772),
        ONE_MINUS_CONSTANT_COLOR(32770),
        ONE_MINUS_DST_ALPHA(773),
        ONE_MINUS_DST_COLOR(775),
        ONE_MINUS_SRC_ALPHA(771),
        ONE_MINUS_SRC_COLOR(769),
        SRC_ALPHA(770),
        SRC_COLOR(768),
        ZERO(0);

        public final int value;

        DestFactor(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Fog {
        public final GlStateManager.GlState state = new GlStateManager.GlState(2912);
        public int mode = 2048;
        public float density = 1.0F;
        public float start;
        public float end = 1.0F;

        private Fog() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum FogMode {
        LINEAR(9729),
        EXP(2048),
        EXP2(2049);

        public final int value;

        FogMode(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class GlState {
        private final int cap;
        private boolean enabled;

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
    public enum LogicOp {
        AND(5377),
        AND_INVERTED(5380),
        AND_REVERSE(5378),
        CLEAR(5376),
        COPY(5379),
        COPY_INVERTED(5388),
        EQUIV(5385),
        INVERT(5386),
        NAND(5390),
        NOOP(5381),
        NOR(5384),
        OR(5383),
        OR_INVERTED(5389),
        OR_REVERSE(5387),
        SET(5391),
        XOR(5382);

        public final int value;

        LogicOp(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class PolygonOffset {
        public final GlStateManager.GlState state = new GlStateManager.GlState(32823);
        public final GlStateManager.GlState fill = new GlStateManager.GlState(10754);
        public float factor;
        public float units;

        private PolygonOffset() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Profile {
        DEFAULT {
            @Override
            public void enable() {
                GlStateManager.disableAlphaFunc();
                GlStateManager.alphaFunc(519, 0.0F);
                GlStateManager.disableLighting();
                GlStateManager.lightModel(2899, Lighting.getBuffer(0.2F, 0.2F, 0.2F, 1.0F));

                for (int i = 0; i < 8; i++) {
                    GlStateManager.disableLight(i);
                    GlStateManager.light(16384 + i, 4608, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
                    GlStateManager.light(16384 + i, 4611, Lighting.getBuffer(0.0F, 0.0F, 1.0F, 0.0F));
                    if (i == 0) {
                        GlStateManager.light(16384 + i, 4609, Lighting.getBuffer(1.0F, 1.0F, 1.0F, 1.0F));
                        GlStateManager.light(16384 + i, 4610, Lighting.getBuffer(1.0F, 1.0F, 1.0F, 1.0F));
                    } else {
                        GlStateManager.light(16384 + i, 4609, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
                        GlStateManager.light(16384 + i, 4610, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
                    }
                }

                GlStateManager.diableColorMaterial();
                GlStateManager.colorMaterial(1032, 5634);
                GlStateManager.disableDepth();
                GlStateManager.depthFunc(513);
                GlStateManager.depthMask(true);
                GlStateManager.disableBlend();
                GlStateManager.blendFactor(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                GlStateManager.blendFunc(
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
                );
                GlStateManager.blendEquation(32774);
                GlStateManager.disableFog();
                GlStateManager.fog(2917, 2048);
                GlStateManager.setFogDensity(1.0F);
                GlStateManager.setFogStart(0.0F);
                GlStateManager.setFogEnd(1.0F);
                GlStateManager.fog(2918, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                if (GL.getCapabilities().GL_NV_fog_distance) {
                    GlStateManager.fog(2917, 34140);
                }

                GlStateManager.polygonOffset(0.0F, 0.0F);
                GlStateManager.disableColorLogOp();
                GlStateManager.logicOp(5379);
                GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.S);
                GlStateManager.texGen(GlStateManager.TexGenMode.S, 9216);
                GlStateManager.texGen(GlStateManager.TexGenMode.S, 9474, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGen(GlStateManager.TexGenMode.S, 9217, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.T);
                GlStateManager.texGen(GlStateManager.TexGenMode.T, 9216);
                GlStateManager.texGen(GlStateManager.TexGenMode.T, 9474, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.texGen(GlStateManager.TexGenMode.T, 9217, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.R);
                GlStateManager.texGen(GlStateManager.TexGenMode.R, 9216);
                GlStateManager.texGen(GlStateManager.TexGenMode.R, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGen(GlStateManager.TexGenMode.R, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.Q);
                GlStateManager.texGen(GlStateManager.TexGenMode.Q, 9216);
                GlStateManager.texGen(GlStateManager.TexGenMode.Q, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGen(GlStateManager.TexGenMode.Q, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.activeTexture(0);
                GlStateManager.texParam(3553, 10240, 9729);
                GlStateManager.texParam(3553, 10241, 9986);
                GlStateManager.texParam(3553, 10242, 10497);
                GlStateManager.texParam(3553, 10243, 10497);
                GlStateManager.texParam(3553, 33085, 1000);
                GlStateManager.texParam(3553, 33083, 1000);
                GlStateManager.texParam(3553, 33082, -1000);
                GlStateManager.texParam(3553, 34049, 0.0F);
                GlStateManager.texEnv(8960, 8704, 8448);
                GlStateManager.texEnv(8960, 8705, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texEnv(8960, 34161, 8448);
                GlStateManager.texEnv(8960, 34162, 8448);
                GlStateManager.texEnv(8960, 34176, 5890);
                GlStateManager.texEnv(8960, 34177, 34168);
                GlStateManager.texEnv(8960, 34178, 34166);
                GlStateManager.texEnv(8960, 34184, 5890);
                GlStateManager.texEnv(8960, 34185, 34168);
                GlStateManager.texEnv(8960, 34186, 34166);
                GlStateManager.texEnv(8960, 34192, 768);
                GlStateManager.texEnv(8960, 34193, 768);
                GlStateManager.texEnv(8960, 34194, 770);
                GlStateManager.texEnv(8960, 34200, 770);
                GlStateManager.texEnv(8960, 34201, 770);
                GlStateManager.texEnv(8960, 34202, 770);
                GlStateManager.texEnv(8960, 34163, 1.0F);
                GlStateManager.texEnv(8960, 3356, 1.0F);
                GlStateManager.disableNormalize();
                GlStateManager.shadeModel(7425);
                GlStateManager.disableRescaleNormal();
                GlStateManager.colorMask(true, true, true, true);
                GlStateManager.clearDepth(1.0);
                GlStateManager.lineWidth(1.0F);
                GlStateManager.normal(0.0F, 0.0F, 1.0F);
                GlStateManager.polygonMode(1028, 6914);
                GlStateManager.polygonMode(1029, 6914);
            }

            @Override
            public void disable() {
            }
        },
        PLAYER_SKIN {
            @Override
            public void enable() {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771, 1, 0);
            }

            @Override
            public void disable() {
                GlStateManager.disableBlend();
            }
        },
        TRANSPARENT_MODEL {
            @Override
            public void enable() {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            @Override
            public void disable() {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.depthMask(true);
            }
        };

        Profile() {
        }

        public abstract void enable();

        public abstract void disable();
    }

    @Environment(EnvType.CLIENT)
    public enum SourceFactor {
        CONSTANT_ALPHA(32771),
        CONSTANT_COLOR(32769),
        DST_ALPHA(772),
        DST_COLOR(774),
        ONE(1),
        ONE_MINUS_CONSTANT_ALPHA(32772),
        ONE_MINUS_CONSTANT_COLOR(32770),
        ONE_MINUS_DST_ALPHA(773),
        ONE_MINUS_DST_COLOR(775),
        ONE_MINUS_SRC_ALPHA(771),
        ONE_MINUS_SRC_COLOR(769),
        SRC_ALPHA(770),
        SRC_ALPHA_SATURATE(776),
        SRC_COLOR(768),
        ZERO(0);

        public final int value;

        SourceFactor(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Stencil {
        public final GlStateManager.StencilFunc state = new GlStateManager.StencilFunc();
        public int mask = -1;
        public int sfail = 7680;
        public int dpfail = 7680;
        public int dppass = 7680;

        private Stencil() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilFunc {
        public int func = 519;
        public int ref;
        public int mask = -1;

        private StencilFunc() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class TexGen {
        public final GlStateManager.TexGenCoord s = new GlStateManager.TexGenCoord(8192, 3168);
        public final GlStateManager.TexGenCoord t = new GlStateManager.TexGenCoord(8193, 3169);
        public final GlStateManager.TexGenCoord r = new GlStateManager.TexGenCoord(8194, 3170);
        public final GlStateManager.TexGenCoord q = new GlStateManager.TexGenCoord(8195, 3171);

        private TexGen() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class TexGenCoord {
        public final GlStateManager.GlState state;
        public final int coord;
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
        public final GlStateManager.GlState state = new GlStateManager.GlState(3553);
        public int texture;

        private Texture() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Viewport {
        INSTANCE;

        protected int x;
        protected int y;
        protected int width;
        protected int height;
    }
}

