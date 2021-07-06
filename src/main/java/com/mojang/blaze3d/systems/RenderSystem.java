package com.mojang.blaze3d.systems;

import com.google.common.collect.Queues;
import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.pipeline.RenderCall;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;

@Environment(EnvType.CLIENT)
@DontObfuscate
public class RenderSystem {
    static final Logger LOGGER = LogManager.getLogger();
    private static final ConcurrentLinkedQueue<RenderCall> recordingQueue = Queues.newConcurrentLinkedQueue();
    private static final Tesselator RENDER_THREAD_TESSELATOR = new Tesselator();
    private static final int MINIMUM_ATLAS_TEXTURE_SIZE = 1024;
    private static boolean isReplayingQueue;
    @Nullable
    private static Thread gameThread;
    @Nullable
    private static Thread renderThread;
    private static int MAX_SUPPORTED_TEXTURE_SIZE = -1;
    private static boolean isInInit;
    private static double lastDrawTime = Double.MIN_VALUE;
    private static final RenderSystem.AutoStorageIndexBuffer sharedSequential = new RenderSystem.AutoStorageIndexBuffer(1, 1, IntConsumer::accept);
    private static final RenderSystem.AutoStorageIndexBuffer sharedSequentialQuad = new RenderSystem.AutoStorageIndexBuffer(4, 6, (intConsumer, i) -> {
        intConsumer.accept(i + 0);
        intConsumer.accept(i + 1);
        intConsumer.accept(i + 2);
        intConsumer.accept(i + 2);
        intConsumer.accept(i + 3);
        intConsumer.accept(i + 0);
    });
    private static final RenderSystem.AutoStorageIndexBuffer sharedSequentialLines = new RenderSystem.AutoStorageIndexBuffer(4, 6, (intConsumer, i) -> {
        intConsumer.accept(i + 0);
        intConsumer.accept(i + 1);
        intConsumer.accept(i + 2);
        intConsumer.accept(i + 3);
        intConsumer.accept(i + 2);
        intConsumer.accept(i + 1);
    });
    private static Matrix4f projectionMatrix = new Matrix4f();
    private static Matrix4f savedProjectionMatrix = new Matrix4f();
    private static PoseStack modelViewStack = new PoseStack();
    private static Matrix4f modelViewMatrix = new Matrix4f();
    private static Matrix4f textureMatrix = new Matrix4f();
    private static final int[] shaderTextures = new int[12];
    private static final float[] shaderColor = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
    private static float shaderFogStart;
    private static float shaderFogEnd = 1.0F;
    private static final float[] shaderFogColor = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
    private static final Vector3f[] shaderLightDirections = new Vector3f[2];
    private static float shaderGameTime;
    private static float shaderLineWidth = 1.0F;
    @Nullable
    private static ShaderInstance shader;

    public static void initRenderThread() {
        if (renderThread == null && gameThread != Thread.currentThread()) {
            renderThread = Thread.currentThread();
        } else {
            throw new IllegalStateException("Could not initialize render thread");
        }
    }

    public static boolean isOnRenderThread() {
        return Thread.currentThread() == renderThread;
    }

    public static boolean isOnRenderThreadOrInit() {
        return isInInit || isOnRenderThread();
    }

    public static void initGameThread(boolean renderOffThread) {
        boolean bl = renderThread == Thread.currentThread();
        if (gameThread == null && renderThread != null && bl != renderOffThread) {
            gameThread = Thread.currentThread();
        } else {
            throw new IllegalStateException("Could not initialize tick thread");
        }
    }

    public static boolean isOnGameThread() {
        return true;
    }

    public static boolean isOnGameThreadOrInit() {
        return isInInit || isOnGameThread();
    }

    public static void assertThread(Supplier<Boolean> isOnRenderThread) {
        if (!isOnRenderThread.get()) {
            throw new IllegalStateException("Rendersystem called from wrong thread");
        }
    }

    public static boolean isInInitPhase() {
        return true;
    }

    public static void recordRenderCall(RenderCall renderCall) {
        recordingQueue.add(renderCall);
    }

    public static void flipFrame(long windowId) {
        GLFW.glfwPollEvents();
        replayQueue();
        Tesselator.getInstance().getBuilder().clear();
        GLFW.glfwSwapBuffers(windowId);
        GLFW.glfwPollEvents();
    }

    public static void replayQueue() {
        isReplayingQueue = true;

        while (!recordingQueue.isEmpty()) {
            RenderCall renderCall = recordingQueue.poll();
            renderCall.execute();
        }

        isReplayingQueue = false;
    }

