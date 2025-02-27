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
    private static final Logger LOG = LogUtils.getLogger();
    protected static boolean permitGlArbVABinding = true;
    protected static boolean permitGlKhrDebug = true;
    protected static boolean permitExtDebugLabel = true;
    protected static boolean permitGlArbDebugOutput = true;
    protected static boolean permitGlArbDirectAccess = true;
    private final RenderResourceManager resourceManager;
    @Nullable
    private final GlDebug glDebug;
    private final DebugLabelManager debugLabelManager;
    private final int maxTexSize;
    private final FramebufferManager fbManager;
    private final BiFunction<Identifier, Type, String> defaultShaderSourceGetter;
    private final Map<ShaderPipeline, CompiledShaderPipeline> shaderPipelineCompCache = new IdentityHashMap<>();
    private final Map<GlBackend.ShaderKey, CompiledShader> shaderKeyCompCache = new HashMap<>();
    private final BufferManager bufferManager;
    private final Set<String> usedGlCaps = new HashSet<>();

    public GlBackend(long contextId, int debugVerbosity, boolean bl, BiFunction<Identifier, Type, String> shaderSourceGetter, boolean renderDebugLabels) {
        GLFW.glfwMakeContextCurrent(contextId);
        GLCapabilities gLCapabilities = GL.createCapabilities();
        int i = determineMaxTexSize();
        GLFW.glfwSetWindowSizeLimits(contextId, -1, -1, i, i);
        this.glDebug = GlDebug.enableDebug(debugVerbosity, bl, this.usedGlCaps);
        this.debugLabelManager = DebugLabelManager.getLabelManager(gLCapabilities, renderDebugLabels, this.usedGlCaps);
        this.bufferManager = BufferManager.createManager(gLCapabilities, this.debugLabelManager, this.usedGlCaps);
        this.maxTexSize = i;
        if (gLCapabilities.GL_ARB_direct_state_access && permitGlArbDirectAccess) {
            this.usedGlCaps.add("GL_ARB_direct_state_access");
            this.fbManager = new ARBDirectFramebufferManager();
        } else {
            this.fbManager = new LegacyGlFramebufferManager();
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
        return this.createTexture(
            this.debugLabelManager.debugLabelsAvailable() && labelGetter != null ? labelGetter.get() : null, type, width, height, mipLevels
        );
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
        if (type == TextureType.DEPTH32) {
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

    private static int determineMaxTexSize() {
        int i = GlStateManager._getInteger(GL11.GL_MAX_TEXTURE_SIZE);

        for (int j = Math.max(32768, i); j >= 1024; j >>= 1) {
            GlStateManager._texImage2D(GlConst.GL_PROXY_TEXTURE_2D, 0, GlConst.GL_RGBA, j, j, 0, GlConst.GL_RGBA, GlConst.GL_UNSIGNED_BYTE, null);
            int k = GlStateManager._getTexLevelParameter(32868, 0, 4096);
            if (k != 0) {
                return j;
            }
        }

        int l = Math.max(i, 1024);
        LOG.info("Failed to determine maximum texture size by probing, trying GL_MAX_TEXTURE_SIZE = {}", l);
        return l;
    }

    @Override
    public int getMaxTexSize() {
        return this.maxTexSize;
    }

    @Override
    public void release() {
        for (CompiledShaderPipeline compiledShaderPipeline : this.shaderPipelineCompCache.values()) {
            if (compiledShaderPipeline.program() != ShaderProgram.INVALID) {
                compiledShaderPipeline.program().close();
            }
        }

        this.shaderPipelineCompCache.clear();

        for (CompiledShader compiledShader : this.shaderKeyCompCache.values()) {
            if (compiledShader != CompiledShader.INVALID_SHADER) {
                compiledShader.close();
            }
        }

        this.shaderKeyCompCache.clear();
    }

    @Override
    public List<String> getUsedGlCaps() {
        return new ArrayList<>(this.usedGlCaps);
    }

    public FramebufferManager getFramebufferManager() {
        return this.fbManager;
    }

    protected CompiledShaderPipeline compileShaderPipelineCached(ShaderPipeline pipeline) {
        return this.shaderPipelineCompCache.computeIfAbsent(pipeline, unused -> this.compileShaderPipeline(pipeline, this.defaultShaderSourceGetter));
    }

    protected CompiledShader compileShader(Identifier which, Type type, Defines defines, BiFunction<Identifier, Type, String> sourceRetriever) {
        GlBackend.ShaderKey shaderKey = new GlBackend.ShaderKey(which, type, defines);
        return this.shaderKeyCompCache.computeIfAbsent(shaderKey, shaderKey2 -> this.compileShader(shaderKey, sourceRetriever));
    }

    public CompiledShaderPipeline compileShaderPipelineCached(ShaderPipeline shaderPipeline, @Nullable BiFunction<Identifier, Type, String> biFunction) {
        BiFunction<Identifier, Type, String> biFunction2 = biFunction == null ? this.defaultShaderSourceGetter : biFunction;
        return this.shaderPipelineCompCache.computeIfAbsent(shaderPipeline, unused -> this.compileShaderPipeline(shaderPipeline, biFunction2));
    }

    private CompiledShader compileShader(GlBackend.ShaderKey which, BiFunction<Identifier, Type, String> sourceRetriever) {
        String string = sourceRetriever.apply(which.id, which.type);
        if (string == null) {
            LOG.error("Couldn't find source for {} shader ({})", which.type, which.id);
            return CompiledShader.INVALID_SHADER;
        } else {
            String string2 = GlImportProcessor.addDefines(string, which.defines);
            int i = GlStateManager.glCreateShader(GlConst.toGl(which.type));
            GlStateManager.glShaderSource(i, string2);
            GlStateManager.glCompileShader(i);
            if (GlStateManager.glGetShaderi(i, GlConst.GL_COMPILE_STATUS) == 0) {
                String string3 = StringUtils.trim(GlStateManager.glGetShaderInfoLog(i, 32768));
                LOG.error("Couldn't compile {} shader ({}): {}", which.type.getName(), which.id, string3);
                return CompiledShader.INVALID_SHADER;
            } else {
                CompiledShader compiledShader = new CompiledShader(i, which.id, which.type);
                this.debugLabelManager.labelCompiledShader(compiledShader);
                return compiledShader;
            }
        }
    }

    private CompiledShaderPipeline compileShaderPipeline(ShaderPipeline pipeline, BiFunction<Identifier, Type, String> shaderSourceGetter) {
        CompiledShader compiledShader = this.compileShader(pipeline.getVertexShader(), Type.VERTEX, pipeline.getDefines(), shaderSourceGetter);
        CompiledShader compiledShader2 = this.compileShader(pipeline.getFragmentShader(), Type.FRAGMENT, pipeline.getDefines(), shaderSourceGetter);
        if (compiledShader == CompiledShader.INVALID_SHADER) {
            LOG.error("Couldn't compile pipeline {}: vertex shader {} was invalid", pipeline.getId(), pipeline.getVertexShader());
            return new CompiledShaderPipeline(pipeline, ShaderProgram.INVALID);
        }

        if (compiledShader2 == CompiledShader.INVALID_SHADER) {
            LOG.error("Couldn't compile pipeline {}: fragment shader {} was invalid", pipeline.getId(), pipeline.getFragmentShader());
            return new CompiledShaderPipeline(pipeline, ShaderProgram.INVALID);
        }

        ShaderProgram shaderProgram;
        try {
            shaderProgram = ShaderProgram.create(compiledShader, compiledShader2, pipeline.getFormat(), pipeline.getId().toString());
        } catch (ShaderLoader.LoadException loadException) {
            LOG.error("Couldn't compile program for pipeline {}: {}", pipeline.getId(), loadException);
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
    record ShaderKey(Identifier id, Type type, Defines defines) {
        @Override
        public String toString() {
            String string = this.id + " (" + this.type + ")";
            return !this.defines.isEmpty() ? string + " with " + this.defines : string;
        }
    }
}

