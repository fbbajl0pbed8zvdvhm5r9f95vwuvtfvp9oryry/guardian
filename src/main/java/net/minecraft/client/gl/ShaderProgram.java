package net.minecraft.client.gl;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL31;
import org.slf4j.Logger;

/**
 * Represents a shader program. Also known as a program object that can be
 * created with {@code glCreateProgram}.
 * 
 * <p><strong>Warning:</strong> This class is referred to as a shader in
 * strings. However, this does NOT represent a shader object that can be
 * created with {@code glCreateShader}. {@link CompiledShader} is what
 * represents a shader object.
 * 
 * @see <a href="https://www.khronos.org/opengl/wiki/GLSL_Object#Program_objects">
 * GLSL Object - OpenGL Wiki (Program objects)</a>
 */
@Environment(EnvType.CLIENT)
public class ShaderProgram implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static Set<String> predefinedUniforms = Sets.newHashSet("Projection", "Lighting", "Fog", "Globals");
    public static ShaderProgram INVALID = new ShaderProgram(-1, "invalid");
    private final Map<String, GlUniform> uniformsByName = new HashMap<>();
    private final int glRef;
    private final String debugLabel;

    private ShaderProgram(int glRef, String debugLabel) {
        this.glRef = glRef;
        this.debugLabel = debugLabel;
    }

    public static ShaderProgram create(CompiledShader vertexShader, CompiledShader fragmentShader, VertexFormat format, String name) throws ShaderLoader.LoadException {
        int i = GlStateManager.glCreateProgram();
        if (i <= 0) {
            throw new ShaderLoader.LoadException("Could not create shader program (returned program ID " + i + ")");
        }

        int j = 0;

        for (String string : format.getElementAttributeNames()) {
            GlStateManager._glBindAttribLocation(i, j, string);
            j++;
        }

        GlStateManager.glAttachShader(i, vertexShader.getHandle());
        GlStateManager.glAttachShader(i, fragmentShader.getHandle());
        GlStateManager.glLinkProgram(i);
        int k = GlStateManager.glGetProgrami(i, GlConst.GL_LINK_STATUS);
        String string2 = GlStateManager.glGetProgramInfoLog(i, 32768);
        if (k != 0 && !string2.contains("Failed for unknown reason")) {
            if (!string2.isEmpty()) {
                LOGGER.info("Info log when linking program containing VS {} and FS {}. Log output: {}", vertexShader.getId(), fragmentShader.getId(), string2);
            }

            return new ShaderProgram(i, name);
        } else {
            throw new ShaderLoader.LoadException(
                "Error encountered when linking program containing VS "
                    + vertexShader.getId()
                    + " and FS "
                    + fragmentShader.getId()
                    + ". Log output: "
                    + string2
            );
        }
    }

    public void set(List<RenderPipeline.UniformDescription> uniforms, List<String> samplers) {
        int i = 0;
        int j = 0;

        for (RenderPipeline.UniformDescription uniformDescription : uniforms) {
            String string = uniformDescription.name();

            GlUniform glUniform = switch (uniformDescription.type()) {
                case UNIFORM_BUFFER -> {
                    int k = GL31.glGetUniformBlockIndex(this.glRef, string);
                    if (k == -1) {
                        yield null;
                    } else {
                        int l = i++;
                        GL31.glUniformBlockBinding(this.glRef, k, l);
                        yield new GlUniform.UniformBuffer(l);
                    }
                }
                case TEXEL_BUFFER -> {
                    int m = GlStateManager._glGetUniformLocation(this.glRef, string);
                    if (m == -1) {
                        LOGGER.warn("{} shader program does not use utb {} defined in the pipeline. This might be a bug.", this.debugLabel, string);
                        yield null;
                    } else {
                        int n = j++;
                        yield new GlUniform.TexelBuffer(m, n, Objects.requireNonNull(uniformDescription.textureFormat()));
                    }
                }
            };
            if (glUniform != null) {
                this.uniformsByName.put(string, glUniform);
            }
        }

        for (String string2 : samplers) {
            int o = GlStateManager._glGetUniformLocation(this.glRef, string2);
            if (o == -1) {
                LOGGER.warn("{} shader program does not use sampler {} defined in the pipeline. This might be a bug.", this.debugLabel, string2);
            } else {
                int p = j++;
                this.uniformsByName.put(string2, new GlUniform.Sampler(o, p));
            }
        }

        int q = GlStateManager.glGetProgrami(this.glRef, GL31.GL_ACTIVE_UNIFORM_BLOCKS);

        for (int r = 0; r < q; r++) {
            String string3 = GL31.glGetActiveUniformBlockName(this.glRef, r);
            if (!this.uniformsByName.containsKey(string3)) {
                if (!samplers.contains(string3) && predefinedUniforms.contains(string3)) {
                    int s = i++;
                    GL31.glUniformBlockBinding(this.glRef, r, s);
                    this.uniformsByName.put(string3, new GlUniform.UniformBuffer(s));
                } else {
                    LOGGER.warn("Found unknown and unsupported uniform {} in {}", string3, this.debugLabel);
                }
            }
        }
    }

    @Override
    public void close() {
        this.uniformsByName.values().forEach(GlUniform::close);
        GlStateManager.glDeleteProgram(this.glRef);
    }

    public @Nullable GlUniform getUniform(String name) {
        RenderSystem.assertOnRenderThread();
        return this.uniformsByName.get(name);
    }

    @VisibleForTesting
    public int getGlRef() {
        return this.glRef;
    }

    @Override
    public String toString() {
        return this.debugLabel;
    }

    public String getDebugLabel() {
        return this.debugLabel;
    }

    public Map<String, GlUniform> getUniforms() {
        return this.uniformsByName;
    }
}

