package net.minecraft.client.gl;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.TextureType;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface RenderBackend {
    RenderResourceManager getResourceManager();

    DrawableTexture createTexture(@Nullable Supplier<String> labelGetter, TextureType type, int width, int height, int mipLevels);

    DrawableTexture createTexture(@Nullable String label, TextureType type, int width, int height, int mipLevels);

    GpuBuffer createBuffer(@Nullable Supplier<String> debugLabelSupplier, GlBufferTarget target, GlUsage usage, int size);

    GpuBuffer createBuffer(@Nullable Supplier<String> debugLabelSupplier, GlBufferTarget target, GlUsage usage, ByteBuffer source);

    String getDebugString();

    List<String> getDebugMessages();

    boolean hasDebug();

    String getBackendVendor();

    String getBackendName();

    String getBackendVersion();

    String getBackendRenderer();

    int getMaxTextureSize();

    default UniformContainer compileShaderPipelineCachedNoLabel(ShaderPipeline pipeline) {
        return this.compileShaderPipelineCached(pipeline, null);
    }

    /**
     * Compiles shader pipeline {@code pipeline}, using custom source retriever {@code shaderSourceGetter}.
     * If {@code shaderSourceGetter} is null, this is equivalent to {@link #compileShaderPipelineCached(ShaderPipeline) compileShaderPipelineCached(pipeline)}.
     */
    UniformContainer compileShaderPipelineCached(ShaderPipeline pipeline, @Nullable BiFunction<Identifier, ShaderType, String> shaderSourceGetter);

    void release();

    List<String> getUsedGlCapabilities();
}

