package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlFenceSync;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.VertexBuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.tracy.TracyFrameCapturer;
import net.minecraft.util.Identifier;
import net.minecraft.util.TimeSupplier;
import net.minecraft.util.Util;
import net.minecraft.util.annotation.DeobfuscateClass;
import net.minecraft.util.collection.ArrayListDeque;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
@DeobfuscateClass
public class RenderSystem {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final int MINIMUM_ATLAS_TEXTURE_SIZE = 1024;
    @Nullable
    private static Thread renderThread;
    private static int MAX_SUPPORTED_TEXTURE_SIZE = -1;
    private static double lastDrawTime = Double.MIN_VALUE;
    private static final RenderSystem.ShapeIndexBuffer sharedSequential = new RenderSystem.ShapeIndexBuffer(1, 1, IntConsumer::accept);
    private static final RenderSystem.ShapeIndexBuffer sharedSequentialQuad = new RenderSystem.ShapeIndexBuffer(4, 6, (indexConsumer, firstVertexIndex) -> {
        indexConsumer.accept(firstVertexIndex);
        indexConsumer.accept(firstVertexIndex + 1);
        indexConsumer.accept(firstVertexIndex + 2);
        indexConsumer.accept(firstVertexIndex + 2);
        indexConsumer.accept(firstVertexIndex + 3);
        indexConsumer.accept(firstVertexIndex);
    });
    private static final RenderSystem.ShapeIndexBuffer sharedSequentialLines = new RenderSystem.ShapeIndexBuffer(4, 6, (indexConsumer, firstVertexIndex) -> {
        indexConsumer.accept(firstVertexIndex);
        indexConsumer.accept(firstVertexIndex + 1);
        indexConsumer.accept(firstVertexIndex + 2);
        indexConsumer.accept(firstVertexIndex + 3);
        indexConsumer.accept(firstVertexIndex + 2);
        indexConsumer.accept(firstVertexIndex + 1);
    });
    private static Matrix4f projectionMatrix = new Matrix4f();
    private static Matrix4f savedProjectionMatrix = new Matrix4f();
    private static ProjectionType projectionType = ProjectionType.PERSPECTIVE;
    private static ProjectionType savedProjectionType = ProjectionType.PERSPECTIVE;
    private static final Matrix4fStack modelViewStack = new Matrix4fStack(16);
    private static Matrix4f textureMatrix = new Matrix4f();
    private static final DrawableTexture[] shaderTextures = new DrawableTexture[12];
    private static final float[] shaderColor = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
    private static float shaderGlintAlpha = 1.0F;
    private static Fog shaderFog = Fog.DUMMY;
    private static final Vector3f[] shaderLightDirections = new Vector3f[2];
    private static float shaderGameTime;
    private static final Vector3f modelOffset = new Vector3f();
    private static float shaderLineWidth = 1.0F;
    private static String apiDescription = "Unknown";
    private static final AtomicLong pollEventsWaitStart = new AtomicLong();
    private static final AtomicBoolean pollingEvents = new AtomicBoolean(false);
    @Nullable
    private static VertexBuffer QUAD_VERTICES;
    private static final ArrayListDeque<RenderSystem.class_10827> PENDING_FENCES = new ArrayListDeque<>();

    public static void initRenderThread() {
        if (renderThread != null) {
            throw new IllegalStateException("Could not initialize render thread");
        }

        renderThread = Thread.currentThread();
    }

    public static boolean isOnRenderThread() {
        return Thread.currentThread() == renderThread;
    }

    public static void assertOnRenderThread() {
        if (!isOnRenderThread()) {
            throw constructThreadException();
        }
    }

    private static IllegalStateException constructThreadException() {
        return new IllegalStateException("Rendersystem called from wrong thread");
    }

    private static void pollEvents() {
        pollEventsWaitStart.set(Util.getMeasuringTimeMs());
        pollingEvents.set(true);
        GLFW.glfwPollEvents();
        pollingEvents.set(false);
    }

    public static boolean isFrozenAtPollEvents() {
        return pollingEvents.get() && Util.getMeasuringTimeMs() - pollEventsWaitStart.get() > 200L;
    }

    public static void flipFrame(long window, @Nullable TracyFrameCapturer capturer) {
        pollEvents();
        Tessellator.getInstance().clear();
        GLFW.glfwSwapBuffers(window);
        if (capturer != null) {
            capturer.markFrame();
        }

        pollEvents();
    }

    public static void limitDisplayFPS(int fps) {
        double d = lastDrawTime + 1.0 / fps;

        double e;
        for (e = GLFW.glfwGetTime(); e < d; e = GLFW.glfwGetTime()) {
            GLFW.glfwWaitEventsTimeout(d - e);
        }

        lastDrawTime = e;
    }

