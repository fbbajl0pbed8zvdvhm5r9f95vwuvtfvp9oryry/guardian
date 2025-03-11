package com.mojang.blaze3d.opengl;

import com.google.common.base.Charsets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.Plot;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.MacWindowUtil;
import net.minecraft.util.Util;
import net.minecraft.util.annotation.DeobfuscateClass;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL20C;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
@DeobfuscateClass
public class GlStateManager {
    private static final boolean ON_LINUX = Util.getOperatingSystem() == Util.OperatingSystem.LINUX;
    private static final Plot PLOT_TEXTURES = TracyClient.createPlot("GPU Textures");
    private static int numTextures = 0;
    private static final Plot PLOT_BUFFERS = TracyClient.createPlot("GPU Buffers");
    private static int numBuffers = 0;
    private static final GlStateManager.BlendFuncState BLEND = new GlStateManager.BlendFuncState();
    private static final GlStateManager.DepthTestState DEPTH = new GlStateManager.DepthTestState();
    private static final GlStateManager.CullFaceState CULL = new GlStateManager.CullFaceState();
    private static final GlStateManager.PolygonOffsetState POLY_OFFSET = new GlStateManager.PolygonOffsetState();
    private static final GlStateManager.LogicOpState COLOR_LOGIC = new GlStateManager.LogicOpState();
    private static final GlStateManager.ScissorTestState SCISSOR = new GlStateManager.ScissorTestState();
    private static int activeTexture;
    private static final GlStateManager.Texture2DState[] TEXTURES = IntStream.range(0, 12)
        .mapToObj(i -> new GlStateManager.Texture2DState())
        .toArray(GlStateManager.Texture2DState[]::new);
    private static final GlStateManager.ColorMask COLOR_MASK = new GlStateManager.ColorMask();
    private static int readFbo;
    private static int writeFbo;

    public static void _disableScissorTest() {
        RenderSystem.assertOnRenderThread();
        SCISSOR.capState.disable();
    }

    public static void _enableScissorTest() {
        RenderSystem.assertOnRenderThread();
        SCISSOR.capState.enable();
    }

    public static void _scissorBox(int i, int j, int k, int l) {
        RenderSystem.assertOnRenderThread();
        GL20.glScissor(i, j, k, l);
    }

    public static void _disableDepthTest() {
        RenderSystem.assertOnRenderThread();
        DEPTH.capState.disable();
    }

    public static void _enableDepthTest() {
        RenderSystem.assertOnRenderThread();
        DEPTH.capState.enable();
    }

    public static void _depthFunc(int i) {
        RenderSystem.assertOnRenderThread();
        if (i != DEPTH.func) {
            DEPTH.func = i;
            GL11.glDepthFunc(i);
        }
    }

    public static void _depthMask(boolean bl) {
        RenderSystem.assertOnRenderThread();
        if (bl != DEPTH.mask) {
            DEPTH.mask = bl;
            GL11.glDepthMask(bl);
        }
    }

    public static void _disableBlend() {
        RenderSystem.assertOnRenderThread();
        BLEND.capState.disable();
    }

    public static void _enableBlend() {
        RenderSystem.assertOnRenderThread();
        BLEND.capState.enable();
    }

    public static void _blendFuncSeparate(int i, int j, int k, int l) {
        RenderSystem.assertOnRenderThread();
        if (i != BLEND.srcFactorRGB || j != BLEND.dstFactorRGB || k != BLEND.srcFactorAlpha || l != BLEND.dstFactorAlpha) {
            BLEND.srcFactorRGB = i;
            BLEND.dstFactorRGB = j;
            BLEND.srcFactorAlpha = k;
            BLEND.dstFactorAlpha = l;
            glBlendFuncSeparate(i, j, k, l);
        }
    }

    public static int glGetProgrami(int i, int j) {
        RenderSystem.assertOnRenderThread();
        return GL20.glGetProgrami(i, j);
    }

    public static void glAttachShader(int i, int j) {
        RenderSystem.assertOnRenderThread();
        GL20.glAttachShader(i, j);
    }

