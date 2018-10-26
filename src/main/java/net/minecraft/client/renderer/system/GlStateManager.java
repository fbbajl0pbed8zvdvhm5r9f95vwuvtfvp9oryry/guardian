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
    private static final int f_27062792 = 8;
    private static final int f_61108307 = 8;
    private static final FloatBuffer MATRIX_BUFFER = Utils.make(
        MemoryUtil.memAllocFloat(16), floatBuffer -> DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer))
    );
    private static final FloatBuffer COLOR_BUFFER = Utils.make(
        MemoryUtil.memAllocFloat(4), floatBuffer -> DebugMemoryUntracker.untrack(MemoryUtil.memAddress(floatBuffer))
    );
    private static final GlStateManager.Alpha ALPHA_TEST = new GlStateManager.Alpha();
    private static final GlStateManager.GlState LIGHTING = new GlStateManager.GlState(2896);
    private static final GlStateManager.GlState[] LIGHT_STATES = IntStream.range(0, 8)
        .mapToObj(i -> new GlStateManager.GlState(16384 + i))
        .toArray(GlStateManager.GlState[]::new);
    private static final GlStateManager.ColorMaterial COLOR_MATERIAL = new GlStateManager.ColorMaterial();
    private static final GlStateManager.Blend BLEND = new GlStateManager.Blend();
    private static final GlStateManager.Depth DEPTH = new GlStateManager.Depth();
    private static final GlStateManager.Fog FOG = new GlStateManager.Fog();
    private static final GlStateManager.Cull CULL = new GlStateManager.Cull();
    private static final GlStateManager.PolygonOffset POLYGON_OFFSET = new GlStateManager.PolygonOffset();
    private static final GlStateManager.ColorLogicOp COLOR_LOGIC = new GlStateManager.ColorLogicOp();
    private static final GlStateManager.TexGen TEX_GEN = new GlStateManager.TexGen();
    private static final GlStateManager.Clear CLEAR = new GlStateManager.Clear();
    private static final GlStateManager.Stencil STENCIL = new GlStateManager.Stencil();
    private static final GlStateManager.GlState NORMALIZE = new GlStateManager.GlState(2977);
    private static int texture;
    private static final GlStateManager.Texture[] TEXTURES = IntStream.range(0, 8)
        .mapToObj(i -> new GlStateManager.Texture())
        .toArray(GlStateManager.Texture[]::new);
    private static int shadeModel = 7425;
    private static final GlStateManager.GlState RESCALE_NORMAL = new GlStateManager.GlState(32826);
    private static final GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
    private static final GlStateManager.Color COLOR = new GlStateManager.Color();

    public static void pushLightingAttributes() {
        GL11.glPushAttrib(8256);
    }

    public static void m_73215225() {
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

    public static void blendFunc(GlStateManager.SourceFactor sourceFactor, GlStateManager.DestFactor destFactor) {
        blendFunc(sourceFactor.value, destFactor.value);
    }

    public static void blendFunc(int i, int j) {
        if (i != BLEND.sfactorRGB || j != BLEND.dfactorRGB) {
            BLEND.sfactorRGB = i;
            BLEND.dfactorRGB = j;
            GL11.glBlendFunc(i, j);
        }
    }

    public static void blendFuncSeparate(
        GlStateManager.SourceFactor sourceFactor,
        GlStateManager.DestFactor destFactor,
        GlStateManager.SourceFactor sourceFactor2,
        GlStateManager.DestFactor destFactor2
    ) {
        blendFuncSeparate(sourceFactor.value, destFactor.value, sourceFactor2.value, destFactor2.value);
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

    public static void fogMode(GlStateManager.FogMode fogMode) {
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

    public static void fog(int i, int j) {
        GL11.glFogi(i, j);
    }

    public static void enableCull() {
        CULL.state.enable();
    }

    public static void disableCull() {
        CULL.state.disable();
    }

    public static void cullFace(GlStateManager.CullFace cullFace) {
        cullFace(cullFace.value);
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

    public static void enableColorLogicOp() {
        COLOR_LOGIC.state.enable();
    }

    public static void disableColorLogicOp() {
        COLOR_LOGIC.state.disable();
    }

    public static void logicOp(GlStateManager.LogicOp logicOp) {
        logicOp(logicOp.value);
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
        GL11.glTexGenfv(getTexGenCoord(texGenMode).coord, i, floatBuffer);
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

    public static void texImage2D(int i, int j, int k, int l, int m, int n, int o, int p, @Nullable IntBuffer intBuffer) {
        GL11.glTexImage2D(i, j, k, l, m, n, o, p, intBuffer);
    }

    public static void texSubImage2D(int i, int j, int k, int l, int m, int n, int o, int p, long q) {
        GL11.glTexSubImage2D(i, j, k, l, m, n, o, p, q);
    }

    public static void copyTexSubImage(int i, int j, int k, int l, int m, int n, int o, int p) {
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

    public static void m_61633217(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl != COLOR_MASK.f_26911978 || bl2 != COLOR_MASK.f_25899993 || bl3 != COLOR_MASK.f_13074009 || bl4 != COLOR_MASK.f_87542434) {
            COLOR_MASK.f_26911978 = bl;
            COLOR_MASK.f_25899993 = bl2;
            COLOR_MASK.f_13074009 = bl3;
            COLOR_MASK.f_87542434 = bl4;
            GL11.glColorMask(bl, bl2, bl3, bl4);
        }
    }

    public static void m_77293199(int i, int j, int k) {
        if (i != STENCIL.f_39793188.f_33542524 || i != STENCIL.f_39793188.f_49316975 || i != STENCIL.f_39793188.f_90054541) {
            STENCIL.f_39793188.f_33542524 = i;
            STENCIL.f_39793188.f_49316975 = j;
            STENCIL.f_39793188.f_90054541 = k;
            GL11.glStencilFunc(i, j, k);
        }
    }

    public static void m_70792911(int i) {
        if (i != STENCIL.f_58154679) {
            STENCIL.f_58154679 = i;
            GL11.glStencilMask(i);
        }
    }

    public static void m_28388120(int i, int j, int k) {
        if (i != STENCIL.f_48634417 || j != STENCIL.f_99887592 || k != STENCIL.f_66970307) {
            STENCIL.f_48634417 = i;
            STENCIL.f_99887592 = j;
            STENCIL.f_66970307 = k;
            GL11.glStencilOp(i, j, k);
        }
    }

    public static void m_36537441(double d) {
        if (d != CLEAR.f_58816562) {
            CLEAR.f_58816562 = d;
            GL11.glClearDepth(d);
        }
    }

    public static void m_50954362(float f, float g, float h, float i) {
        if (f != CLEAR.f_93911007.f_50730622 || g != CLEAR.f_93911007.f_19852135 || h != CLEAR.f_93911007.f_24032310 || i != CLEAR.f_93911007.f_38592913) {
            CLEAR.f_93911007.f_50730622 = f;
            CLEAR.f_93911007.f_19852135 = g;
            CLEAR.f_93911007.f_24032310 = h;
            CLEAR.f_93911007.f_38592913 = i;
            GL11.glClearColor(f, g, h, i);
        }
    }

    public static void m_76341432(int i) {
        if (i != CLEAR.f_93130936) {
            CLEAR.f_93130936 = i;
            GL11.glClearStencil(i);
        }
    }

    public static void m_10221654(int i) {
        GL11.glClear(i);
        if (Minecraft.IS_MAC) {
            m_07769953();
        }
    }

    public static void m_76931806(int i) {
        GL11.glMatrixMode(i);
    }

    public static void m_89802155() {
        GL11.glLoadIdentity();
    }

    public static void m_55305366() {
        GL11.glPushMatrix();
    }

    public static void m_23590488() {
        GL11.glPopMatrix();
    }

    public static void m_29750671(int i, FloatBuffer floatBuffer) {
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

    public static void m_80062613(double d, double e, double f, double g, double h, double i) {
        GL11.glOrtho(d, e, f, g, h, i);
    }

    public static void m_51248307(float f, float g, float h, float i) {
        GL11.glRotatef(f, g, h, i);
    }

    public static void m_44797292(double d, double e, double f, double g) {
        GL11.glRotated(d, e, f, g);
    }

    public static void m_77345436(float f, float g, float h) {
        GL11.glScalef(f, g, h);
    }

    public static void m_55521633(double d, double e, double f) {
        GL11.glScaled(d, e, f);
    }

    public static void m_36201038(float f, float g, float h) {
        GL11.glTranslatef(f, g, h);
    }

    public static void m_89474766(double d, double e, double f) {
        GL11.glTranslated(d, e, f);
    }

    public static void m_95707439(FloatBuffer floatBuffer) {
        GL11.glMultMatrixf(floatBuffer);
    }

    public static void m_05864007(Matrix4f matrix4f) {
        matrix4f.store(MATRIX_BUFFER);
        ((Buffer)MATRIX_BUFFER).rewind();
        GL11.glMultMatrixf(MATRIX_BUFFER);
    }

    public static void m_64365553(float f, float g, float h, float i) {
        if (f != COLOR.f_50730622 || g != COLOR.f_19852135 || h != COLOR.f_24032310 || i != COLOR.f_38592913) {
            COLOR.f_50730622 = f;
            COLOR.f_19852135 = g;
            COLOR.f_24032310 = h;
            COLOR.f_38592913 = i;
            GL11.glColor4f(f, g, h, i);
        }
    }

    public static void m_38257475(float f, float g, float h) {
        m_64365553(f, g, h, 1.0F);
    }

    public static void m_18420150(float f, float g) {
        GL11.glTexCoord2f(f, g);
    }

    public static void m_46514576(float f, float g, float h) {
        GL11.glVertex3f(f, g, h);
    }

    public static void m_46595713() {
        COLOR.f_50730622 = -1.0F;
        COLOR.f_19852135 = -1.0F;
        COLOR.f_24032310 = -1.0F;
        COLOR.f_38592913 = -1.0F;
    }

    public static void m_99838765(int i, int j, int k) {
        GL11.glNormalPointer(i, j, k);
    }

    public static void m_82580333(int i, int j, ByteBuffer byteBuffer) {
        GL11.glNormalPointer(i, j, byteBuffer);
    }

    public static void m_87602261(int i, int j, int k, int l) {
        GL11.glTexCoordPointer(i, j, k, l);
    }

    public static void m_86968774(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glTexCoordPointer(i, j, k, byteBuffer);
    }

    public static void m_33029712(int i, int j, int k, int l) {
        GL11.glVertexPointer(i, j, k, l);
    }

    public static void m_81950321(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glVertexPointer(i, j, k, byteBuffer);
    }

    public static void m_47617628(int i, int j, int k, int l) {
        GL11.glColorPointer(i, j, k, l);
    }

    public static void m_05535638(int i, int j, int k, ByteBuffer byteBuffer) {
        GL11.glColorPointer(i, j, k, byteBuffer);
    }

    public static void m_13375089(int i) {
        GL11.glDisableClientState(i);
    }

    public static void m_04088043(int i) {
        GL11.glEnableClientState(i);
    }

    public static void m_13549568(int i) {
        GL11.glBegin(i);
    }

    public static void m_38057753() {
        GL11.glEnd();
    }

    public static void m_24285567(int i, int j, int k) {
        GL11.glDrawArrays(i, j, k);
    }

    public static void m_16290917(float f) {
        GL11.glLineWidth(f);
    }

    public static void m_52628043(int i) {
        GL11.glCallList(i);
    }

    public static void m_40556201(int i, int j) {
        GL11.glDeleteLists(i, j);
    }

    public static void m_44138933(int i, int j) {
        GL11.glNewList(i, j);
    }

    public static void m_03806674() {
        GL11.glEndList();
    }

    public static int m_09538430(int i) {
        return GL11.glGenLists(i);
    }

    public static void m_80586847(int i, int j) {
        GL11.glPixelStorei(i, j);
    }

    public static void m_06718792(int i, float f) {
        GL11.glPixelTransferf(i, f);
    }

    public static void m_32184916(int i, int j, int k, int l, int m, int n, ByteBuffer byteBuffer) {
        GL11.glReadPixels(i, j, k, l, m, n, byteBuffer);
    }

    public static void m_94836473(int i, int j, int k, int l, int m, int n, long o) {
        GL11.glReadPixels(i, j, k, l, m, n, o);
    }

    public static int m_07769953() {
        return GL11.glGetError();
    }

    public static String getString(int i) {
        return GL11.glGetString(i);
    }

    public static void m_56938258(int i, IntBuffer intBuffer) {
        GL11.glGetIntegerv(i, intBuffer);
    }

    public static int m_25647647(int i) {
        return GL11.glGetInteger(i);
    }

    public static void m_85985826(GlStateManager.Profile profile) {
        profile.m_62919520();
    }

    public static void m_40276143(GlStateManager.Profile profile) {
        profile.m_52655882();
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
        public double f_58816562 = 1.0;
        public GlStateManager.Color f_93911007 = new GlStateManager.Color(0.0F, 0.0F, 0.0F, 0.0F);
        public int f_93130936;

        private Clear() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class Color {
        public float f_50730622 = 1.0F;
        public float f_19852135 = 1.0F;
        public float f_24032310 = 1.0F;
        public float f_38592913 = 1.0F;

        public Color() {
            this(1.0F, 1.0F, 1.0F, 1.0F);
        }

        public Color(float f, float g, float h, float i) {
            this.f_50730622 = f;
            this.f_19852135 = g;
            this.f_24032310 = h;
            this.f_38592913 = i;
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
        public boolean f_26911978 = true;
        public boolean f_25899993 = true;
        public boolean f_13074009 = true;
        public boolean f_87542434 = true;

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
        public GlStateManager.GlState state = new GlStateManager.GlState(2929);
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
        public GlStateManager.GlState state = new GlStateManager.GlState(2912);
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
        public GlStateManager.GlState state = new GlStateManager.GlState(32823);
        public GlStateManager.GlState fill = new GlStateManager.GlState(10754);
        public float factor;
        public float units;

        private PolygonOffset() {
        }
    }

    @Environment(EnvType.CLIENT)
    public enum Profile {
        DEFAULT {
            @Override
            public void m_62919520() {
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
                GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                GlStateManager.blendFuncSeparate(
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
                );
                GlStateManager.blendEquation(32774);
                GlStateManager.disableFog();
                GlStateManager.fog(2917, 2048);
                GlStateManager.fogDensity(1.0F);
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(1.0F);
                GlStateManager.fog(2918, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                if (GL.getCapabilities().GL_NV_fog_distance) {
                    GlStateManager.fog(2917, 34140);
                }

                GlStateManager.polygonOffset(0.0F, 0.0F);
                GlStateManager.disableColorLogicOp();
                GlStateManager.logicOp(5379);
                GlStateManager.disableTexGen(GlStateManager.TexGenMode.S);
                GlStateManager.texGenMode(GlStateManager.TexGenMode.S, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGenMode.S, 9474, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGenMode.S, 9217, Lighting.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.TexGenMode.T);
                GlStateManager.texGenMode(GlStateManager.TexGenMode.T, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGenMode.T, 9474, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGenMode.T, 9217, Lighting.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.TexGenMode.R);
                GlStateManager.texGenMode(GlStateManager.TexGenMode.R, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGenMode.R, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGenMode.R, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.disableTexGen(GlStateManager.TexGenMode.Q);
                GlStateManager.texGenMode(GlStateManager.TexGenMode.Q, 9216);
                GlStateManager.texGenParam(GlStateManager.TexGenMode.Q, 9474, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
                GlStateManager.texGenParam(GlStateManager.TexGenMode.Q, 9217, Lighting.getBuffer(0.0F, 0.0F, 0.0F, 0.0F));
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
                GlStateManager.m_61633217(true, true, true, true);
                GlStateManager.m_36537441(1.0);
                GlStateManager.m_16290917(1.0F);
                GlStateManager.normal3f(0.0F, 0.0F, 1.0F);
                GlStateManager.polygonMode(1028, 6914);
                GlStateManager.polygonMode(1029, 6914);
            }

            @Override
            public void m_52655882() {
            }
        },
        PLAYER_SKIN {
            @Override
            public void m_62919520() {
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            }

            @Override
            public void m_52655882() {
                GlStateManager.disableBlend();
            }
        },
        TRANSPARENT_MODEL {
            @Override
            public void m_62919520() {
                GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            @Override
            public void m_52655882() {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.depthMask(true);
            }
        };

        Profile() {
        }

        public abstract void m_62919520();

        public abstract void m_52655882();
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
        public GlStateManager.StencilFunc f_39793188 = new GlStateManager.StencilFunc();
        public int f_58154679 = -1;
        public int f_48634417 = 7680;
        public int f_99887592 = 7680;
        public int f_66970307 = 7680;

        private Stencil() {
        }
    }

    @Environment(EnvType.CLIENT)
    static class StencilFunc {
        public int f_33542524 = 519;
        public int f_49316975;
        public int f_90054541 = -1;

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