    public static void disableDepthTest() {
        assertOnRenderThread();
        GlStateManager._disableDepthTest();
    }

    public static void enableDepthTest() {
        GlStateManager._enableDepthTest();
    }

    public static void enableScissor(int x, int y, int width, int height) {
        GlStateManager._enableScissorTest();
        GlStateManager._scissorBox(x, y, width, height);
    }

    public static void disableScissor() {
        GlStateManager._disableScissorTest();
    }

    public static void depthFunc(int func) {
        assertOnRenderThread();
        GlStateManager._depthFunc(func);
    }

    public static void depthMask(boolean mask) {
        assertOnRenderThread();
        GlStateManager._depthMask(mask);
    }

    public static void enableBlend() {
        assertOnRenderThread();
        GlStateManager._enableBlend();
    }

    public static void disableBlend() {
        assertOnRenderThread();
        GlStateManager._disableBlend();
    }

    public static void blendFuncSeparate(
        GlStateManager.SrcFactor srcFactor, GlStateManager.DstFactor dstFactor, GlStateManager.SrcFactor srcFactor2, GlStateManager.DstFactor dstFactor2
    ) {
        assertOnRenderThread();
        GlStateManager._blendFuncSeparate(srcFactor.value, dstFactor.value, srcFactor2.value, dstFactor2.value);
    }

    public static void enableCull() {
        assertOnRenderThread();
        GlStateManager._enableCull();
    }

    public static void disableCull() {
        assertOnRenderThread();
        GlStateManager._disableCull();
    }

    public static void polygonMode(int face, int mode) {
        assertOnRenderThread();
        GlStateManager._polygonMode(face, mode);
    }

    public static void enablePolygonOffset() {
        assertOnRenderThread();
        GlStateManager._enablePolygonOffset();
    }

    public static void disablePolygonOffset() {
        assertOnRenderThread();
        GlStateManager._disablePolygonOffset();
    }

    public static void polygonOffset(float factor, float units) {
        assertOnRenderThread();
        GlStateManager._polygonOffset(factor, units);
    }

    public static void enableColorLogicOp() {
        assertOnRenderThread();
        GlStateManager._enableColorLogicOp();
    }

    public static void disableColorLogicOp() {
        assertOnRenderThread();
        GlStateManager._disableColorLogicOp();
    }

    public static void logicOp(GlStateManager.LogicOp op) {
        assertOnRenderThread();
        GlStateManager._logicOp(op.value);
    }

    public static void activeTexture(int texture) {
        assertOnRenderThread();
        GlStateManager._activeTexture(texture);
    }

    public static void bindTexture(int texture) {
        GlStateManager._bindTexture(texture);
    }

    public static void viewport(int x, int y, int width, int height) {
        GlStateManager._viewport(x, y, width, height);
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        assertOnRenderThread();
        GlStateManager._colorMask(red, green, blue, alpha);
    }

    public static void clearColor(float red, float green, float blue, float alpha) {
        GlStateManager._clearColor(red, green, blue, alpha);
    }

    public static void clear(int mask) {
        GlStateManager._clear(mask);
    }

    public static void setShaderFog(Fog fog) {
        assertOnRenderThread();
        shaderFog = fog;
    }

    public static Fog getShaderFog() {
        assertOnRenderThread();
        return shaderFog;
    }

    public static void setShaderGlintAlpha(double d) {
        setShaderGlintAlpha((float)d);
    }

    public static void setShaderGlintAlpha(float f) {
        assertOnRenderThread();
        shaderGlintAlpha = f;
    }

    public static float getShaderGlintAlpha() {
        assertOnRenderThread();
        return shaderGlintAlpha;
    }

    public static void setShaderLights(Vector3f vector3f, Vector3f vector3f2) {
        assertOnRenderThread();
        shaderLightDirections[0] = vector3f;
        shaderLightDirections[1] = vector3f2;
    }

    public static void setupShaderLights(ShaderProgram shader) {
        assertOnRenderThread();
        if (shader.light0Direction != null) {
            shader.light0Direction.set(shaderLightDirections[0]);
        }

        if (shader.light1Direction != null) {
            shader.light1Direction.set(shaderLightDirections[1]);
        }
    }

    public static void setShaderColor(float red, float green, float blue, float alpha) {
        assertOnRenderThread();
        shaderColor[0] = red;
        shaderColor[1] = green;
        shaderColor[2] = blue;
        shaderColor[3] = alpha;
    }

    public static float[] getShaderColor() {
        assertOnRenderThread();
        return shaderColor;
    }

