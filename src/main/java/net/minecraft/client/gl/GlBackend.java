package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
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
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.GlTextureView;
import net.minecraft.client.util.TextureAllocationException;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL31;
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
    protected static boolean allowGlBufferStorage = true;
    private final CommandEncoder commandEncoder;
    private final @Nullable GlDebug glDebug;
    private final DebugLabelManager debugLabelManager;
    private final int maxTextureSize;
    private final BufferManager bufferManager;
    private final ShaderSourceGetter defaultShaderSourceGetter;
    private final Map<RenderPipeline, CompiledShaderPipeline> pipelineCompileCache = new IdentityHashMap<>();
    private final Map<GlBackend.ShaderKey, CompiledShader> shaderCompileCache = new HashMap<>();
    private final VertexBufferManager vertexBufferManager;
    private final GpuBufferManager gpuBufferManager;
    private final Set<String> usedGlCapabilities = new HashSet<>();
    private final int uniformOffsetAlignment;
    private final int maxSupportedAnisotropy;

    public GlBackend(long contextId, int debugVerbosity, boolean sync, ShaderSourceGetter defaultShaderSourceGetter, boolean renderDebugLabels) {
        GLFW.glfwMakeContextCurrent(contextId);
        GLCapabilities gLCapabilities = GL.createCapabilities();
        int i = determineMaxTextureSize();
        GLFW.glfwSetWindowSizeLimits(contextId, -1, -1, i, i);
        GpuDeviceInfo gpuDeviceInfo = GpuDeviceInfo.get(this);
        this.glDebug = GlDebug.enableDebug(debugVerbosity, sync, this.usedGlCapabilities);
        this.debugLabelManager = DebugLabelManager.create(gLCapabilities, renderDebugLabels, this.usedGlCapabilities);
        this.vertexBufferManager = VertexBufferManager.create(gLCapabilities, this.debugLabelManager, this.usedGlCapabilities);
        this.gpuBufferManager = GpuBufferManager.create(gLCapabilities, this.usedGlCapabilities);
        this.bufferManager = BufferManager.create(gLCapabilities, this.usedGlCapabilities, gpuDeviceInfo);
        this.maxTextureSize = i;
        this.defaultShaderSourceGetter = defaultShaderSourceGetter;
        this.commandEncoder = new GlCommandEncoder(this);
        this.uniformOffsetAlignment = GL11.glGetInteger(GL31.GL_UNIFORM_BUFFER_OFFSET_ALIGNMENT);
        GL11.glEnable(34895);
        GL11.glEnable(34370);
        if (gLCapabilities.GL_EXT_texture_filter_anisotropic) {
            this.maxSupportedAnisotropy = MathHelper.floor(GL11.glGetFloat(34047));
            this.usedGlCapabilities.add("GL_EXT_texture_filter_anisotropic");
        } else {
            this.maxSupportedAnisotropy = 1;
        }
    }

    public DebugLabelManager getDebugLabelManager() {
        return this.debugLabelManager;
    }

    @Override
    public CommandEncoder createCommandEncoder() {
        return this.commandEncoder;
    }

    @Override
    public int getMaxSupportedAnisotropy() {
        return this.maxSupportedAnisotropy;
    }

    @Override
    public GpuSampler createSampler(
        AddressMode addressModeU,
        AddressMode addressModeV,
        FilterMode minFilterMode,
        FilterMode magFilterMode,
        int maxAnisotropy,
        OptionalDouble maxLevelOfDetail
    ) {
        if (maxAnisotropy >= 1 && maxAnisotropy <= this.maxSupportedAnisotropy) {
            return new GlSampler(addressModeU, addressModeV, minFilterMode, magFilterMode, maxAnisotropy, maxLevelOfDetail);
        } else {
            throw new IllegalArgumentException(
                "maxAnisotropy out of range; must be >= 1 and <= " + this.getMaxSupportedAnisotropy() + ", but was " + maxAnisotropy
            );
        }
    }

    @Override
    public GpuTexture createTexture(
        @Nullable Supplier<String> labelGetter, @GpuTexture.Usage int usage, TextureFormat format, int width, int height, int depthOrLayers, int mipLevels
    ) {
        return this.createTexture(
            this.debugLabelManager.isUsable() && labelGetter != null ? labelGetter.get() : null, usage, format, width, height, depthOrLayers, mipLevels
        );
    }

    @Override
    public GpuTexture createTexture(
        @Nullable String label, @GpuTexture.Usage int usage, TextureFormat format, int width, int height, int depthOrLayers, int mipLevels
    ) {
        if (mipLevels < 1) {
            throw new IllegalArgumentException("mipLevels must be at least 1");
        }

        if (depthOrLayers < 1) {
            throw new IllegalArgumentException("depthOrLayers must be at least 1");
        }

        boolean bl = (usage & 16) != 0;
        if (bl) {
            if (width != height) {
                throw new IllegalArgumentException("Cubemap compatible textures must be square, but size is " + width + "x" + height);
            }

            if (depthOrLayers % 6 != 0) {
                throw new IllegalArgumentException("Cubemap compatible textures must have a layer count with a multiple of 6, was " + depthOrLayers);
            }

            if (depthOrLayers > 6) {
                throw new UnsupportedOperationException("Array textures are not yet supported");
            }
        } else if (depthOrLayers > 1) {
            throw new UnsupportedOperationException("Array or 3D textures are not yet supported");
        }

        GlStateManager.clearGlErrors();
        int i = GlStateManager._genTexture();
        if (label == null) {
            label = String.valueOf(i);
        }

        int j;
        if (bl) {
            GL11.glBindTexture(34067, i);
            j = 34067;
        } else {
            GlStateManager._bindTexture(i);
            j = GlConst.GL_TEXTURE_2D;
        }

        GlStateManager._texParameter(j, GL12.GL_TEXTURE_MAX_LEVEL, mipLevels - 1);
        GlStateManager._texParameter(j, GL12.GL_TEXTURE_MIN_LOD, 0);
        GlStateManager._texParameter(j, GL12.GL_TEXTURE_MAX_LOD, mipLevels - 1);
        if (format.hasDepthAspect()) {
            GlStateManager._texParameter(j, GlConst.GL_TEXTURE_COMPARE_MODE, 0);
        }

        if (bl) {
            for (int l : GlConst.CUBEMAP_TARGETS) {
                for (int m = 0; m < mipLevels; m++) {
                    GlStateManager._texImage2D(
                        l, m, GlConst.toGlInternalId(format), width >> m, height >> m, 0, GlConst.toGlExternalId(format), GlConst.toGlType(format), null
                    );
                }
            }
        } else {
            for (int n = 0; n < mipLevels; n++) {
                GlStateManager._texImage2D(
                    j, n, GlConst.toGlInternalId(format), width >> n, height >> n, 0, GlConst.toGlExternalId(format), GlConst.toGlType(format), null
                );
            }
        }

        int o = GlStateManager._getError();
        if (o == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate texture of " + width + "x" + height + " for " + label);
        }

        if (o != 0) {
            throw new IllegalStateException("OpenGL error " + o);
        }

        GlTexture glTexture = new GlTexture(usage, label, format, width, height, depthOrLayers, mipLevels, i);
        this.debugLabelManager.labelGlTexture(glTexture);
        return glTexture;
    }

    @Override
    public GpuTextureView createTextureView(GpuTexture texture) {
        return this.createTextureView(texture, 0, texture.getMipLevels());
    }

    @Override
    public GpuTextureView createTextureView(GpuTexture texture, int baseMipLevel, int mipLevels) {
        if (texture.isClosed()) {
            throw new IllegalArgumentException("Can't create texture view with closed texture");
        } else if (baseMipLevel >= 0 && baseMipLevel + mipLevels <= texture.getMipLevels()) {
            return new GlTextureView((GlTexture)texture, baseMipLevel, mipLevels);
        } else {
            throw new IllegalArgumentException(
                mipLevels
                    + " mip levels starting from "
                    + baseMipLevel
                    + " would be out of range for texture with only "
                    + texture.getMipLevels()
                    + " mip levels"
            );
        }
    }

    @Override
    public GpuBuffer createBuffer(@Nullable Supplier<String> labelGetter, @GpuBuffer.Usage int usage, long size) {
        if (size <= 0L) {
            throw new IllegalArgumentException("Buffer size must be greater than zero");
        }

        GlStateManager.clearGlErrors();
        GlGpuBuffer glGpuBuffer = this.gpuBufferManager.createBuffer(this.bufferManager, labelGetter, usage, size);
        int i = GlStateManager._getError();
        if (i == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate buffer of " + size + " for " + labelGetter);
        }

        if (i != 0) {
            throw new IllegalStateException("OpenGL error " + i);
        }

        this.debugLabelManager.labelGlGpuBuffer(glGpuBuffer);
        return glGpuBuffer;
    }

    @Override
    public GpuBuffer createBuffer(@Nullable Supplier<String> labelGetter, @GpuBuffer.Usage int usage, ByteBuffer data) {
        if (!data.hasRemaining()) {
            throw new IllegalArgumentException("Buffer source must not be empty");
        }

        GlStateManager.clearGlErrors();
        long l = data.remaining();
        GlGpuBuffer glGpuBuffer = this.gpuBufferManager.createBuffer(this.bufferManager, labelGetter, usage, data);
        int i = GlStateManager._getError();
        if (i == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate buffer of " + l + " for " + labelGetter);
        }

        if (i != 0) {
            throw new IllegalStateException("OpenGL error " + i);
        }

        this.debugLabelManager.labelGlGpuBuffer(glGpuBuffer);
        return glGpuBuffer;
    }

    @Override
    public String getImplementationInformation() {
        return GLFW.glfwGetCurrentContext() == 0L
            ? "NO CONTEXT"
            : GlStateManager._getString(GL11.GL_RENDERER)
                + " GL version "
                + GlStateManager._getString(GL11.GL_VERSION)
                + ", "
                + GlStateManager._getString(GL11.GL_VENDOR);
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
        return GlStateManager._getString(GL11.GL_RENDERER);
    }

    @Override
    public String getVendor() {
        return GlStateManager._getString(GL11.GL_VENDOR);
    }

    @Override
    public String getBackendName() {
        return "OpenGL";
    }

    @Override
    public String getVersion() {
        return GlStateManager._getString(GL11.GL_VERSION);
    }

    private static int determineMaxTextureSize() {
        int i = GlStateManager._getInteger(GL11.GL_MAX_TEXTURE_SIZE);

        for (int j = Math.max(32768, i); j >= 1024; j >>= 1) {
            GlStateManager._texImage2D(GlConst.GL_PROXY_TEXTURE_2D, 0, GlConst.GL_RGBA, j, j, 0, GlConst.GL_RGBA, GlConst.GL_UNSIGNED_BYTE, null);
            int k = GlStateManager._getTexLevelParameter(GlConst.GL_PROXY_TEXTURE_2D, 0, GlConst.GL_TEXTURE_WIDTH);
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
    public int getUniformOffsetAlignment() {
        return this.uniformOffsetAlignment;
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
        String string = GlStateManager._getString(GL11.GL_RENDERER);
        if (string.contains("AMD")) {
            applyAmdCleanupHack();
        }
    }

    private static void applyAmdCleanupHack() {
        int i = GlStateManager.glCreateShader(35633);
        int j = GlStateManager.glCreateProgram();
        GlStateManager.glAttachShader(j, i);
        GlStateManager.glDeleteShader(i);
        GlStateManager.glDeleteProgram(j);
    }

    @Override
    public List<String> getEnabledExtensions() {
        return new ArrayList<>(this.usedGlCapabilities);
    }

    @Override
    public void close() {
        this.clearPipelineCache();
    }

    public BufferManager getBufferManager() {
        return this.bufferManager;
    }

    protected CompiledShaderPipeline compilePipelineCached(RenderPipeline pipeline) {
        return this.pipelineCompileCache.computeIfAbsent(pipeline, p -> this.compileRenderPipeline(p, this.defaultShaderSourceGetter));
    }

    protected CompiledShader compileShader(Identifier id, ShaderType type, Defines defines, ShaderSourceGetter sourceGetter) {
        GlBackend.ShaderKey shaderKey = new GlBackend.ShaderKey(id, type, defines);
        return this.shaderCompileCache.computeIfAbsent(shaderKey, key -> this.compileShader(key, sourceGetter));
    }

    public CompiledShaderPipeline precompilePipeline(RenderPipeline renderPipeline, @Nullable ShaderSourceGetter shaderSourceGetter) {
        ShaderSourceGetter shaderSourceGetter2 = shaderSourceGetter == null ? this.defaultShaderSourceGetter : shaderSourceGetter;
        return this.pipelineCompileCache.computeIfAbsent(renderPipeline, p -> this.compileRenderPipeline(p, shaderSourceGetter2));
    }

    private CompiledShader compileShader(GlBackend.ShaderKey key, ShaderSourceGetter sourceGetter) {
        String string = sourceGetter.get(key.id, key.type);
        if (string == null) {
            LOGGER.error("Couldn't find source for {} shader ({})", key.type, key.id);
            return CompiledShader.INVALID_SHADER;
        } else {
            String string2 = GlImportProcessor.addDefines(string, key.defines);
            int i = GlStateManager.glCreateShader(GlConst.toGl(key.type));
            GlStateManager.glShaderSource(i, string2);
            GlStateManager.glCompileShader(i);
            if (GlStateManager.glGetShaderi(i, GlConst.GL_COMPILE_STATUS) == 0) {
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

    private ShaderProgram compileProgram(RenderPipeline pipeline, ShaderSourceGetter sourceGetter) {
        CompiledShader compiledShader = this.compileShader(pipeline.getVertexShader(), ShaderType.VERTEX, pipeline.getShaderDefines(), sourceGetter);
        CompiledShader compiledShader2 = this.compileShader(pipeline.getFragmentShader(), ShaderType.FRAGMENT, pipeline.getShaderDefines(), sourceGetter);
        if (compiledShader == CompiledShader.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: vertex shader {} was invalid", pipeline.getLocation(), pipeline.getVertexShader());
            return ShaderProgram.INVALID;
        }

        if (compiledShader2 == CompiledShader.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: fragment shader {} was invalid", pipeline.getLocation(), pipeline.getFragmentShader());
            return ShaderProgram.INVALID;
        }

        try {
            ShaderProgram shaderProgram = ShaderProgram.create(compiledShader, compiledShader2, pipeline.getVertexFormat(), pipeline.getLocation().toString());
            shaderProgram.set(pipeline.getUniforms(), pipeline.getSamplers());
            this.debugLabelManager.labelShaderProgram(shaderProgram);
            return shaderProgram;
        } catch (ShaderLoader.LoadException loadException) {
            LOGGER.error("Couldn't compile program for pipeline {}: {}", pipeline.getLocation(), loadException);
            return ShaderProgram.INVALID;
        }
    }

    private CompiledShaderPipeline compileRenderPipeline(RenderPipeline pipeline, ShaderSourceGetter sourceGetter) {
        return new CompiledShaderPipeline(pipeline, this.compileProgram(pipeline, sourceGetter));
    }

    public VertexBufferManager getVertexBufferManager() {
        return this.vertexBufferManager;
    }

    public GpuBufferManager getGpuBufferManager() {
        return this.gpuBufferManager;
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