    public static void glDeleteShader(int i) {
        RenderSystem.assertOnRenderThread();
        GL20.glDeleteShader(i);
    }

    public static int glCreateShader(int i) {
        RenderSystem.assertOnRenderThread();
        return GL20.glCreateShader(i);
    }

    public static void glShaderSource(int i, String string) {
        RenderSystem.assertOnRenderThread();
        byte[] bs = string.getBytes(Charsets.UTF_8);
        ByteBuffer byteBuffer = MemoryUtil.memAlloc(bs.length + 1);
        byteBuffer.put(bs);
        byteBuffer.put((byte)0);
        byteBuffer.flip();

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
            pointerBuffer.put(byteBuffer);
            GL20C.nglShaderSource(i, 1, pointerBuffer.address0(), 0L);
        } finally {
            MemoryUtil.memFree(byteBuffer);
        }
    }

    public static void glCompileShader(int i) {
        RenderSystem.assertOnRenderThread();
        GL20.glCompileShader(i);
    }

    public static int glGetShaderi(int i, int j) {
        RenderSystem.assertOnRenderThread();
        return GL20.glGetShaderi(i, j);
    }

    public static void _glUseProgram(int i) {
        RenderSystem.assertOnRenderThread();
        GL20.glUseProgram(i);
    }

    public static int glCreateProgram() {
        RenderSystem.assertOnRenderThread();
        return GL20.glCreateProgram();
    }

    public static void glDeleteProgram(int i) {
        RenderSystem.assertOnRenderThread();
        GL20.glDeleteProgram(i);
    }

    public static void glLinkProgram(int i) {
        RenderSystem.assertOnRenderThread();
        GL20.glLinkProgram(i);
    }

    public static int _glGetUniformLocation(int i, CharSequence charSequence) {
        RenderSystem.assertOnRenderThread();
        return GL20.glGetUniformLocation(i, charSequence);
    }

    public static void _glUniform1(int i, IntBuffer intBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform1iv(i, intBuffer);
    }

    public static void _glUniform1i(int i, int j) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform1i(i, j);
    }

    public static void _glUniform1(int i, FloatBuffer floatBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform1fv(i, floatBuffer);
    }

    public static void _glUniform2(int i, FloatBuffer floatBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform2fv(i, floatBuffer);
    }

    public static void _glUniform3(int i, IntBuffer intBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform3iv(i, intBuffer);
    }

    public static void _glUniform3(int i, FloatBuffer floatBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform3fv(i, floatBuffer);
    }

    public static void _glUniform4(int i, FloatBuffer floatBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniform4fv(i, floatBuffer);
    }

    public static void _glUniformMatrix4(int i, FloatBuffer floatBuffer) {
        RenderSystem.assertOnRenderThread();
        GL20.glUniformMatrix4fv(i, false, floatBuffer);
    }

    public static void _glBindAttribLocation(int i, int j, CharSequence charSequence) {
        RenderSystem.assertOnRenderThread();
        GL20.glBindAttribLocation(i, j, charSequence);
    }

    public static int _glGenBuffers() {
        RenderSystem.assertOnRenderThread();
        numBuffers++;
        PLOT_BUFFERS.setValue(numBuffers);
        return GL15.glGenBuffers();
    }

    public static int _glGenVertexArrays() {
        RenderSystem.assertOnRenderThread();
        return GL30.glGenVertexArrays();
    }

    public static void _glBindBuffer(int i, int j) {
        RenderSystem.assertOnRenderThread();
        GL15.glBindBuffer(i, j);
    }

    public static void _glBindVertexArray(int i) {
        RenderSystem.assertOnRenderThread();
        GL30.glBindVertexArray(i);
    }

    public static void _glBufferData(int i, ByteBuffer byteBuffer, int j) {
        RenderSystem.assertOnRenderThread();
        GL15.glBufferData(i, byteBuffer, j);
    }

    public static void _glBufferSubData(int i, int j, ByteBuffer byteBuffer) {
        RenderSystem.assertOnRenderThread();
        GL15.glBufferSubData(i, j, byteBuffer);
    }

    public static void _glBufferData(int i, long l, int j) {
        RenderSystem.assertOnRenderThread();
        GL15.glBufferData(i, l, j);
    }

    @Nullable
    public static ByteBuffer _glMapBufferRange(int i, int j, int k, int l) {
        RenderSystem.assertOnRenderThread();
        return GL30.glMapBufferRange(i, j, k, l);
    }

    public static void _glUnmapBuffer(int i) {
        RenderSystem.assertOnRenderThread();
        GL15.glUnmapBuffer(i);
    }

    public static void _glDeleteBuffers(int i) {
        RenderSystem.assertOnRenderThread();
        if (ON_LINUX) {
            GL32C.glBindBuffer(GlConst.GL_ARRAY_BUFFER, i);
            GL32C.glBufferData(GlConst.GL_ARRAY_BUFFER, 0L, GlConst.GL_DYNAMIC_DRAW);
            GL32C.glBindBuffer(GlConst.GL_ARRAY_BUFFER, 0);
        }

        numBuffers--;
        PLOT_BUFFERS.setValue(numBuffers);
        GL15.glDeleteBuffers(i);
    }

    public static void _glBindFramebuffer(int i, int j) {
        if ((i == 36008 || i == 36160) && readFbo != j) {
            GL30.glBindFramebuffer(36008, j);
            readFbo = j;
        }

        if ((i == 36009 || i == 36160) && writeFbo != j) {
            GL30.glBindFramebuffer(36009, j);
            writeFbo = j;
        }
    }

    public static int getFrameBuffer(int i) {
        if (i == 36008) {
            return readFbo;
        } else {
            return i == 36009 ? writeFbo : 0;
        }
    }

    public static void _glBlitFrameBuffer(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r) {
        RenderSystem.assertOnRenderThread();
        GL30.glBlitFramebuffer(i, j, k, l, m, n, o, p, q, r);
    }

    public static void _glDeleteFramebuffers(int i) {
        RenderSystem.assertOnRenderThread();
        GL30.glDeleteFramebuffers(i);
    }

    public static int glGenFramebuffers() {
        RenderSystem.assertOnRenderThread();
        return GL30.glGenFramebuffers();
    }

    public static void _glFramebufferTexture2D(int i, int j, int k, int l, int m) {
        RenderSystem.assertOnRenderThread();
        GL30.glFramebufferTexture2D(i, j, k, l, m);
    }

    public static void glActiveTexture(int i) {
        RenderSystem.assertOnRenderThread();
        GL13.glActiveTexture(i);
    }

    public static void glBlendFuncSeparate(int i, int j, int k, int l) {
        RenderSystem.assertOnRenderThread();
        GL14.glBlendFuncSeparate(i, j, k, l);
    }

    public static String glGetShaderInfoLog(int i, int j) {
        RenderSystem.assertOnRenderThread();
        return GL20.glGetShaderInfoLog(i, j);
    }

    public static String glGetProgramInfoLog(int i, int j) {
        RenderSystem.assertOnRenderThread();
        return GL20.glGetProgramInfoLog(i, j);
    }

    public static void _enableCull() {
        RenderSystem.assertOnRenderThread();
        CULL.capState.enable();
    }

    public static void _disableCull() {
        RenderSystem.assertOnRenderThread();
        CULL.capState.disable();
    }

    public static void _polygonMode(int i, int j) {
        RenderSystem.assertOnRenderThread();
        GL11.glPolygonMode(i, j);
    }

    public static void _enablePolygonOffset() {
        RenderSystem.assertOnRenderThread();
        POLY_OFFSET.capFill.enable();
    }

    public static void _disablePolygonOffset() {
        RenderSystem.assertOnRenderThread();
        POLY_OFFSET.capFill.disable();
    }

    public static void _polygonOffset(float f, float g) {
        RenderSystem.assertOnRenderThread();
        if (f != POLY_OFFSET.factor || g != POLY_OFFSET.units) {
            POLY_OFFSET.factor = f;
            POLY_OFFSET.units = g;
            GL11.glPolygonOffset(f, g);
        }
    }

    public static void _enableColorLogicOp() {
        RenderSystem.assertOnRenderThread();
        COLOR_LOGIC.capState.enable();
    }

    public static void _disableColorLogicOp() {
        RenderSystem.assertOnRenderThread();
        COLOR_LOGIC.capState.disable();
    }

    public static void _logicOp(int i) {
        RenderSystem.assertOnRenderThread();
        if (i != COLOR_LOGIC.op) {
            COLOR_LOGIC.op = i;
            GL11.glLogicOp(i);
        }
    }

    public static void _activeTexture(int i) {
        RenderSystem.assertOnRenderThread();
        if (activeTexture != i - 33984) {
            activeTexture = i - 33984;
            glActiveTexture(i);
        }
    }

    public static void _texParameter(int i, int j, int k) {
        RenderSystem.assertOnRenderThread();
        GL11.glTexParameteri(i, j, k);
    }

    public static int _getTexLevelParameter(int i, int j, int k) {
        return GL11.glGetTexLevelParameteri(i, j, k);
    }

    public static int _genTexture() {
        RenderSystem.assertOnRenderThread();
        numTextures++;
        PLOT_TEXTURES.setValue(numTextures);
        return GL11.glGenTextures();
    }

    public static void _deleteTexture(int i) {
        RenderSystem.assertOnRenderThread();
        GL11.glDeleteTextures(i);

        for (GlStateManager.Texture2DState texture2DState : TEXTURES) {
            if (texture2DState.boundTexture == i) {
                texture2DState.boundTexture = -1;
            }
        }

        numTextures--;
        PLOT_TEXTURES.setValue(numTextures);
    }

    public static void _bindTexture(int i) {
        RenderSystem.assertOnRenderThread();
        if (i != TEXTURES[activeTexture].boundTexture) {
            TEXTURES[activeTexture].boundTexture = i;
            GL11.glBindTexture(GlConst.GL_TEXTURE_2D, i);
        }
    }

    public static int _getActiveTexture() {
        return activeTexture + 33984;
    }

    public static void _texImage2D(int i, int j, int k, int l, int m, int n, int o, int p, @Nullable IntBuffer intBuffer) {
        RenderSystem.assertOnRenderThread();
        GL11.glTexImage2D(i, j, k, l, m, n, o, p, intBuffer);
    }

    public static void _texSubImage2D(int i, int j, int k, int l, int m, int n, int o, int p, long q) {
        RenderSystem.assertOnRenderThread();
        GL11.glTexSubImage2D(i, j, k, l, m, n, o, p, q);
    }

    public static void _texSubImage2D(int i, int j, int k, int l, int m, int n, int o, int p, IntBuffer intBuffer) {
        RenderSystem.assertOnRenderThread();
        GL11.glTexSubImage2D(i, j, k, l, m, n, o, p, intBuffer);
    }

    public static void _viewport(int i, int j, int k, int l) {
        GL11.glViewport(i, j, k, l);
    }

    public static void _colorMask(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        RenderSystem.assertOnRenderThread();
        if (bl != COLOR_MASK.red || bl2 != COLOR_MASK.green || bl3 != COLOR_MASK.blue || bl4 != COLOR_MASK.alpha) {
            COLOR_MASK.red = bl;
            COLOR_MASK.green = bl2;
            COLOR_MASK.blue = bl3;
            COLOR_MASK.alpha = bl4;
            GL11.glColorMask(bl, bl2, bl3, bl4);
        }
    }

    public static void _clear(int i) {
        RenderSystem.assertOnRenderThread();
        GL11.glClear(i);
        if (MacWindowUtil.IS_MAC) {
            _getError();
        }
    }

    public static void _vertexAttribPointer(int i, int j, int k, boolean bl, int l, long m) {
        RenderSystem.assertOnRenderThread();
        GL20.glVertexAttribPointer(i, j, k, bl, l, m);
    }

    public static void _vertexAttribIPointer(int i, int j, int k, int l, long m) {
        RenderSystem.assertOnRenderThread();
        GL30.glVertexAttribIPointer(i, j, k, l, m);
    }

    public static void _enableVertexAttribArray(int i) {
        RenderSystem.assertOnRenderThread();
        GL20.glEnableVertexAttribArray(i);
    }

    public static void _drawElements(int i, int j, int k, long l) {
        RenderSystem.assertOnRenderThread();
        GL11.glDrawElements(i, j, k, l);
    }

    public static void _drawArrays(int i, int j, int k) {
        RenderSystem.assertOnRenderThread();
        GL11.glDrawArrays(i, j, k);
    }

    public static void _pixelStore(int i, int j) {
        RenderSystem.assertOnRenderThread();
        GL11.glPixelStorei(i, j);
    }

    public static void _readPixels(int i, int j, int k, int l, int m, int n, long o) {
        RenderSystem.assertOnRenderThread();
        GL11.glReadPixels(i, j, k, l, m, n, o);
    }

    public static int _getError() {
        RenderSystem.assertOnRenderThread();
        return GL11.glGetError();
    }

    public static void clearGlErrors() {
        RenderSystem.assertOnRenderThread();

        while (GL11.glGetError() != 0) {
        }
    }

    public static String _getString(int i) {
        RenderSystem.assertOnRenderThread();
        return GL11.glGetString(i);
    }

    public static int _getInteger(int i) {
        RenderSystem.assertOnRenderThread();
        return GL11.glGetInteger(i);
    }

    public static long _glFenceSync(int i, int j) {
        RenderSystem.assertOnRenderThread();
        return GL32.glFenceSync(i, j);
    }

    public static int _glClientWaitSync(long l, int i, long m) {
        RenderSystem.assertOnRenderThread();
        return GL32.glClientWaitSync(l, i, m);
    }

    public static void _glDeleteSync(long l) {
        RenderSystem.assertOnRenderThread();
        GL32.glDeleteSync(l);
    }

    @Environment(EnvType.CLIENT)
    static class BlendFuncState {
        public final GlStateManager.CapabilityTracker capState = new GlStateManager.CapabilityTracker(3042);
        public int srcFactorRGB = 1;
        public int dstFactorRGB = 0;
        public int srcFactorAlpha = 1;
        public int dstFactorAlpha = 0;
    }

    @Environment(EnvType.CLIENT)
    static class CapabilityTracker {
        private final int cap;
        private boolean state;

        public CapabilityTracker(int cap) {
            this.cap = cap;
        }

        public void disable() {
            this.setState(false);
        }

        public void enable() {
            this.setState(true);
        }

        public void setState(boolean state) {
            RenderSystem.assertOnRenderThread();
            if (state != this.state) {
                this.state = state;
                if (state) {
                    GL11.glEnable(this.cap);
                } else {
                    GL11.glDisable(this.cap);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class ColorMask {
        public boolean red = true;
        public boolean green = true;
        public boolean blue = true;
        public boolean alpha = true;
    }

    @Environment(EnvType.CLIENT)
    static class CullFaceState {
        public final GlStateManager.CapabilityTracker capState = new GlStateManager.CapabilityTracker(2884);
    }

    @Environment(EnvType.CLIENT)
    static class DepthTestState {
        public final GlStateManager.CapabilityTracker capState = new GlStateManager.CapabilityTracker(2929);
        public boolean mask = true;
        public int func = 513;
    }

    @Environment(EnvType.CLIENT)
    static class LogicOpState {
        public final GlStateManager.CapabilityTracker capState = new GlStateManager.CapabilityTracker(3058);
        public int op = 5379;
    }

    @Environment(EnvType.CLIENT)
    static class PolygonOffsetState {
        public final GlStateManager.CapabilityTracker capFill = new GlStateManager.CapabilityTracker(32823);
        public float factor;
        public float units;
    }

    @Environment(EnvType.CLIENT)
    static class ScissorTestState {
        public final GlStateManager.CapabilityTracker capState = new GlStateManager.CapabilityTracker(3089);
    }

    @Environment(EnvType.CLIENT)
    static class Texture2DState {
        public int boundTexture;
    }
}