    public static void drawElements(int mode, int count, int type) {
        assertOnRenderThread();
        GlStateManager._drawElements(mode, count, type, 0L);
    }

    public static void lineWidth(float width) {
        assertOnRenderThread();
        shaderLineWidth = width;
    }

    public static float getShaderLineWidth() {
        assertOnRenderThread();
        return shaderLineWidth;
    }

    public static void getString(int name, Consumer<String> consumer) {
        assertOnRenderThread();
        consumer.accept(GlStateManager._getString(name));
    }

    public static String getBackendDescription() {
        return String.format(Locale.ROOT, "LWJGL version %s", GLX._getLWJGLVersion());
    }

    public static String getApiDescription() {
        return apiDescription;
    }

    public static TimeSupplier.Nanoseconds initBackendSystem() {
        return GLX._initGlfw()::getAsLong;
    }

    public static void initRenderer(int debugVerbosity, boolean debugSync) {
        GLX._init(debugVerbosity, debugSync);
        apiDescription = GLX.getOpenGLVersionString();
    }

    public static void setErrorCallback(GLFWErrorCallbackI callback) {
        GLX._setGlfwErrorCallback(callback);
    }

    public static String getCapsString() {
        assertOnRenderThread();
        return "Using framebuffer using OpenGL 3.2";
    }

    public static void setupDefaultState(int x, int y, int width, int height) {
        GlStateManager._clearDepth(1.0);
        GlStateManager._enableDepthTest();
        GlStateManager._depthFunc(515);
        projectionMatrix.identity();
        savedProjectionMatrix.identity();
        modelViewStack.clear();
        textureMatrix.identity();
        GlStateManager._viewport(x, y, width, height);
    }

