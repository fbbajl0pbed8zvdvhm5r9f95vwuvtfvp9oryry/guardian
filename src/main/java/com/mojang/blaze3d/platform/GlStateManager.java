package com.mojang.blaze3d.platform;

import com.mojang.math.Matrix4f;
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
    private static final FloatBuffer MATRIX_BUFFER = (FloatBuffer)GLX.make(MemoryUtil.memAllocFloat(16), (floatBuffer) -> {
        DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer));
    });
    private static final FloatBuffer COLOR_BUFFER = (FloatBuffer)GLX.make(MemoryUtil.memAllocFloat(4), (floatBuffer) -> {
        DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer));
    });
    private static final AlphaState ALPHA_TEST = new AlphaState();
    private static final BooleanState LIGHTING = new BooleanState(2896);
    private static final BooleanState[] LIGHT_ENABLE = (BooleanState[])IntStream.range(0, 8).mapToObj((i) -> {
        return new BooleanState(16384 + i);
    }).toArray((i) -> {
        return new BooleanState[i];
    });
    private static final ColorMaterialState COLOR_MATERIAL = new ColorMaterialState();
    private static final BlendState BLEND = new BlendState();
    private static final DepthState DEPTH = new DepthState();
    private static final FogState FOG = new FogState();
    private static final CullState CULL = new CullState();
    private static final PolygonOffsetState POLY_OFFSET = new PolygonOffsetState();
    private static final ColorLogicState COLOR_LOGIC = new ColorLogicState();
    private static final TexGenState TEX_GEN = new TexGenState();
    private static final ClearState CLEAR = new ClearState();
    private static final StencilState STENCIL = new StencilState();
    private static final BooleanState NORMALIZE = new BooleanState(2977);
    private static int activeTexture;
    private static final TextureState[] TEXTURES = (TextureState[])IntStream.range(0, 8).mapToObj((i) -> {
        return new TextureState();
    }).toArray((i) -> {
        return new TextureState[i];
    });
    private static int shadeModel = 7425;
    private static final BooleanState RESCALE_NORMAL = new BooleanState(32826);
    private static final ColorMask COLOR_MASK = new ColorMask();
    private static final Color COLOR = new Color();
    private static final float DEFAULTALPHACUTOFF = 0.1F;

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
        ALPHA_TEST.mode.disable();
    }

    public static void enableAlphaTest() {
        ALPHA_TEST.mode.enable();
    }

    public static void alphaFunc(int i, float f) {
        if (i != ALPHA_TEST.func || f != ALPHA_TEST.reference) {
            ALPHA_TEST.func = i;
            ALPHA_TEST.reference = f;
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
        COLOR_MATERIAL.enable.enable();
    }

    public static void disableColorMaterial() {
        COLOR_MATERIAL.enable.disable();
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
        DEPTH.mode.disable();
    }

    public static void enableDepthTest() {
        DEPTH.mode.enable();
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
        BLEND.mode.disable();
    }

    public static void enableBlend() {
        BLEND.mode.enable();
    }

    public static void blendFunc(SourceFactor sourceFactor, DestFactor destFactor) {
        blendFunc(sourceFactor.value, destFactor.value);
    }

    public static void blendFunc(int i, int j) {
        if (i != BLEND.srcRgb || j != BLEND.dstRgb) {
            BLEND.srcRgb = i;
            BLEND.dstRgb = j;
            GL11.glBlendFunc(i, j);
        }

    }

    public static void blendFuncSeparate(SourceFactor sourceFactor, DestFactor destFactor, SourceFactor sourceFactor2, DestFactor destFactor2) {
        blendFuncSeparate(sourceFactor.value, destFactor.value, sourceFactor2.value, destFactor2.value);
    }

    public static void blendFuncSeparate(int i, int j, int k, int l) {
        if (i != BLEND.srcRgb || j != BLEND.dstRgb || k != BLEND.srcAlpha || l != BLEND.dstAlpha) {
            BLEND.srcRgb = i;
            BLEND.dstRgb = j;
            BLEND.srcAlpha = k;
            BLEND.dstAlpha = l;
            GLX.glBlendFuncSeparate(i, j, k, l);
        }

    }

    public static void blendEquation(int i) {
        GL14.glBlendEquation(i);
    }

    public static void setupSolidRenderingTextureCombine(int i) {
        COLOR_BUFFER.put(0, (float)(i >> 16 & 255) / 255.0F);
        COLOR_BUFFER.put(1, (float)(i >> 8 & 255) / 255.0F);
        COLOR_BUFFER.put(2, (float)(i >> 0 & 255) / 255.0F);
        COLOR_BUFFER.put(3, (float)(i >> 24 & 255) / 255.0F);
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
        FOG.enable.enable();
    }

    public static void disableFog() {
        FOG.enable.disable();
    }

    public static void fogMode(FogMode fogMode) {
        fogMode(fogMode.value);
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
        CULL.enable.enable();
    }

    public static void disableCull() {
        CULL.enable.disable();
    }

    public static void cullFace(CullFace cullFace) {
        cullFace(cullFace.value);
    }

    private static void cullFace(int i) {
        if (i != CULL.mode) {
            CULL.mode = i;
            GL11.glCullFace(i);
        }

    }

    public static void polygonMode(int i, int j) {
        GL11.glPolygonMode(i, j);
    }

    public static void enablePolygonOffset() {
        POLY_OFFSET.fill.enable();
    }

    public static void disablePolygonOffset() {
        POLY_OFFSET.fill.disable();
    }

    public static void enableLineOffset() {
        POLY_OFFSET.line.enable();
    }

    public static void disableLineOffset() {
        POLY_OFFSET.line.disable();
    }

    public static void polygonOffset(float f, float g) {
        if (f != POLY_OFFSET.factor || g != POLY_OFFSET.units) {
            POLY_OFFSET.factor = f;
            POLY_OFFSET.units = g;
            GL11.glPolygonOffset(f, g);
        }

    }

    public static void enableColorLogicOp() {
        COLOR_LOGIC.enable.enable();
    }

    public static void disableColorLogicOp() {
        COLOR_LOGIC.enable.disable();
    }

    public static void logicOp(LogicOp logicOp) {
        logicOp(logicOp.value);
    }

    public static void logicOp(int i) {
        if (i != COLOR_LOGIC.op) {
            COLOR_LOGIC.op = i;
            GL11.glLogicOp(i);
        }

    }

    public static void enableTexGen(TexGen texGen) {
        getTexGen(texGen).enable.enable();
    }

    public static void disableTexGen(TexGen texGen) {
        getTexGen(texGen).enable.disable();
    }

    public static void texGenMode(TexGen texGen, int i) {
        TexGenCoord texGenCoord = getTexGen(texGen);
        if (i != texGenCoord.mode) {
            texGenCoord.mode = i;
            GL11.glTexGeni(texGenCoord.coord, 9472, i);
        }

    }

    public static void texGenParam(TexGen texGen, int i, FloatBuffer floatBuffer) {
        GL11.glTexGenfv(getTexGen(texGen).coord, i, floatBuffer);
    }

    private static TexGenCoord getTexGen(TexGen texGen) {
        switch (texGen) {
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
        TEXTURES[activeTexture].enable.enable();
    }

    public static void disableTexture() {
        TEXTURES[activeTexture].enable.disable();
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
        TextureState[] var1 = TEXTURES;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            TextureState textureState = var1[var3];
            if (textureState.binding == i) {
                textureState.binding = -1;
            }
        }

    }

    public static void bindTexture(int i) {
        if (i != TEXTURES[activeTexture].binding) {
            TEXTURES[activeTexture].binding = i;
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
        if (i != STENCIL.func.func || i != STENCIL.func.ref || i != STENCIL.func.mask) {
            STENCIL.func.func = i;
            STENCIL.func.ref = j;
            STENCIL.func.mask = k;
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
        if (i != STENCIL.fail || j != STENCIL.zfail || k != STENCIL.zpass) {
            STENCIL.fail = i;
            STENCIL.zfail = j;
            STENCIL.zpass = k;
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

    public static void clearStencil(int i) {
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

    public static void getMatrix(int i, FloatBuffer floatBuffer) {
        GL11.glGetFloatv(i, floatBuffer);
    }

    public static Matrix4f getMatrix4f(int i) {
        GL11.glGetFloatv(i, MATRIX_BUFFER);
        MATRIX_BUFFER.rewind();
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.load(MATRIX_BUFFER);
        MATRIX_BUFFER.rewind();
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
        MATRIX_BUFFER.rewind();
        GL11.glMultMatrixf(MATRIX_BUFFER);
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

    public static void texCoord2f(float f, float g) {
        GL11.glTexCoord2f(f, g);
    }

    public static void vertex3f(float f, float g, float h) {
        GL11.glVertex3f(f, g, h);
    }

    public static void clearCurrentColor() {
        COLOR.r = -1.0F;
        COLOR.g = -1.0F;
        COLOR.b = -1.0F;
        COLOR.a = -1.0F;
    }

    public static void normalPointer(int i, int j, int k) {
        GL11.glNormalPointer(i, j, (long)k);
    }

    public static void normalPointer(int i, int j, ByteBuffer byteBuffer) {
        GL11.glNormalPointer(i, j, byteBuffer);
    }

    public static void texCoordPointer(int i, int j, int k, int l) {
        GL11.glTexCoordPointer(i, j, k, (long)l);
    }

    public static void texCoordPointer(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glTexCoordPointer(i, j, k, byteBuffer);
    }

    public static void vertexPointer(int i, int j, int k, int l) {
        GL11.glVertexPointer(i, j, k, (long)l);
    }

    public static void vertexPointer(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glVertexPointer(i, j, k, byteBuffer);
    }

    public static void colorPointer(int i, int j, int k, int l) {
        GL11.glColorPointer(i, j, k, (long)l);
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

    public static void setProfile(Profile profile) {
        profile.apply();
    }

    public static void unsetProfile(Profile profile) {
        profile.clean();
    }

    @Environment(EnvType.CLIENT)
    public static enum Profile {
        DEFAULT {
            public void apply() {
                GlStateManager.disableAlphaTest();
                GlStateManager.alphaFunc(519, 0.0F);
                GlStateManager.disableLighting();
                GlStateManager.lightModel(2899, Lighting.getBuffer(0.2F, 0.2F, 0.2F, 1.0F));

                for(int i = 0; i < 8; ++i) {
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
                GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                GlStateManager.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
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
                GlStateManager.disableTexGen(GlStateManager.TexGen.S);
                GlStateManager.texGenMode(GlStateManager.TexGen.S, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGen.S, 9474, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGen.S, 9217, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.TexGen.T);
                GlStateManager.texGenMode(GlStateManager.TexGen.T, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGen.T, 9474, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGen.T, 9217, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.TexGen.R);
                GlStateManager.texGenMode(GlStateManager.TexGen.R, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGen.R, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGen.R, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.TexGen.Q);
                GlStateManager.texGenMode(GlStateManager.TexGen.Q, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGen.Q, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGen.Q, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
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

            public void clean() {
            }
        },
        PLAYER_SKIN {
            public void apply() {
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            }

            public void clean() {
                GlStateManager.disableBlend();
            }
        },
        TRANSPARENT_MODEL {
            public void apply() {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            public void clean() {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.depthMask(true);
            }
        };

        private Profile() {
        }

        public abstract void apply();

        public abstract void clean();
    }

    @Environment(EnvType.CLIENT)
    public static enum DestFactor {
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

        private DestFactor(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum SourceFactor {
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

        private SourceFactor(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class BooleanState {
        private final int state;
        private boolean enabled;

        public BooleanState(int i) {
            this.state = i;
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
                    GL11.glEnable(this.state);
                } else {
                    GL11.glDisable(this.state);
                }
            }

        }
    }

    @Environment(EnvType.CLIENT)
    static class Color {
        public float r;
        public float g;
        public float b;
        public float a;

        public Color() {
            this(1.0F, 1.0F, 1.0F, 1.0F);
        }

        public Color(float f, float g, float h, float i) {
            this.r = 1.0F;
            this.g = 1.0F;
            this.b = 1.0F;
            this.a = 1.0F;
            this.r = f;
            this.g = g;
            this.b = h;
            this.a = i;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMask {
        public boolean red;
        public boolean green;
        public boolean blue;
        public boolean alpha;

        private ColorMask() {
            this.red = true;
            this.green = true;
            this.blue = true;
            this.alpha = true;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum TexGen {
        S,
        T,
        R,
        Q;
    }

    @Environment(EnvType.CLIENT)
    static class TexGenCoord {
        public final BooleanState enable;
        public final int coord;
        public int mode = -1;

        public TexGenCoord(int i, int j) {
            this.coord = i;
            this.enable = new BooleanState(j);
        }
    }

    @Environment(EnvType.CLIENT)
    static class TexGenState {
        public final TexGenCoord s;
        public final TexGenCoord t;
        public final TexGenCoord r;
        public final TexGenCoord q;

        private TexGenState() {
            this.s = new TexGenCoord(8192, 3168);
            this.t = new TexGenCoord(8193, 3169);
            this.r = new TexGenCoord(8194, 3170);
            this.q = new TexGenCoord(8195, 3171);
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilState {
        public final StencilFunc func;
        public int mask;
        public int fail;
        public int zfail;
        public int zpass;

        private StencilState() {
            this.func = new StencilFunc();
            this.mask = -1;
            this.fail = 7680;
            this.zfail = 7680;
            this.zpass = 7680;
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilFunc {
        public int func;
        public int ref;
        public int mask;

        private StencilFunc() {
            this.func = 519;
            this.mask = -1;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ClearState {
        public double depth;
        public final Color color;
        public int stencil;

        private ClearState() {
            this.depth = 1.0;
            this.color = new Color(0.0F, 0.0F, 0.0F, 0.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorLogicState {
        public final BooleanState enable;
        public int op;

        private ColorLogicState() {
            this.enable = new BooleanState(3058);
            this.op = 5379;
        }
    }

    @Environment(EnvType.CLIENT)
    static class PolygonOffsetState {
        public final BooleanState fill;
        public final BooleanState line;
        public float factor;
        public float units;

        private PolygonOffsetState() {
            this.fill = new BooleanState(32823);
            this.line = new BooleanState(10754);
        }
    }

    @Environment(EnvType.CLIENT)
    static class CullState {
        public final BooleanState enable;
        public int mode;

        private CullState() {
            this.enable = new BooleanState(2884);
            this.mode = 1029;
        }
    }

    @Environment(EnvType.CLIENT)
    static class FogState {
        public final BooleanState enable;
        public int mode;
        public float density;
        public float start;
        public float end;

        private FogState() {
            this.enable = new BooleanState(2912);
            this.mode = 2048;
            this.density = 1.0F;
            this.end = 1.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    static class DepthState {
        public final BooleanState mode;
        public boolean mask;
        public int func;

        private DepthState() {
            this.mode = new BooleanState(2929);
            this.mask = true;
            this.func = 513;
        }
    }

    @Environment(EnvType.CLIENT)
    static class BlendState {
        public final BooleanState mode;
        public int srcRgb;
        public int dstRgb;
        public int srcAlpha;
        public int dstAlpha;

        private BlendState() {
            this.mode = new BooleanState(3042);
            this.srcRgb = 1;
            this.dstRgb = 0;
            this.srcAlpha = 1;
            this.dstAlpha = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMaterialState {
        public final BooleanState enable;
        public int face;
        public int mode;

        private ColorMaterialState() {
            this.enable = new BooleanState(2903);
            this.face = 1032;
            this.mode = 5634;
        }
    }

    @Environment(EnvType.CLIENT)
    static class AlphaState {
        public final BooleanState mode;
        public int func;
        public float reference;

        private AlphaState() {
            this.mode = new BooleanState(3008);
            this.func = 519;
            this.reference = -1.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    static class TextureState {
        public final BooleanState enable;
        public int binding;

        private TextureState() {
            this.enable = new BooleanState(3553);
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Viewport {
        INSTANCE;

        protected int x;
        protected int y;
        protected int width;
        protected int height;
    }

    @Environment(EnvType.CLIENT)
    public static enum LogicOp {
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

        private LogicOp(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum CullFace {
        FRONT(1028),
        BACK(1029),
        FRONT_AND_BACK(1032);

        public final int value;

        private CullFace(int i) {
            this.value = i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum FogMode {
        LINEAR(9729),
        EXP(2048),
        EXP2(2049);

        public final int value;

        private FogMode(int i) {
            this.value = i;
        }
    }
}

