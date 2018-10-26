package net.minecraft.client.renderer.system;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.platform.DebugMemoryUntracker;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.util.Utils;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class GlStateManager {
    private static final int LIGHT_COUNT = 8;
    private static final int TEXTURE_COUNT = 8;
    private static final FloatBuffer MATRIX_BUFFER = Utils.make(
        MemoryUtil.memAllocFloat(16), floatBuffer -> DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer))
    );
    private static final FloatBuffer COLOR_BUFFER = Utils.make(
        MemoryUtil.memAllocFloat(4), floatBuffer -> DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer))
    );
    private static final GlStateManager.a ALPHA_TEST = new GlStateManager.a();
    private static final GlStateManager.c LIGHTING = new GlStateManager.c(2896);
    private static final GlStateManager.c[] LIGHT_ENABLE = IntStream.range(0, 8)
        .mapToObj(i -> new GlStateManager.c(16384 + i))
        .toArray(GlStateManager.c[]::new);
    private static final GlStateManager.h COLOR_MATERIAL = new GlStateManager.h();
    private static final GlStateManager.b BLEND = new GlStateManager.b();
    private static final GlStateManager.k DEPTH = new GlStateManager.k();
    private static final GlStateManager.n FOG = new GlStateManager.n();
    private static final GlStateManager.j CULL = new GlStateManager.j();
    private static final GlStateManager.p POLY_OFFSET = new GlStateManager.p();
    private static final GlStateManager.f COLOR_LOGIC = new GlStateManager.f();
    private static final GlStateManager.w TEX_GEN = new GlStateManager.w();
    private static final GlStateManager.d CLEAR = new GlStateManager.d();
    private static final GlStateManager.t STENCIL = new GlStateManager.t();
    private static final GlStateManager.c NORMALIZE = new GlStateManager.c(2977);
    private static int activeTexture;
    private static final GlStateManager.x[] TEXTURES = IntStream.range(0, 8).mapToObj(i -> new GlStateManager.x()).toArray(GlStateManager.x[]::new);
    private static int shadeModel = 7425;
    private static final GlStateManager.c RESCALE_NORMAL = new GlStateManager.c(32826);
    private static final GlStateManager.g COLOR_MASK = new GlStateManager.g();
    private static final GlStateManager.e COLOR = new GlStateManager.e();

    public static void pushLightingAttributes() {
        GL11.glPushAttrib(8256);
    }

    public static void pushTextureAttributes() {
        GL11.glPushAttrib(270336);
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
        LIGHT_ENABLE[i].enable();
    }

    public static void disableLight(int i) {
        LIGHT_ENABLE[i].disable();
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

    public static void light(int i, int j, FloatBuffer floatBuffer) {
        GL11.glLightfv(i, j, floatBuffer);
    }

    public static void lightModel(int i, FloatBuffer floatBuffer) {
        GL11.glLightModelfv(i, floatBuffer);
    }

    public static void normal3f(float f, float g, float h) {
        GL11.glNormal3f(f, g, h);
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

    public static void blendFunc(GlStateManager.r enum_, GlStateManager.l enum_2) {
        blendFunc(enum_.value, enum_2.value);
    }

    public static void blendFunc(int i, int j) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            GL11.glBlendFunc(i, j);
        }
    }

    public static void blendFuncSeparate(GlStateManager.r enum_, GlStateManager.l enum_2, GlStateManager.r enum_3, GlStateManager.l enum_4) {
        blendFuncSeparate(enum_.value, enum_2.value, enum_3.value, enum_4.value);
    }

    public static void blendFuncSeparate(int i, int j, int k, int l) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB || k != BLEND.sfactorAlpha || l != BLEND.dfactorAlpha) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            BLEND.sfactorAlpha = k;
            BLEND.dfactorAlpha = l;
            GLX.glBlendFuncSeparate(i, j, k, l);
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

    public static void fogMode(GlStateManager.m enum_) {
        fogMode(enum_.value);
    }

    private static void fogMode(int i) {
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

    public static void fog(int i, FloatBuffer floatBuffer) {
        GL11.glFogfv(i, floatBuffer);
    }

    public static void fogi(int i, int j) {
        GL11.glFogi(i, j);
    }

    public static void enableCull() {
        CULL.state.enable();
    }

    public static void disableCull() {
        CULL.state.disable();
    }

    public static void cullFace(GlStateManager.i enum_) {
        cullFace(enum_.value);
    }

    private static void cullFace(int i) {
        if (i != CULL.face) {
            CULL.face = i;
            GL11.glCullFace(i);
        }
    }

    public static void polygonMode(int i, int j) {
        GL11.glPolygonMode(i, j);
    }

    public static void enablePolygonOffset() {
        POLY_OFFSET.state.enable();
    }

    public static void disablePolygonOffset() {
        POLY_OFFSET.state.disable();
    }

    public static void enableLineOffset() {
        POLY_OFFSET.fill.enable();
    }

    public static void disableLineOffset() {
        POLY_OFFSET.fill.disable();
    }

    public static void polygonOffset(float f, float g) {
        if (f != POLY_OFFSET.factor || g != POLY_OFFSET.units) {
            POLY_OFFSET.factor = f;
            POLY_OFFSET.units = g;
            GL11.glPolygonOffset(f, g);
        }
    }

    public static void enableColorLogicOp() {
        COLOR_LOGIC.state.enable();
    }

    public static void disableColorLogicOp() {
        COLOR_LOGIC.state.disable();
    }

    public static void logicOp(GlStateManager.o enum_) {
        logicOp(enum_.value);
    }

    public static void logicOp(int i) {
        if (i != COLOR_LOGIC.op) {
            COLOR_LOGIC.op = i;
            GL11.glLogicOp(i);
        }
    }

    public static void enableTexGen(GlStateManager.u enum_) {
        getTexGen(enum_).state.enable();
    }

    public static void disableTexGen(GlStateManager.u enum_) {
        getTexGen(enum_).state.disable();
    }

    public static void texGenMode(GlStateManager.u enum_, int i) {
        GlStateManager.v lvt2 = getTexGen(enum_);
        if (i != lvt2.mode) {
            lvt2.mode = i;
            GL11.glTexGeni(lvt2.coord, 9472, i);
        }
    }

    public static void texGenParam(GlStateManager.u enum_, int i, FloatBuffer floatBuffer) {
        GL11.glTexGenfv(getTexGen(enum_).coord, i, floatBuffer);
    }

    private static GlStateManager.v getTexGen(GlStateManager.u enum_) {
        switch (enum_) {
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
        if (activeTexture != i - GLX.GL_TEXTURE0) {
            activeTexture = i - GLX.GL_TEXTURE0;
            GLX.glActiveTexture(i);
        }
    }

    public static void enableTexture() {
        TEXTURES[activeTexture].state.enable();
    }

    public static void disableTexture() {
        TEXTURES[activeTexture].state.disable();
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

    public static void texParameter(int i, int j, float f) {
        GL11.glTexParameterf(i, j, f);
    }

    public static void texParameter(int i, int j, int k) {
        GL11.glTexParameteri(i, j, k);
    }

    public static int getTexLevelParameter(int i, int j, int k) {
        return GL11.glGetTexLevelParameteri(i, j, k);
    }

    public static int genTexture() {
        return GL11.glGenTextures();
    }

    public static void deleteTexture(int i) {
        GL11.glDeleteTextures(i);

        for (GlStateManager.x lvt4 : TEXTURES) {
            if (lvt4.texture == i) {
                lvt4.texture = -1;
            }
        }
    }

    public static void bindTexture(int i) {
        if (i != TEXTURES[activeTexture].texture) {
            TEXTURES[activeTexture].texture = i;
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
        GlStateManager.y.INSTANCE.x = i;
        GlStateManager.y.INSTANCE.y = j;
        GlStateManager.y.INSTANCE.width = k;
        GlStateManager.y.INSTANCE.height = l;
        GL11.glViewport(i, j, k, l);
    }

    public static void colorMask(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl != COLOR_MASK.f_6410862 || bl2 != COLOR_MASK.f_2994357 || bl3 != COLOR_MASK.f_9242982 || bl4 != COLOR_MASK.f_7467973) {
            COLOR_MASK.f_6410862 = bl;
            COLOR_MASK.f_2994357 = bl2;
            COLOR_MASK.f_9242982 = bl3;
            COLOR_MASK.f_7467973 = bl4;
            GL11.glColorMask(bl, bl2, bl3, bl4);
        }
    }

    public static void stencilFunc(int i, int j, int k) {
        if (i != STENCIL.f_2448841.f_7089620 || i != STENCIL.f_2448841.f_6749550 || i != STENCIL.f_2448841.f_9062318) {
            STENCIL.f_2448841.f_7089620 = i;
            STENCIL.f_2448841.f_6749550 = j;
            STENCIL.f_2448841.f_9062318 = k;
            GL11.glStencilFunc(i, j, k);
        }
    }

    public static void stencilMask(int i) {
        if (i != STENCIL.f_7569078) {
            STENCIL.f_7569078 = i;
            GL11.glStencilMask(i);
        }
    }

    public static void stencilOp(int i, int j, int k) {
        if (i != STENCIL.f_6787652 || j != STENCIL.f_3239727 || k != STENCIL.f_2015089) {
            STENCIL.f_6787652 = i;
            STENCIL.f_3239727 = j;
            STENCIL.f_2015089 = k;
            GL11.glStencilOp(i, j, k);
        }
    }

    public static void clearDepth(double d) {
        if (d != CLEAR.f_4844946) {
            CLEAR.f_4844946 = d;
            GL11.glClearDepth(d);
        }
    }

    public static void clearColor(float f, float g, float h, float i) {
        if (f != CLEAR.f_6858167.f_0131656 || g != CLEAR.f_6858167.f_0955936 || h != CLEAR.f_6858167.f_2993101 || i != CLEAR.f_6858167.f_9396530) {
            CLEAR.f_6858167.f_0131656 = f;
            CLEAR.f_6858167.f_0955936 = g;
            CLEAR.f_6858167.f_2993101 = h;
            CLEAR.f_6858167.f_9396530 = i;
            GL11.glClearColor(f, g, h, i);
        }
    }

    public static void clearStencil(int i) {
        if (i != CLEAR.f_8391095) {
            CLEAR.f_8391095 = i;
            GL11.glClearStencil(i);
        }
    }

    public static void clear(int i) {
        GL11.glClear(i);
        if (Minecraft.IS_MAC) {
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

    public static void getMatrix(int i, FloatBuffer floatBuffer) {
        GL11.glGetFloatv(i, floatBuffer);
    }

    public static Matrix4f getMatrix4f(int i) {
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

    public static void rotatef(float f, float g, float h, float i) {
        GL11.glRotatef(f, g, h, i);
    }

    public static void rotated(double d, double e, double f, double g) {
        GL11.glRotated(d, e, f, g);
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
        GL11.glMultMatrixf(floatBuffer);
    }

    public static void multMatrix(Matrix4f matrix4f) {
        matrix4f.store(MATRIX_BUFFER);
        ((Buffer)MATRIX_BUFFER).rewind();
        GL11.glMultMatrixf(MATRIX_BUFFER);
    }

    public static void color4f(float f, float g, float h, float i) {
        if (f != COLOR.f_0131656 || g != COLOR.f_0955936 || h != COLOR.f_2993101 || i != COLOR.f_9396530) {
            COLOR.f_0131656 = f;
            COLOR.f_0955936 = g;
            COLOR.f_2993101 = h;
            COLOR.f_9396530 = i;
            GL11.glColor4f(f, g, h, i);
        }
    }

    public static void color3f(float f, float g, float h) {
        color4f(f, g, h, 1.0F);
    }

    public static void texCoord2f(float f, float g) {
        GL11.glTexCoord2f(f, g);
    }

    public static void vertex3f(float f, float g, float h) {
        GL11.glVertex3f(f, g, h);
    }

    public static void clearCurrentColor() {
        COLOR.f_0131656 = -1.0F;
        COLOR.f_0955936 = -1.0F;
        COLOR.f_2993101 = -1.0F;
        COLOR.f_9396530 = -1.0F;
    }

    public static void normalPointer(int i, int j, int k) {
        GL11.glNormalPointer(i, j, k);
    }

    public static void normalPointer(int i, int j, ByteBuffer byteBuffer) {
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

    public static void deleteLists(int i, int j) {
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

    public static void setProfile(GlStateManager.q enum_) {
        enum_.m_0745575();
    }

    public static void unsetProfile(GlStateManager.q enum_) {
        enum_.m_3055278();
    }

    @Environment(EnvType.CLIENT)
    static class a {
        public GlStateManager.c state = new GlStateManager.c(3008);
        public int func = 519;
        public float ref = -1.0F;

        private a() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class b {
        public GlStateManager.c state = new GlStateManager.c(3042);
        public int sfactorRGB = 1;
        public int dfactorRGB = 0;
        public int sfactorAlpha = 1;
        public int dfactorAlpha = 0;

        private b() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class c {
        private final int cap;
        private boolean enabled;

        public c(int i) {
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
    static class d {
        public double f_4844946 = 1.0;
        public GlStateManager.e f_6858167 = new GlStateManager.e(0.0F, 0.0F, 0.0F, 0.0F);
        public int f_8391095;

        private d() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class e {
        public float f_0131656 = 1.0F;
        public float f_0955936 = 1.0F;
        public float f_2993101 = 1.0F;
        public float f_9396530 = 1.0F;

        public e() {
            this(1.0F, 1.0F, 1.0F, 1.0F);
        }

        public e(float f, float g, float h, float i) {
            this.f_0131656 = f;
            this.f_0955936 = g;
            this.f_2993101 = h;
            this.f_9396530 = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class f {
        public GlStateManager.c state = new GlStateManager.c(3058);
        public int op = 5379;

        private f() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class g {
        public boolean f_6410862 = true;
        public boolean f_2994357 = true;
        public boolean f_9242982 = true;
        public boolean f_7467973 = true;

        private g() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class h {
        public GlStateManager.c state = new GlStateManager.c(2903);
        public int face = 1032;
        public int mode = 5634;

        private h() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum i {
        f_9662669(1028),
        f_2723445(1029),
        f_8783907(1032);

        public final int value;

        i(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class j {
        public GlStateManager.c state = new GlStateManager.c(2884);
        public int face = 1029;

        private j() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class k {
        public GlStateManager.c state = new GlStateManager.c(2929);
        public boolean mask = true;
        public int func = 513;

        private k() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum l {
        f_0402751(32771),
        f_8856714(32769),
        f_0237758(772),
        f_7684185(774),
        f_4318298(1),
        f_6910644(32772),
        f_5639356(32770),
        f_4026587(773),
        f_2501722(775),
        f_9515699(771),
        f_8207255(769),
        f_2898610(770),
        f_1566083(768),
        f_1370294(0);

        public final int value;

        l(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum m {
        f_6295406(9729),
        f_9724391(2048),
        f_6157648(2049);

        public final int value;

        m(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class n {
        public GlStateManager.c state = new GlStateManager.c(2912);
        public int mode = 2048;
        public float density = 1.0F;
        public float start;
        public float end = 1.0F;

        private n() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum o {
        f_5003251(5377),
        f_1210711(5380),
        f_1569096(5378),
        f_5294198(5376),
        f_8318849(5379),
        f_5433537(5388),
        f_6304550(5385),
        f_9350210(5386),
        f_5712975(5390),
        f_1516769(5381),
        f_7545470(5384),
        f_9670903(5383),
        f_8189721(5389),
        f_1901352(5387),
        f_1656577(5391),
        f_6253547(5382);

        public final int value;

        o(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class p {
        public GlStateManager.c state = new GlStateManager.c(32823);
        public GlStateManager.c fill = new GlStateManager.c(10754);
        public float factor;
        public float units;

        private p() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum q {
        DEFAULT {
            @Override
            public void m_0745575() {
                GlStateManager.disableAlphaTest();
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

                GlStateManager.disableColorMaterial();
                GlStateManager.colorMaterial(1032, 5634);
                GlStateManager.disableDepthTest();
                GlStateManager.depthFunc(513);
                GlStateManager.depthMask(true);
                GlStateManager.disableBlend();
                GlStateManager.blendFunc(GlStateManager.r.f_3216457, GlStateManager.l.f_1370294);
                GlStateManager.blendFuncSeparate(GlStateManager.r.f_3216457, GlStateManager.l.f_1370294, GlStateManager.r.f_3216457, GlStateManager.l.f_1370294);
                GlStateManager.blendEquation(32774);
                GlStateManager.disableFog();
                GlStateManager.fogi(2917, 2048);
                GlStateManager.fogDensity(1.0F);
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(1.0F);
                GlStateManager.fog(2918, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                if (GL.getCapabilities().GL_NV_fog_distance) {
                    GlStateManager.fogi(2917, 34140);
                }

                GlStateManager.polygonOffset(0.0F, 0.0F);
                GlStateManager.disableColorLogicOp();
                GlStateManager.logicOp(5379);
                GlStateManager.disableTexGen(GlStateManager.u.S);
                GlStateManager.texGenMode(GlStateManager.u.S, 9216);
                GlStateManager.texGenParam(GlStateManager.u.S, 9474, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.u.S, 9217, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.u.T);
                GlStateManager.texGenMode(GlStateManager.u.T, 9216);
                GlStateManager.texGenParam(GlStateManager.u.T, 9474, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.u.T, 9217, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.u.R);
                GlStateManager.texGenMode(GlStateManager.u.R, 9216);
                GlStateManager.texGenParam(GlStateManager.u.R, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.u.R, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.u.Q);
                GlStateManager.texGenMode(GlStateManager.u.Q, 9216);
                GlStateManager.texGenParam(GlStateManager.u.Q, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.u.Q, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.activeTexture(0);
                GlStateManager.texParameter(3553, 10240, 9729);
                GlStateManager.texParameter(3553, 10241, 9986);
                GlStateManager.texParameter(3553, 10242, 10497);
                GlStateManager.texParameter(3553, 10243, 10497);
                GlStateManager.texParameter(3553, 33085, 1000);
                GlStateManager.texParameter(3553, 33083, 1000);
                GlStateManager.texParameter(3553, 33082, -1000);
                GlStateManager.texParameter(3553, 34049, 0.0F);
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
                GlStateManager.normal3f(0.0F, 0.0F, 1.0F);
                GlStateManager.polygonMode(1028, 6914);
                GlStateManager.polygonMode(1029, 6914);
            }

            @Override
            public void m_3055278() {
            }
        },
        PLAYER_SKIN {
            @Override
            public void m_0745575() {
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            }

            @Override
            public void m_3055278() {
                GlStateManager.disableBlend();
            }
        },
        TRANSPARENT_MODEL {
            @Override
            public void m_0745575() {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.r.f_1752625, GlStateManager.l.f_9515699);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            @Override
            public void m_3055278() {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.depthMask(true);
            }
        };

        q() {
        }

        public abstract void m_0745575();

        public abstract void m_3055278();
    }

    @Environment(EnvType.CLIENT)
    public enum r {
        f_5189583(32771),
        f_2054210(32769),
        f_3859295(772),
        f_8143117(774),
        f_3216457(1),
        f_3312318(32772),
        f_2975607(32770),
        f_2575193(773),
        f_6228007(775),
        f_5283159(771),
        f_3844407(769),
        f_1752625(770),
        f_0290823(776),
        f_0594138(768),
        f_8999057(0);

        public final int value;

        r(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class s {
        public int f_7089620 = 519;
        public int f_6749550;
        public int f_9062318 = -1;

        private s() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class t {
        public GlStateManager.s f_2448841 = new GlStateManager.s();
        public int f_7569078 = -1;
        public int f_6787652 = 7680;
        public int f_3239727 = 7680;
        public int f_2015089 = 7680;

        private t() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum u {
        S,
        T,
        R,
        Q;
    }

    @Environment(EnvType.CLIENT)
    static class v {
        public GlStateManager.c state;
        public int coord;
        public int mode = -1;

        public v(int i, int j) {
            this.coord = i;
            this.state = new GlStateManager.c(j);
        }
    }

    @Environment(EnvType.CLIENT)
    static class w {
        public GlStateManager.v s = new GlStateManager.v(8192, 3168);
        public GlStateManager.v t = new GlStateManager.v(8193, 3169);
        public GlStateManager.v r = new GlStateManager.v(8194, 3170);
        public GlStateManager.v q = new GlStateManager.v(8195, 3171);

        private w() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class x {
        public GlStateManager.c state = new GlStateManager.c(3553);
        public int texture;

        private x() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum y {
        INSTANCE;

        protected int x;
        protected int y;
        protected int width;
        protected int height;
    }
}

