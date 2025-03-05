package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.TextureType;
import net.minecraft.client.util.TextureAllocationException;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GLCapabilities;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlBackend implements RenderBackend {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected static boolean allowGlArbVABinding = true;
    protected static boolean allowGlKhrDebug = true;
    protected static boolean allowExtDebugLabel = true;
    protected static boolean allowGlArbDebugOutput = true;
    protected static boolean allowGlArbDirectAccess = true;
    private final RenderResourceManager resourceManager;
    @Nullable
    private final GlDebug glDebug;
    private final DebugLabelManager debugLabelManager;
    private final int maxTextureSize;
    private final FramebufferManager framebufferManager;
    private final BiFunction<Identifier, ShaderType, String> defaultShaderSourceGetter;
    private final Map<ShaderPipeline, CompiledShaderPipeline> pipelineCompileCache = new IdentityHashMap<>();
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
        this.maxTextureSize = i;
        if (gLCapabilities.GL_ARB_direct_state_access && allowGlArbDirectAccess) {
            this.usedGlCapabilities.add("GL_ARB_direct_state_access");
            this.framebufferManager = new ARBDirectFramebufferManager();
        } else {
            this.framebufferManager = new LegacyGlFramebufferManager();
        }

        this.defaultShaderSourceGetter = shaderSourceGetter;
        this.resourceManager = new GlResourceManager(this);
    }

    public DebugLabelManager getDebugLabelManager() {
        return this.debugLabelManager;
    }

    @Override
    public RenderResourceManager getResourceManager() {
        return this.resourceManager;
    }

    @Override
    public DrawableTexture createTexture(@Nullable Supplier<String> labelGetter, TextureType type, int width, int height, int mipLevels) {
        return this.createTexture(this.debugLabelManager.isUsable() && labelGetter != null ? labelGetter.get() : null, type, width, height, mipLevels);
    }

    @Override
    public DrawableTexture createTexture(@Nullable String label, TextureType type, int width, int height, int mipLevels) {
        if (mipLevels < 1) {
            throw new IllegalArgumentException("mipLevels must be at least 1");
        }

        GlStateManager.clearGlErrors();
        int i = GlStateManager._genTexture();
        if (label == null) {
            label = String.valueOf(i);
        }

        GlStateManager._bindTexture(i);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, mipLevels - 1);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MIN_LOD, 0);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, mipLevels - 1);
        if (type.isDepth()) {
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_COMPARE_MODE, 0);
        }

        for (int j = 0; j < mipLevels; j++) {
            GlStateManager._texImage2D(
                GlConst.GL_TEXTURE_2D, j, GlConst.toGlInternalId(type), width >> j, height >> j, 0, GlConst.toGlExternalId(type), GlConst.toGlType(type), null
            );
        }

        int k = GlStateManager._getError();
        if (k == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate texture of " + width + "x" + height + " for " + label);
        }

        if (k != 0) {
            throw new IllegalStateException("OpenGL error " + k);
        }

        GlTexture glTexture = new GlTexture(label, type, width, height, mipLevels, i);
        this.debugLabelManager.labelGlTexture(glTexture);
        return glTexture;
    }

    @Override
    public GpuBuffer createBuffer(@Nullable Supplier<String> debugLabelSupplier, GlBufferTarget target, GlUsage usage, int size) {
        return new GlGpuBuffer(this.debugLabelManager, debugLabelSupplier, target, usage, size, GlStateManager._glGenBuffers());
    }

    @Override
    public GpuBuffer createBuffer(@Nullable Supplier<String> debugLabelSupplier, GlBufferTarget target, GlUsage usage, ByteBuffer source) {
        GlGpuBuffer glGpuBuffer = new GlGpuBuffer(this.debugLabelManager, debugLabelSupplier, target, usage, source.remaining(), GlStateManager._glGenBuffers());
        this.resourceManager.copyDataInto(glGpuBuffer, source, 0);
        return glGpuBuffer;
    }

    @Override
    public String getDebugString() {
        return GLFW.glfwGetCurrentContext() == 0L
            ? "NO CONTEXT"
            : GlStateManager._getString(GL11.GL_RENDERER)
                + " GL version "
                + GlStateManager._getString(GL11.GL_VERSION)
                + ", "
                + GlStateManager._getString(GL11.GL_VENDOR);
    }

    @Override
    public List<String> getDebugMessages() {
        return this.glDebug == null ? Collections.emptyList() : this.glDebug.collectDebugMessages();
    }

    @Override
    public boolean hasDebug() {
        return this.glDebug != null;
    }

    @Override
    public String getBackendRenderer() {
        return GlStateManager._getString(GL11.GL_RENDERER);
    }

    @Override
    public String getBackendVendor() {
        return GlStateManager._getString(GL11.GL_VENDOR);
    }

    @Override
    public String getBackendName() {
        return "OpenGL";
    }

    @Override
    public String getBackendVersion() {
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
    public void release() {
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
    public List<String> getUsedGlCapabilities() {
        return new ArrayList<>(this.usedGlCapabilities);
    }

    public FramebufferManager getFramebufferManager() {
        return this.framebufferManager;
    }

    protected CompiledShaderPipeline compileShaderPipelineCached(ShaderPipeline pipeline) {
        return this.pipelineCompileCache.computeIfAbsent(pipeline, unused -> this.compileShaderPipeline(pipeline, this.defaultShaderSourceGetter));
    }

    protected CompiledShader compileShader(Identifier id, ShaderType type, Defines defines, BiFunction<Identifier, ShaderType, String> sourceRetriever) {
        GlBackend.ShaderKey shaderKey = new GlBackend.ShaderKey(id, type, defines);
        return this.shaderCompileCache.computeIfAbsent(shaderKey, key -> this.compileShader(shaderKey, sourceRetriever));
    }

    public CompiledShaderPipeline compileShaderPipelineCached(ShaderPipeline shaderPipeline, @Nullable BiFunction<Identifier, ShaderType, String> biFunction) {
        BiFunction<Identifier, ShaderType, String> biFunction2 = biFunction == null ? this.defaultShaderSourceGetter : biFunction;
        return this.pipelineCompileCache.computeIfAbsent(shaderPipeline, unused -> this.compileShaderPipeline(shaderPipeline, biFunction2));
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

    private CompiledShaderPipeline compileShaderPipeline(ShaderPipeline pipeline, BiFunction<Identifier, ShaderType, String> shaderSourceGetter) {
        CompiledShader compiledShader = this.compileShader(pipeline.getVertexShader(), ShaderType.VERTEX, pipeline.getDefines(), shaderSourceGetter);
        CompiledShader compiledShader2 = this.compileShader(pipeline.getFragmentShader(), ShaderType.FRAGMENT, pipeline.getDefines(), shaderSourceGetter);
        if (compiledShader == CompiledShader.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: vertex shader {} was invalid", pipeline.getId(), pipeline.getVertexShader());
            return new CompiledShaderPipeline(pipeline, ShaderProgram.INVALID);
        }

        if (compiledShader2 == CompiledShader.INVALID_SHADER) {
            LOGGER.error("Couldn't compile pipeline {}: fragment shader {} was invalid", pipeline.getId(), pipeline.getFragmentShader());
            return new CompiledShaderPipeline(pipeline, ShaderProgram.INVALID);
        }

        ShaderProgram shaderProgram;
        try {
            shaderProgram = ShaderProgram.create(compiledShader, compiledShader2, pipeline.getFormat(), pipeline.getId().toString());
        } catch (ShaderLoader.LoadException loadException) {
            LOGGER.error("Couldn't compile program for pipeline {}: {}", pipeline.getId(), loadException);
            return new CompiledShaderPipeline(pipeline, ShaderProgram.INVALID);
        }

        shaderProgram.set(pipeline.getGlUniforms(), pipeline.getSamples());
        this.debugLabelManager.labelShaderProgram(shaderProgram);
        return new CompiledShaderPipeline(pipeline, shaderProgram);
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

