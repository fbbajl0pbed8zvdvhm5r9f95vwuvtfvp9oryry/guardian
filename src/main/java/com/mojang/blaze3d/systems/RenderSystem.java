package com.mojang.blaze3d.systems;

import com.google.common.collect.Queues;
import com.mojang.blaze3d.pipeline.RenderCall;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;

@Environment(EnvType.CLIENT)
public class RenderSystem {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final ConcurrentLinkedQueue<RenderCall> recordingQueue = Queues.newConcurrentLinkedQueue();
    private static final Tesselator RENDER_THREAD_TESSELATOR = new Tesselator();
    public static final float DEFAULTALPHACUTOFF = 0.1F;
    private static final int MINIMUM_ATLAS_TEXTURE_SIZE = 1024;
    private static boolean isReplayingQueue;
    private static Thread gameThread;
    private static Thread renderThread;
    private static int MAX_SUPPORTED_TEXTURE_SIZE = -1;
    private static boolean isInInit;
    private static double lastDrawTime = Double.MIN_VALUE;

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

    @Deprecated
    public static void pushLightingAttributes() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._pushLightingAttributes();
    }

    @Deprecated
    public static void pushTextureAttributes() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._pushTextureAttributes();
    }

    @Deprecated
    public static void popAttributes() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._popAttributes();
    }

    @Deprecated
    public static void disableAlphaTest() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableAlphaTest();
    }

    @Deprecated
    public static void enableAlphaTest() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableAlphaTest();
    }

    @Deprecated
    public static void alphaFunc(int i, float f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._alphaFunc(i, f);
    }

    @Deprecated
    public static void enableLighting() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableLighting();
    }

    @Deprecated
    public static void disableLighting() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableLighting();
    }

    @Deprecated
    public static void enableColorMaterial() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableColorMaterial();
    }

    @Deprecated
    public static void disableColorMaterial() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableColorMaterial();
    }

    @Deprecated
    public static void colorMaterial(int i, int j) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._colorMaterial(i, j);
    }

    @Deprecated
    public static void normal3f(float f, float g, float h) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._normal3f(f, g, h);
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

    public static void blendColor(float f, float g, float h, float i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._blendColor(f, g, h, i);
    }

    @Deprecated
    public static void enableFog() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableFog();
    }

    @Deprecated
    public static void disableFog() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableFog();
    }

    @Deprecated
    public static void fogMode(GlStateManager.FogMode fogMode) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fogMode(fogMode.value);
    }

    @Deprecated
    public static void fogMode(int i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fogMode(i);
    }

    @Deprecated
    public static void fogDensity(float f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fogDensity(f);
    }

    @Deprecated
    public static void fogStart(float f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fogStart(f);
    }

    @Deprecated
    public static void fogEnd(float f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fogEnd(f);
    }

    @Deprecated
    public static void fog(int i, float f, float g, float h, float j) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fog(i, new float[]{f, g, h, j});
    }

    @Deprecated
    public static void fogi(int i, int j) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._fogi(i, j);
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

    public static void enableLineOffset() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableLineOffset();
    }

    public static void disableLineOffset() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableLineOffset();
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

    public static void bindTexture(int texture) {
        GlStateManager._bindTexture(texture);
    }

    @Deprecated
    public static void shadeModel(int i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._shadeModel(i);
    }

    @Deprecated
    public static void enableRescaleNormal() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._enableRescaleNormal();
    }

    @Deprecated
    public static void disableRescaleNormal() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._disableRescaleNormal();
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

    @Deprecated
    public static void matrixMode(int i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._matrixMode(i);
    }

    @Deprecated
    public static void loadIdentity() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._loadIdentity();
    }

    @Deprecated
    public static void pushMatrix() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._pushMatrix();
    }

    @Deprecated
    public static void popMatrix() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._popMatrix();
    }

    @Deprecated
    public static void ortho(double d, double e, double f, double g, double h, double i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._ortho(d, e, f, g, h, i);
    }

    @Deprecated
    public static void rotatef(float f, float g, float h, float i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._rotatef(f, g, h, i);
    }

    @Deprecated
    public static void scalef(float f, float g, float h) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._scalef(f, g, h);
    }

    @Deprecated
    public static void scaled(double d, double e, double f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._scaled(d, e, f);
    }

    @Deprecated
    public static void translatef(float f, float g, float h) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._translatef(f, g, h);
    }

    @Deprecated
    public static void translated(double d, double e, double f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._translated(d, e, f);
    }

    @Deprecated
    public static void multMatrix(Matrix4f matrix4f) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._multMatrix(matrix4f);
    }

    @Deprecated
    public static void color4f(float f, float g, float h, float i) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._color4f(f, g, h, i);
    }

    @Deprecated
    public static void color3f(float f, float g, float h) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._color4f(f, g, h, 1.0F);
    }

    @Deprecated
    public static void clearCurrentColor() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._clearCurrentColor();
    }

    public static void drawArrays(int i, int j, int k) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._drawArrays(i, j, k);
    }

    public static void lineWidth(float shaderLineWidth) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._lineWidth(shaderLineWidth);
    }

    public static void pixelStore(int parameterName, int parameter) {
        assertThread(RenderSystem::isOnGameThreadOrInit);
        GlStateManager._pixelStore(parameterName, parameter);
    }

    public static void pixelTransfer(int i, float f) {
        GlStateManager._pixelTransfer(i, f);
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

    public static void setupNvFogDistance() {
        assertThread(RenderSystem::isOnGameThread);
        GLX._setupNvFogDistance();
    }

    @Deprecated
    public static void glMultiTexCoord2f(int i, float f, float g) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glMultiTexCoord2f(i, f, g);
    }

    public static String getCapsString() {
        assertThread(RenderSystem::isOnGameThread);
        return GLX._getCapsString();
    }

    public static void setupDefaultState(int x, int y, int width, int height) {
        assertThread(RenderSystem::isInInitPhase);
        GlStateManager._enableTexture();
        GlStateManager._shadeModel(7425);
        GlStateManager._clearDepth(1.0);
        GlStateManager._enableDepthTest();
        GlStateManager._depthFunc(515);
        GlStateManager._enableAlphaTest();
        GlStateManager._alphaFunc(516, 0.1F);
        GlStateManager._matrixMode(5889);
        GlStateManager._loadIdentity();
        GlStateManager._matrixMode(5888);
        GlStateManager._viewport(x, y, width, height);
    }

    public static int maxSupportedTextureSize() {
        assertThread(RenderSystem::isInInitPhase);
        if (MAX_SUPPORTED_TEXTURE_SIZE == -1) {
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

    public static void glBindBuffer(int i, Supplier<Integer> supplier) {
        GlStateManager._glBindBuffer(i, supplier.get());
    }

    public static void glBufferData(int target, ByteBuffer data, int usage) {
        assertThread(RenderSystem::isOnRenderThreadOrInit);
        GlStateManager._glBufferData(target, data, usage);
    }

    public static void glDeleteBuffers(int buffer) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager._glDeleteBuffers(buffer);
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

    public static void setupOutline() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.setupOutline();
    }

    public static void teardownOutline() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.teardownOutline();
    }

    public static void setupOverlayColor(IntSupplier textureId, int shaderTexture) {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.setupOverlayColor(textureId.getAsInt(), shaderTexture);
    }

    public static void teardownOverlayColor() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.teardownOverlayColor();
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

    public static void mulTextureByProjModelView() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.mulTextureByProjModelView();
    }

    public static void setupEndPortalTexGen() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.setupEndPortalTexGen();
    }

    public static void clearTexGen() {
        assertThread(RenderSystem::isOnGameThread);
        GlStateManager.clearTexGen();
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

    public static void defaultAlphaFunc() {
        alphaFunc(516, 0.1F);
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
}