    public static void limitDisplayFPS(int frameRateLimit) {
        double d = lastDrawTime + 1.0 / frameRateLimit;

        double e;
        for (e = GLFW.glfwGetTime(); e < d; e = GLFW.glfwGetTime()) {
            GLFW.glfwWaitEventsTimeout(d - e);
        }

        lastDrawTime = e;
    }

    public static void disableDepthTest() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableDepthTest();
    }

    public static void enableDepthTest() {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._enableDepthTest();
    }

    public static void enableScissor(int x, int y, int width, int height) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._enableScissorTest();
        GlStateManager._scissorBox(x, y, width, height);
    }

    public static void disableScissor() {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._disableScissorTest();
    }

    public static void depthFunc(int depthFunc) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._depthFunc(depthFunc);
    }

    public static void depthMask(boolean flag) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._depthMask(flag);
    }

    public static void enableBlend() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableBlend();
    }

    public static void disableBlend() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableBlend();
    }

    public static void blendFunc(GlStateManager.SourceFactor sourceFactor, GlStateManager.DestFactor destFactor) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._blendFunc(sourceFactor.value, destFactor.value);
    }

    public static void blendFunc(int sourceFactor, int destFactor) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._blendFunc(sourceFactor, destFactor);
    }

    public static void blendFuncSeparate(
        GlStateManager.SourceFactor sourceFactor,
        GlStateManager.DestFactor destFactor,
        GlStateManager.SourceFactor sourceFactorAlpha,
        GlStateManager.DestFactor destFactorAlpha
    ) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._blendFuncSeparate(sourceFactor.value, destFactor.value, sourceFactorAlpha.value, destFactorAlpha.value);
    }

    public static void blendFuncSeparate(int sourceFactor, int destFactor, int sourceFactorAlpha, int destFactorAlpha) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._blendFuncSeparate(sourceFactor, destFactor, sourceFactorAlpha, destFactorAlpha);
    }

    public static void blendEquation(int mode) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._blendEquation(mode);
    }

    public static void enableCull() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableCull();
    }

    public static void disableCull() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableCull();
    }

    public static void polygonMode(int face, int mode) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._polygonMode(face, mode);
    }

    public static void enablePolygonOffset() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enablePolygonOffset();
    }

    public static void disablePolygonOffset() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disablePolygonOffset();
    }

    public static void polygonOffset(float factor, float units) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._polygonOffset(factor, units);
    }

    public static void enableColorLogicOp() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableColorLogicOp();
    }

    public static void disableColorLogicOp() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableColorLogicOp();
    }

    public static void logicOp(GlStateManager.LogicOp op) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._logicOp(op.value);
    }

    public static void activeTexture(int texture) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._activeTexture(texture);
    }

    public static void enableTexture() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableTexture();
    }

    public static void disableTexture() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableTexture();
    }

    public static void texParameter(int target, int parameterName, int parameter) {
        GlStateManager._texParameter(target, parameterName, parameter);
    }

    public static void deleteTexture(int texture) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._deleteTexture(texture);
    }

    public static void bindTextureForSetup(int texture) {
        bindTexture(texture);
    }

    public static void bindTexture(int texture) {
        GlStateManager._bindTexture(texture);
    }

    public static void viewport(int x, int y, int width, int height) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._viewport(x, y, width, height);
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._colorMask(red, green, blue, alpha);
    }

    public static void stencilFunc(int func, int ref, int mask) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._stencilFunc(func, ref, mask);
    }

    public static void stencilMask(int mask) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._stencilMask(mask);
    }

    public static void stencilOp(int sFail, int dpFail, int dpPass) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._stencilOp(sFail, dpFail, dpPass);
    }

    public static void clearDepth(double depth) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._clearDepth(depth);
    }

    public static void clearColor(float red, float green, float blue, float alpha) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._clearColor(red, green, blue, alpha);
    }

    public static void clearStencil(int index) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._clearStencil(index);
    }

    public static void clear(int mask, boolean checkError) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._clear(mask, checkError);
    }

    public static void setShaderFogStart(float shaderFogStart) {
        assertThread(RenderSystem::isOnGameThread);
        _setShaderFogStart(shaderFogStart);
    }

    private static void _setShaderFogStart(float shaderFogStart) {
        RenderSystem.shaderFogStart = shaderFogStart;
    }

    public static float getShaderFogStart() {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderFogStart;
    }

    public static void setShaderFogEnd(float shaderFogEnd) {
        assertThread(RenderSystem::isOnGameThread);
        _setShaderFogEnd(shaderFogEnd);
    }

    private static void _setShaderFogEnd(float shaderFogEnd) {
        RenderSystem.shaderFogEnd = shaderFogEnd;
    }

    public static float getShaderFogEnd() {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderFogEnd;
    }

    public static void setShaderFogColor(float red, float green, float blue, float alpha) {
        assertThread(RenderSystem::isOnGameThread);
        _setShaderFogColor(red, green, blue, alpha);
    }

    public static void setShaderFogColor(float red, float green, float blue) {
        setShaderFogColor(red, green, blue, 1.0F);
    }

    private static void _setShaderFogColor(float red, float green, float blue, float alpha) {
        shaderFogColor[0] = red;
        shaderFogColor[1] = green;
        shaderFogColor[2] = blue;
        shaderFogColor[3] = alpha;
    }

    public static float[] getShaderFogColor() {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderFogColor;
    }

    public static void setShaderLights(Vector3f lightingVector0, Vector3f lightingVector1) {
        assertThread(RenderSystem::isOnGameThread);
        _setShaderLights(lightingVector0, lightingVector1);
    }

    public static void _setShaderLights(Vector3f lightingVector0, Vector3f lightingVector1) {
        shaderLightDirections[0] = lightingVector0;
        shaderLightDirections[1] = lightingVector1;
    }

    public static void setupShaderLights(ShaderInstance instance) {
        assertThread(RenderSystem::isOnRenderThread);
        if (instance.LIGHT0_DIRECTION != null) {
            instance.LIGHT0_DIRECTION.set(shaderLightDirections[0]);
        }

        if (instance.LIGHT1_DIRECTION != null) {
            instance.LIGHT1_DIRECTION.set(shaderLightDirections[1]);
        }
    }

    public static void setShaderColor(float red, float green, float blue, float alpha) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> _setShaderColor(red, green, blue, alpha));
        } else {
            _setShaderColor(red, green, blue, alpha);
        }
    }

    private static void _setShaderColor(float red, float green, float blue, float alpha) {
        shaderColor[0] = red;
        shaderColor[1] = green;
        shaderColor[2] = blue;
        shaderColor[3] = alpha;
    }

    public static float[] getShaderColor() {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderColor;
    }

    public static void drawElements(int mode, int count, int type) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._drawElements(mode, count, type, 0L);
    }

    public static void lineWidth(float shaderLineWidth) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> shaderLineWidth = shaderLineWidth);
        } else {
            RenderSystem.shaderLineWidth = shaderLineWidth;
        }
    }

    public static float getShaderLineWidth() {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderLineWidth;
    }

    public static void pixelStore(int parameterName, int parameter) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._pixelStore(parameterName, parameter);
    }

    public static void readPixels(int x, int y, int width, int height, int format, int type, ByteBuffer pixels) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._readPixels(x, y, width, height, format, type, pixels);
    }

    public static void getString(int i, Consumer<String> consumer) {
        assertThread(RenderSystem::isOnGameThread);
        consumer.accept(GlStateManager._getString(i));
    }

    public static String getBackendDescription() {
        assertThread(RenderSystem::isInInitPhase);
        return String.format("LWJGL version %s", GLX._getLWJGLVersion());
    }

    public static String getApiDescription() {
        assertThread(RenderSystem::isInInitPhase);
        return GLX.getOpenGLVersionString();
    }

    public static LongSupplier initBackendSystem() {
        assertThread(RenderSystem::isInInitPhase);
        return GLX._initGlfw();
    }

    public static void initRenderer(int debugVerbosity, boolean synchronous) {
        assertThread(RenderSystem::isInInitPhase);
        GLX._init(debugVerbosity, synchronous);
    }

    public static void setErrorCallback(GLFWErrorCallbackI callback) {
        assertThread(RenderSystem::isInInitPhase);
        GLX._setGlfwErrorCallback(callback);
    }

    public static void renderCrosshair(int i) {
        assertThread(RenderSystem::isOnGameThread);
        GLX._renderCrosshair(i, true, true, true);
    }

    public static String getCapsString() {
        assertThread(RenderSystem::isOnGameThread);
        return "Using framebuffer using OpenGL 3.2";
    }

    public static void setupDefaultState(int x, int y, int width, int height) {
        assertThread(RenderSystem::isInInitPhase);
        GlStateManager._enableTexture();
        GlStateManager._clearDepth(1.0);
        GlStateManager._enableDepthTest();
        GlStateManager._depthFunc(515);
        projectionMatrix.setIdentity();
        savedProjectionMatrix.setIdentity();
        modelViewMatrix.setIdentity();
        textureMatrix.setIdentity();
        GlStateManager._viewport(x, y, width, height);
    }

    public static int maxSupportedTextureSize() {
        if (MAX_SUPPORTED_TEXTURE_SIZE == -1) {
            assertThread(RenderSystem::isOnRenderThreadOrInit);
            int i = GlStateManager._getInteger(3379);

            for (int j = Math.max(32768, i); j >= 1024; j >>= 1) {
                GlStateManager._texImage2D(32868, 0, 6408, j, j, 0, 6408, 5121, null);
                int k = GlStateManager._getTexLevelParameter(32868, 0, 4096);
                if (k != 0) {
                    MAX_SUPPORTED_TEXTURE_SIZE = j;
                    return j;
                }
            }

            MAX_SUPPORTED_TEXTURE_SIZE = Math.max(i, 1024);
            LOGGER.info("Failed to determine maximum texture size by probing, trying GL_MAX_TEXTURE_SIZE = {}", MAX_SUPPORTED_TEXTURE_SIZE);
        }

        return MAX_SUPPORTED_TEXTURE_SIZE;
    }

    public static void glBindBuffer(int target, IntSupplier buffer) {
        GlStateManager._glBindBuffer(target, buffer.getAsInt());
    }

    public static void glBindVertexArray(Supplier<Integer> array) {
        GlStateManager._glBindVertexArray(array.get());
    }

    public static void glBufferData(int target, ByteBuffer data, int usage) {
        assertThread(RenderSystem::isOnRenderThreadOrInit);
        GlStateManager._glBufferData(target, data, usage);
    }

    public static void glDeleteBuffers(int buffer) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glDeleteBuffers(buffer);
    }

    public static void glDeleteVertexArrays(int array) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glDeleteVertexArrays(array);
    }

    public static void glUniform1i(int location, int value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform1i(location, value);
    }

    public static void glUniform1(int location, IntBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform1(location, value);
    }

    public static void glUniform2(int location, IntBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform2(location, value);
    }

    public static void glUniform3(int location, IntBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform3(location, value);
    }

    public static void glUniform4(int location, IntBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform4(location, value);
    }

    public static void glUniform1(int location, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform1(location, value);
    }

    public static void glUniform2(int location, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform2(location, value);
    }

    public static void glUniform3(int location, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform3(location, value);
    }

    public static void glUniform4(int loctaion, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniform4(loctaion, value);
    }

    public static void glUniformMatrix2(int location, boolean transpose, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniformMatrix2(location, transpose, value);
    }

    public static void glUniformMatrix3(int location, boolean transpose, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniformMatrix3(location, transpose, value);
    }

    public static void glUniformMatrix4(int location, boolean transpose, FloatBuffer value) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glUniformMatrix4(location, transpose, value);
    }

    public static void setupOverlayColor(IntSupplier textureId, int shaderTexture) {
        assertThread(RenderSystem::isOnGameThread);
        int i = textureId.getAsInt();
        setShaderTexture(1, i);
    }

    public static void teardownOverlayColor() {
        assertThread(RenderSystem::isOnGameThread);
        setShaderTexture(1, 0);
    }

    public static void setupLevelDiffuseLighting(Vector3f lightingVector0, Vector3f lightingVector1, Matrix4f matrix) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.setupLevelDiffuseLighting(lightingVector0, lightingVector1, matrix);
    }

    public static void setupGuiFlatDiffuseLighting(Vector3f lightingVector0, Vector3f lightingVector1) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.setupGuiFlatDiffuseLighting(lightingVector0, lightingVector1);
    }

    public static void setupGui3DDiffuseLighting(Vector3f lightingVector0, Vector3f lightingVector1) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.setupGui3DDiffuseLighting(lightingVector0, lightingVector1);
    }

    public static void beginInitialization() {
        isInInit = true;
    }

    public static void finishInitialization() {
        isInInit = false;
        if (!recordingQueue.isEmpty()) {
            replayQueue();
        }

        if (!recordingQueue.isEmpty()) {
            throw new IllegalStateException("Recorded to render queue during initialization");
        }
    }

    public static void glGenBuffers(Consumer<Integer> bufferIdConsumer) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> bufferIdConsumer.accept(GlStateManager._glGenBuffers()));
        } else {
            bufferIdConsumer.accept(GlStateManager._glGenBuffers());
        }
    }

    public static void glGenVertexArrays(Consumer<Integer> arrayObjectIdConsumer) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> arrayObjectIdConsumer.accept(GlStateManager._glGenVertexArrays()));
        } else {
            arrayObjectIdConsumer.accept(GlStateManager._glGenVertexArrays());
        }
    }

    public static Tesselator renderThreadTesselator() {
        assertThread(RenderSystem::isOnRenderThread);
        return RENDER_THREAD_TESSELATOR;
    }

    public static void defaultBlendFunc() {
        blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
    }

    @Deprecated
    public static void runAsFancy(Runnable fancyRunnable) {
        boolean bl = Minecraft.useShaderTransparency();
        if (!bl) {
            fancyRunnable.run();
        } else {
            Options options = Minecraft.getInstance().options;
            GraphicsStatus graphicsStatus = options.graphicsMode;
            options.graphicsMode = GraphicsStatus.FANCY;
            fancyRunnable.run();
            options.graphicsMode = graphicsStatus;
        }
    }

    public static void setShader(Supplier<ShaderInstance> shaderSupplier) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> shader = shaderSupplier.get());
        } else {
            shader = shaderSupplier.get();
        }
    }

    @Nullable
    public static ShaderInstance getShader() {
        assertThread(RenderSystem::isOnRenderThread);
        return shader;
    }

    public static int getTextureId(int textureId) {
        return GlStateManager._getTextureId(textureId);
    }

    public static void setShaderTexture(int shaderTexture, ResourceLocation textureId) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> _setShaderTexture(shaderTexture, textureId));
        } else {
            _setShaderTexture(shaderTexture, textureId);
        }
    }

    public static void _setShaderTexture(int shaderTexture, ResourceLocation textureId) {
        if (shaderTexture >= 0 && shaderTexture < shaderTextures.length) {
            TextureManager textureManager = Minecraft.getInstance().getTextureManager();
            AbstractTexture abstractTexture = textureManager.getTexture(textureId);
            shaderTextures[shaderTexture] = abstractTexture.getId();
        }
    }

    public static void setShaderTexture(int shaderTexture, int textureId) {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> _setShaderTexture(shaderTexture, textureId));
        } else {
            _setShaderTexture(shaderTexture, textureId);
        }
    }

    public static void _setShaderTexture(int shaderTexture, int textureId) {
        if (shaderTexture >= 0 && shaderTexture < shaderTextures.length) {
            shaderTextures[shaderTexture] = textureId;
        }
    }

    public static int getShaderTexture(int shaderTexture) {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderTexture >= 0 && shaderTexture < shaderTextures.length ? shaderTextures[shaderTexture] : 0;
    }

    public static void setProjectionMatrix(Matrix4f projectionMatrix) {
        Matrix4f matrix4f = projectionMatrix.copy();
        if (!isOnRenderThread()) {
            recordRenderCall(() -> projectionMatrix = matrix4f);
        } else {
            RenderSystem.projectionMatrix = matrix4f;
        }
    }

    public static void setTextureMatrix(Matrix4f textureMatrix) {
        Matrix4f matrix4f = textureMatrix.copy();
        if (!isOnRenderThread()) {
            recordRenderCall(() -> textureMatrix = matrix4f);
        } else {
            RenderSystem.textureMatrix = matrix4f;
        }
    }

    public static void resetTextureMatrix() {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> textureMatrix.setIdentity());
        } else {
            textureMatrix.setIdentity();
        }
    }

    public static void applyModelViewMatrix() {
        Matrix4f matrix4f = modelViewStack.last().pose().copy();
        if (!isOnRenderThread()) {
            recordRenderCall(() -> modelViewMatrix = matrix4f);
        } else {
            modelViewMatrix = matrix4f;
        }
    }

    public static void backupProjectionMatrix() {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> _backupProjectionMatrix());
        } else {
            _backupProjectionMatrix();
        }
    }

    private static void _backupProjectionMatrix() {
        savedProjectionMatrix = projectionMatrix;
    }

    public static void restoreProjectionMatrix() {
        if (!isOnRenderThread()) {
            recordRenderCall(() -> _restoreProjectionMatrix());
        } else {
            _restoreProjectionMatrix();
        }
    }

    private static void _restoreProjectionMatrix() {
        projectionMatrix = savedProjectionMatrix;
    }

    public static Matrix4f getProjectionMatrix() {
        assertThread(RenderSystem::isOnRenderThread);
        return projectionMatrix;
    }

    public static Matrix4f getModelViewMatrix() {
        assertThread(RenderSystem::isOnRenderThread);
        return modelViewMatrix;
    }

    public static PoseStack getModelViewStack() {
        return modelViewStack;
    }

    public static Matrix4f getTextureMatrix() {
        assertThread(RenderSystem::isOnRenderThread);
        return textureMatrix;
    }

    public static RenderSystem.AutoStorageIndexBuffer getSequentialBuffer(VertexFormat.Mode formatMode, int neededIndexCount) {
        assertThread(RenderSystem::isOnRenderThread);
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer;
        if (formatMode == VertexFormat.Mode.QUADS) {
            autoStorageIndexBuffer = sharedSequentialQuad;
        } else if (formatMode == VertexFormat.Mode.LINES) {
            autoStorageIndexBuffer = sharedSequentialLines;
        } else {
            autoStorageIndexBuffer = sharedSequential;
        }

        autoStorageIndexBuffer.ensureStorage(neededIndexCount);
        return autoStorageIndexBuffer;
    }

    public static void setShaderGameTime(long tickTime, float partialTicks) {
        float f = ((float)(tickTime % 24000L) + partialTicks) / 24000.0F;
        if (!isOnRenderThread()) {
            recordRenderCall(() -> shaderGameTime = f);
        } else {
            shaderGameTime = f;
        }
    }

    public static float getShaderGameTime() {
        assertThread(RenderSystem::isOnRenderThread);
        return shaderGameTime;
    }

    static {
        projectionMatrix.setIdentity();
        savedProjectionMatrix.setIdentity();
        modelViewMatrix.setIdentity();
        textureMatrix.setIdentity();
    }

    @Environment(EnvType.CLIENT)
    public static final class AutoStorageIndexBuffer {
        private final int vertexStride;
        private final int indexStride;
        private final RenderSystem.AutoStorageIndexBuffer.IndexGenerator generator;
        private int name;
        private VertexFormat.IndexType type = VertexFormat.IndexType.BYTE;
        private int indexCount;

        AutoStorageIndexBuffer(int vertexStride, int indexStride, RenderSystem.AutoStorageIndexBuffer.IndexGenerator generator) {
            this.vertexStride = vertexStride;
            this.indexStride = indexStride;
            this.generator = generator;
        }

        void ensureStorage(int neededIndexCount) {
            if (neededIndexCount > this.indexCount) {
                neededIndexCount = Mth.roundToward(neededIndexCount * 2, this.indexStride);
                RenderSystem.LOGGER.debug("Growing IndexBuffer: Old limit {}, new limit {}.", this.indexCount, neededIndexCount);
                if (this.name == 0) {
                    this.name = GlStateManager._glGenBuffers();
                }

                VertexFormat.IndexType indexType = VertexFormat.IndexType.least(neededIndexCount);
                int i = Mth.roundToward(neededIndexCount * indexType.bytes, 4);
                GlStateManager._glBindBuffer(34963, this.name);
                GlStateManager._glBufferData(34963, i, 35048);
                ByteBuffer byteBuffer = GlStateManager._glMapBuffer(34963, 35001);
                if (byteBuffer == null) {
                    throw new RuntimeException("Failed to map GL buffer");
                }

                this.type = indexType;
                it.unimi.dsi.fastutil.ints.IntConsumer intConsumer = this.intConsumer(byteBuffer);

                for (int j = 0; j < neededIndexCount; j += this.indexStride) {
                    this.generator.accept(intConsumer, j * this.vertexStride / this.indexStride);
                }

                GlStateManager._glUnmapBuffer(34963);
                GlStateManager._glBindBuffer(34963, 0);
                this.indexCount = neededIndexCount;
                BufferUploader.invalidateElementArrayBufferBinding();
            }
        }

        private it.unimi.dsi.fastutil.ints.IntConsumer intConsumer(ByteBuffer buffer) {
            switch (this.type) {
                case BYTE:
                    return i -> buffer.put((byte)i);
                case SHORT:
                    return i -> buffer.putShort((short)i);
                case INT:
                default:
                    return buffer::putInt;
            }
        }

        public int name() {
            return this.name;
        }

        public VertexFormat.IndexType type() {
            return this.type;
        }

        @Environment(EnvType.CLIENT)
        interface IndexGenerator {
            void accept(it.unimi.dsi.fastutil.ints.IntConsumer intConsumer, int i);
        }
    }
}

