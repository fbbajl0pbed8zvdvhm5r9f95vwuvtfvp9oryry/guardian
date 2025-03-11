package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.util.TextureAllocationException;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlBackend implements GpuDevice {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected static boolean allowGlArbVABinding = true;
    protected static boolean allowGlKhrDebug = true;
    protected static boolean allowExtDebugLabel = true;
    protected static boolean allowGlArbDebugOutput = true;
    protected static boolean allowGlArbDirectAccess = true;
    private final CommandEncoder commandEncoder;
    @Nullable
    private final GlDebug glDebug;
    private final DebugLabelManager debugLabelManager;
    private final int maxTextureSize;
    private final FramebufferManager framebufferManager;
    private final BiFunction<Identifier, ShaderType, String> defaultShaderSourceGetter;
    private final Map<RenderPipeline, CompiledShaderPipeline> pipelineCompileCache = new IdentityHashMap<>();
    private final Map<GlBackend.ShaderKey, CompiledShader> shaderCompileCache = new HashMap<>();
    private final BufferManager bufferManager;
    private final Set<String> usedGlCapabilities = new HashSet<>();

    public GlBackend(long contextId, int debugVerbosity, boolean sync, BiFunction<Identifier, ShaderType, String> shaderSourceGetter, boolean renderDebugLabels) {
        GLFW.glfwMakeContextCurrent(contextId);
        GLCapabilities gLCapabilities = GL.createCapabilities();
        int i = determineMaxTextureSize();
        GLFW.glfwSetWindowSizeLimits(contextId, -1, -1, i, i);
        this.glDebug = GlDebug.enableDebug(debugVerbosity, sync, this.usedGlCapabilities);
        this.debugLabelManager = DebugLabelManager.create(gLCapabilities, renderDebugLabels, this.usedGlCapabilities);
        this.bufferManager = BufferManager.create(gLCapabilities, this.debugLabelManager, this.usedGlCapabilities);
        this.framebufferManager = FramebufferManager.createFramebuffer(gLCapabilities, this.usedGlCapabilities);
        this.maxTextureSize = i;
        this.defaultShaderSourceGetter = shaderSourceGetter;
        this.commandEncoder = new GlResourceManager(this);
    }

    public DebugLabelManager getDebugLabelManager() {
        return this.debugLabelManager;
    }

    @Override
    public CommandEncoder createCommandEncoder() {
        return this.commandEncoder;
    }

    @Override
    public GpuTexture createTexture(@Nullable Supplier<String> supplier, TextureFormat textureFormat, int i, int j, int k) {
        return this.createTexture(this.debugLabelManager.isUsable() && supplier != null ? supplier.get() : null, textureFormat, i, j, k);
    }

    @Override
    public GpuTexture createTexture(@Nullable String string, TextureFormat textureFormat, int i, int j, int k) {
        if (k < 1) {
            throw new IllegalArgumentException("mipLevels must be at least 1");
        }

        GlStateManager.clearGlErrors();
        int l = GlStateManager._genTexture();
        if (string == null) {
            string = String.valueOf(l);
        }

        GlStateManager._bindTexture(l);
        GlStateManager._texParameter(3553, 33085, k - 1);
        GlStateManager._texParameter(3553, 33082, 0);
        GlStateManager._texParameter(3553, 33083, k - 1);
        if (textureFormat.hasDepthAspect()) {
            GlStateManager._texParameter(3553, 34892, 0);
        }

        for (int m = 0; m < k; m++) {
            GlStateManager._texImage2D(
                3553, m, GlConst.toGlInternalId(textureFormat), i >> m, j >> m, 0, GlConst.toGlExternalId(textureFormat), GlConst.toGlType(textureFormat), null
            );
        }

        int n = GlStateManager._getError();
        if (n == 1285) {
            throw new TextureAllocationException("Could not allocate texture of " + i + "x" + j + " for " + string);
        }

        if (n != 0) {
            throw new IllegalStateException("OpenGL error " + n);
        }

        GlTexture glTexture = new GlTexture(string, textureFormat, i, j, k, l);
        this.debugLabelManager.labelGlTexture(glTexture);
        return glTexture;
    }

    @Override
    public GpuBuffer createBuffer(@Nullable Supplier<String> supplier, BufferType bufferType, BufferUsage bufferUsage, int i) {
        if (i <= 0) {
            throw new IllegalArgumentException("Buffer size must be greater than zero");
        } else {
            return new GlGpuBuffer(this.debugLabelManager, supplier, bufferType, bufferUsage, i, GlStateManager._glGenBuffers());
        }
    }

    @Override
    public GpuBuffer createBuffer(@Nullable Supplier<String> supplier, BufferType bufferType, BufferUsage bufferUsage, ByteBuffer byteBuffer) {
        if (!byteBuffer.hasRemaining()) {
            throw new IllegalArgumentException("Buffer source must not be empty");
        }

        GlGpuBuffer glGpuBuffer = new GlGpuBuffer(
            this.debugLabelManager, supplier, bufferType, bufferUsage, byteBuffer.remaining(), GlStateManager._glGenBuffers()
        );
        this.commandEncoder.writeToBuffer(glGpuBuffer, byteBuffer, 0);
        return glGpuBuffer;
    }

    @Override
    public String getImplementationInformation() {
        return GLFW.glfwGetCurrentContext() == 0L
            ? "NO CONTEXT"
            : GlStateManager._getString(7937) + " GL version " + GlStateManager._getString(7938) + ", " + GlStateManager._getString(7936);
    }

    @Override
    public List<String> getLastDebugMessages() {
        return this.glDebug == null ? Collections.emptyList() : this.glDebug.collectDebugMessages();
    }

    @Override
    public boolean isDebuggingEnabled() {
        return this.glDebug != null;
    }

    @Override
    public String getRenderer() {
        return GlStateManager._getString(7937);
    }

    @Override
    public String getVendor() {
        return GlStateManager._getString(7936);
    }

    @Override
    public String getBackendName() {
        return "OpenGL";
    }

    @Override
    public String getVersion() {
        return GlStateManager._getString(7938);
    }

    private static int determineMaxTextureSize() {
        int i = GlStateManager._getInteger(3379);

        for (int j = Math.max(32768, i); j >= 1024; j >>= 1) {
            GlStateManager._texImage2D(32868, 0, 6408, j, j, 0, 6408, 5121, null);
            int k = GlStateManager._getTexLevelParameter(32868, 0, 4096);
            if (k != 0) {
                return j;
            }
        }

        int l = Math.max(i, 1024);
        LOGGER.info("Failed to determine maximum texture size by probing, trying GL_MAX_TEXTURE_SIZE = {}", l);
        return l;
    }

    @Override
    public int getMaxTextureSize() {
        return this.maxTextureSize;
    }

    @Override
    public void clearPipelineCache() {
        for (CompiledShaderPipeline compiledShaderPipeline : this.pipelineCompileCache.values()) {
            if (compiledShaderPipeline.program() != ShaderProgram.INVALID) {
                compiledShaderPipeline.program().close();
            }
        }

        this.pipelineCompileCache.clear();

        for (CompiledShader compiledShader : this.shaderCompileCache.values()) {
            if (compiledShader != CompiledShader.INVALID_SHADER) {
                compiledShader.close();
            }
        }

        this.shaderCompileCache.clear();
    }

    @Override
    public List<String> getEnabledExtensions() {
        return new ArrayList<>(this.usedGlCapabilities);
    }

    @Override
    public void close() {
        this.clearPipelineCache();
    }

    public FramebufferManager getFramebufferManager() {
        return this.framebufferManager;
    }

    protected CompiledShaderPipeline compilePipelineCached(RenderPipeline renderPipeline) {
        return this.pipelineCompileCache
            .computeIfAbsent(renderPipeline, renderPipeline2 -> this.compileRenderPipeline(renderPipeline, this.defaultShaderSourceGetter));
    }

    protected CompiledShader compileShader(Identifier identifier, ShaderType shaderType, Defines defines, BiFunction<Identifier, ShaderType, String> biFunction) {
        GlBackend.ShaderKey shaderKey = new GlBackend.ShaderKey(identifier, shaderType, defines);
        return this.shaderCompileCache.computeIfAbsent(shaderKey, key -> this.compileShader(shaderKey, biFunction));
    }

    public CompiledShaderPipeline precompilePipeline(RenderPipeline renderPipeline, @Nullable BiFunction<Identifier, ShaderType, String> biFunction) {
        BiFunction<Identifier, ShaderType, String> biFunction2 = biFunction == null ? this.defaultShaderSourceGetter : biFunction;
        return this.pipelineCompileCache.computeIfAbsent(renderPipeline, renderPipeline2 -> this.compileRenderPipeline(renderPipeline, biFunction2));
    }

    private CompiledShader compileShader(GlBackend.ShaderKey key, BiFunction<Identifier, ShaderType, String> sourceRetriever) {
        String string = sourceRetriever.apply(key.id, key.type);
        if (string == null) {
            LOGGER.error("Couldn't find source for {} shader ({})", key.type, key.id);
            return CompiledShader.INVALID_SHADER;
        } else {
            String string2 = GlImportProcessor.addDefines(string, key.defines);
            int i = GlStateManager.glCreateShader(GlConst.toGl(key.type));
            GlStateManager.glShaderSource(i, string2);
            GlStateManager.glCompileShader(i);
            if (GlStateManager.glGetShaderi(i, 35713) == 0) {
                String string3 = StringUtils.trim(GlStateManager.glGetShaderInfoLog(i, 32768));
                LOGGER.error("Couldn't compile {} shader ({}): {}", key.type.getName(), key.id, string3);
                return CompiledShader.INVALID_SHADER;
            } else {
                CompiledShader compiledShader = new CompiledShader(i, key.id, key.type);
                this.debugLabelManager.labelCompiledShader(compiledShader);
                return compiledShader;
            }
        }
    }

    private CompiledShaderPipeline compileRenderPipeline(RenderPipeline renderPipeline, BiFunction<Identifier, ShaderType, String> biFunction) {
        CompiledShader compiledShader = this.compileShader(renderPipeline.getVertexShader(), ShaderType.VERTEX, renderPipeline.getShaderDefines(), biFunction);
        CompiledShader compiledShader2 = this.compileShader(
            renderPipeline.getFragmentShader(), ShaderType.FRAGMENT, renderPipeline.getShaderDefines(), biFunction
        );
        if (compiledShader == CompiledShader.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: vertex shader {} was invalid", renderPipeline.getLocation(), renderPipeline.getVertexShader());
            return new CompiledShaderPipeline(renderPipeline, ShaderProgram.INVALID);
        }

        if (compiledShader2 == CompiledShader.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: fragment shader {} was invalid", renderPipeline.getLocation(), renderPipeline.getFragmentShader());
            return new CompiledShaderPipeline(renderPipeline, ShaderProgram.INVALID);
        }

        ShaderProgram shaderProgram;
        try {
            shaderProgram = ShaderProgram.create(compiledShader, compiledShader2, renderPipeline.getVertexFormat(), renderPipeline.getLocation().toString());
        } catch (ShaderLoader.LoadException loadException) {
            LOGGER.error("Couldn't compile program for pipeline {}: {}", renderPipeline.getLocation(), loadException);
            return new CompiledShaderPipeline(renderPipeline, ShaderProgram.INVALID);
        }

        shaderProgram.set(renderPipeline.getUniforms(), renderPipeline.getSamplers());
        this.debugLabelManager.labelShaderProgram(shaderProgram);
        return new CompiledShaderPipeline(renderPipeline, shaderProgram);
    }

    public BufferManager getBufferManager() {
        return this.bufferManager;
    }

    @Environment(EnvType.CLIENT)
    record ShaderKey(Identifier id, ShaderType type, Defines defines) {
        @Override
        public String toString() {
            String string = this.id + " (" + this.type + ")";
            return !this.defines.isEmpty() ? string + " with " + this.defines : string;
        }
    }
}