    public static int maxSupportedTextureSize() {
        if (MAX_SUPPORTED_TEXTURE_SIZE == -1) {
            assertOnRenderThread();
            int i = GlStateManager._getInteger(GL11.GL_MAX_TEXTURE_SIZE);

            for (int j = Math.max(32768, i); j >= 1024; j >>= 1) {
                GlStateManager._texImage2D(GlConst.GL_PROXY_TEXTURE_2D, 0, GlConst.GL_RGBA, j, j, 0, GlConst.GL_RGBA, GlConst.GL_UNSIGNED_BYTE, null);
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

    public static void glDeleteVertexArrays(int array) {
        assertOnRenderThread();
        GlStateManager._glDeleteVertexArrays(array);
    }

    public static void glUniform1i(int location, int value) {
        assertOnRenderThread();
        GlStateManager._glUniform1i(location, value);
    }

    public static void glUniform1(int location, IntBuffer value) {
        assertOnRenderThread();
        GlStateManager._glUniform1(location, value);
    }

    public static void glUniform3(int location, IntBuffer value) {
        assertOnRenderThread();
        GlStateManager._glUniform3(location, value);
    }

    public static void glUniform1(int location, FloatBuffer value) {
        assertOnRenderThread();
        GlStateManager._glUniform1(location, value);
    }

    public static void glUniform2(int location, FloatBuffer value) {
        assertOnRenderThread();
        GlStateManager._glUniform2(location, value);
    }

    public static void glUniform3(int location, FloatBuffer value) {
        assertOnRenderThread();
        GlStateManager._glUniform3(location, value);
    }

    public static void glUniform4(int location, FloatBuffer value) {
        assertOnRenderThread();
        GlStateManager._glUniform4(location, value);
    }

    public static void glUniformMatrix4(int location, FloatBuffer floatBuffer) {
        assertOnRenderThread();
        GlStateManager._glUniformMatrix4(location, floatBuffer);
    }

    public static void setupOverlayColor(@Nullable DrawableTexture drawableTexture) {
        assertOnRenderThread();
        setShaderTexture(1, drawableTexture);
    }

    public static void teardownOverlayColor() {
        assertOnRenderThread();
        setShaderTexture(1, (DrawableTexture)null);
    }

    public static void setupLevelDiffuseLighting(Vector3f vector3f, Vector3f vector3f2) {
        assertOnRenderThread();
        setShaderLights(vector3f, vector3f2);
    }

    public static void setupGuiFlatDiffuseLighting(Vector3f vector3f, Vector3f vector3f2) {
        assertOnRenderThread();
        GlStateManager.setupGuiFlatDiffuseLighting(vector3f, vector3f2);
    }

    public static void setupGui3DDiffuseLighting(Vector3f vector3f, Vector3f vector3f2) {
        assertOnRenderThread();
        GlStateManager.setupGui3DDiffuseLighting(vector3f, vector3f2);
    }

    public static void defaultBlendFunc() {
        blendFuncSeparate(
            GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ONE, GlStateManager.DstFactor.ZERO
        );
    }

    public static void setShaderTexture(int texture, Identifier id) {
        assertOnRenderThread();
        if (texture >= 0 && texture < shaderTextures.length) {
            TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
            AbstractTexture abstractTexture = textureManager.getTexture(id);
            shaderTextures[texture] = abstractTexture.getGlTexture();
        }
    }

    public static void setShaderTexture(int texture, @Nullable DrawableTexture drawableTexture) {
        assertOnRenderThread();
        if (texture >= 0 && texture < shaderTextures.length) {
            shaderTextures[texture] = drawableTexture;
        }
    }

    @Nullable
    public static DrawableTexture getShaderTexture(int texture) {
        assertOnRenderThread();
        return texture >= 0 && texture < shaderTextures.length ? shaderTextures[texture] : null;
    }

    public static void setProjectionMatrix(Matrix4f projectionMatrix, ProjectionType projectionType) {
        assertOnRenderThread();
        RenderSystem.projectionMatrix = new Matrix4f(projectionMatrix);
        RenderSystem.projectionType = projectionType;
    }

    public static void setTextureMatrix(Matrix4f textureMatrix) {
        assertOnRenderThread();
        RenderSystem.textureMatrix = new Matrix4f(textureMatrix);
    }

    public static void resetTextureMatrix() {
        assertOnRenderThread();
        textureMatrix.identity();
    }

    public static void backupProjectionMatrix() {
        assertOnRenderThread();
        savedProjectionMatrix = projectionMatrix;
        savedProjectionType = projectionType;
    }

    public static void restoreProjectionMatrix() {
        assertOnRenderThread();
        projectionMatrix = savedProjectionMatrix;
        projectionType = savedProjectionType;
    }

    public static Matrix4f getProjectionMatrix() {
        assertOnRenderThread();
        return projectionMatrix;
    }

    public static Matrix4f getModelViewMatrix() {
        assertOnRenderThread();
        return modelViewStack;
    }

    public static Matrix4fStack getModelViewStack() {
        assertOnRenderThread();
        return modelViewStack;
    }

    public static Matrix4f getTextureMatrix() {
        assertOnRenderThread();
        return textureMatrix;
    }

    public static RenderSystem.ShapeIndexBuffer getSequentialBuffer(VertexFormat.DrawMode drawMode) {
        assertOnRenderThread();

        return switch (drawMode) {
            case QUADS -> sharedSequentialQuad;
            case LINES -> sharedSequentialLines;
            default -> sharedSequential;
        };
    }

    public static void setShaderGameTime(long time, float tickProgress) {
        assertOnRenderThread();
        shaderGameTime = ((float)(time % 24000L) + tickProgress) / 24000.0F;
    }

    public static float getShaderGameTime() {
        assertOnRenderThread();
        return shaderGameTime;
    }

    public static ProjectionType getProjectionType() {
        assertOnRenderThread();
        return projectionType;
    }

    public static VertexBuffer getQuadVertices() {
        if (QUAD_VERTICES == null) {
            try (BufferAllocator bufferAllocator = new BufferAllocator(VertexFormats.POSITION.getVertexSizeByte() * 4)) {
                BufferBuilder bufferBuilder = new BufferBuilder(bufferAllocator, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
                bufferBuilder.vertex(0.0F, 0.0F, 0.0F);
                bufferBuilder.vertex(1.0F, 0.0F, 0.0F);
                bufferBuilder.vertex(1.0F, 1.0F, 0.0F);
                bufferBuilder.vertex(0.0F, 1.0F, 0.0F);
                QUAD_VERTICES = new VertexBuffer(GlUsage.STATIC_WRITE);
                QUAD_VERTICES.bind();
                QUAD_VERTICES.upload(bufferBuilder.end());
                VertexBuffer.unbind();
            }
        }

        return QUAD_VERTICES;
    }

    public static void setModelOffset(float f, float g, float h) {
        assertOnRenderThread();
        modelOffset.set(f, g, h);
    }

    public static void resetModelOffset() {
        assertOnRenderThread();
        modelOffset.set(0.0F, 0.0F, 0.0F);
    }

    public static Vector3f getModelOffset() {
        assertOnRenderThread();
        return modelOffset;
    }

    public static void queueFencedTask(Runnable runnable) {
        PENDING_FENCES.addLast(new RenderSystem.class_10827(runnable, new GlFenceSync()));
    }

    public static void executePendingTasks() {
        for (RenderSystem.class_10827 record = PENDING_FENCES.peekFirst(); record != null; record = PENDING_FENCES.peekFirst()) {
            if (!record.fence.wait(0L)) {
                return;
            }

            try {
                record.callback.run();
            } finally {
                record.fence.close();
            }

            PENDING_FENCES.removeFirst();
        }
    }

    /**
     * An index buffer that holds a pre-made indices for a specific shape. If
     * this buffer is not large enough for the required number of indices when
     * this buffer is bound, it automatically grows and fills indices using a
     * given {@code triangulator}.
     */
    @Environment(EnvType.CLIENT)
    public static final class ShapeIndexBuffer {
        private final int vertexCountInShape;
        private final int vertexCountInTriangulated;
        private final RenderSystem.ShapeIndexBuffer.Triangulator triangulator;
        @Nullable
        private GpuBuffer buffer;
        private VertexFormat.IndexType indexType = VertexFormat.IndexType.SHORT;
        private int size;

        /**
         * @param vertexCountInShape the number of vertices in a shape
         * @param vertexCountInTriangulated the number of vertices in the triangles decomposed from the shape
         * @param triangulator a function that decomposes a shape into triangles
         */
        ShapeIndexBuffer(int vertexCountInShape, int vertexCountInTriangulated, RenderSystem.ShapeIndexBuffer.Triangulator triangulator) {
            this.vertexCountInShape = vertexCountInShape;
            this.vertexCountInTriangulated = vertexCountInTriangulated;
            this.triangulator = triangulator;
        }

        public boolean isLargeEnough(int requiredSize) {
            return requiredSize <= this.size;
        }

        /**
         * Binds this buffer as a current index buffer. If necessary, it grows this
         * buffer in size and uploads indices to the corresponding buffer in GPU.
         */
        public void bindAndGrow(int requiredSize) {
            if (this.buffer == null) {
                this.buffer = new GpuBuffer(GlBufferTarget.INDICES, GlUsage.DYNAMIC_WRITE, 0);
            }

            this.buffer.bind();
            this.grow(requiredSize);
        }

        private void grow(int requiredSize) {
            if (!this.isLargeEnough(requiredSize)) {
                requiredSize = MathHelper.roundUpToMultiple(requiredSize * 2, this.vertexCountInTriangulated);
                RenderSystem.LOGGER.debug("Growing IndexBuffer: Old limit {}, new limit {}.", this.size, requiredSize);
                int i = requiredSize / this.vertexCountInTriangulated;
                int j = i * this.vertexCountInShape;
                VertexFormat.IndexType indexType = VertexFormat.IndexType.smallestFor(j);
                int k = MathHelper.roundUpToMultiple(requiredSize * indexType.size, 4);
                ByteBuffer byteBuffer = MemoryUtil.memAlloc(k);

                try {
                    this.indexType = indexType;
                    it.unimi.dsi.fastutil.ints.IntConsumer intConsumer = this.getIndexConsumer(byteBuffer);

                    for (int l = 0; l < requiredSize; l += this.vertexCountInTriangulated) {
                        this.triangulator.accept(intConsumer, l * this.vertexCountInShape / this.vertexCountInTriangulated);
                    }

                    byteBuffer.flip();
                    this.buffer.resize(k);
                    this.buffer.copyFrom(byteBuffer, 0);
                } finally {
                    MemoryUtil.memFree(byteBuffer);
                }

                this.size = requiredSize;
            }
        }

        private it.unimi.dsi.fastutil.ints.IntConsumer getIndexConsumer(ByteBuffer indexBuffer) {
            switch (this.indexType) {
                case SHORT:
                    return index -> indexBuffer.putShort((short)index);
                case INT:
                default:
                    return indexBuffer::putInt;
            }
        }

        public VertexFormat.IndexType getIndexType() {
            return this.indexType;
        }

        /**
         * A functional interface that decomposes a shape into triangles.
         * 
         * <p>The input shape is represented by the index of the first vertex in
         * the shape. An output triangle is represented by the indices of the
         * vertices in the triangle.
         * 
         * @see <a href="https://en.wikipedia.org/wiki/Polygon_triangulation">Polygon triangulation - Wikipedia</a>
         */
        @Environment(EnvType.CLIENT)
        interface Triangulator {
            /**
             * Decomposes a shape into triangles.
             * 
             * @param indexConsumer the consumer that accepts triangles
             * @param firstVertexIndex the index of the first vertex in the input shape
             */
            void accept(it.unimi.dsi.fastutil.ints.IntConsumer indexConsumer, int firstVertexIndex);
        }
    }

    @Environment(EnvType.CLIENT)
    record class_10827(Runnable callback, GlFenceSync fence) {
    }
}

