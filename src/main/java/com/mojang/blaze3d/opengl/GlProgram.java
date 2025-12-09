package com.mojang.blaze3d.opengl;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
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
import net.minecraft.client.renderer.ShaderManager;
import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL31;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlProgram implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static Set<String> BUILT_IN_UNIFORMS = Sets.newHashSet("Projection", "Lighting", "Fog", "Globals");
    public static GlProgram INVALID_PROGRAM = new GlProgram(-1, "invalid");
    private final Map<String, Uniform> uniformsByName = new HashMap<>();
    private final int programId;
    private final String debugLabel;

    private GlProgram(int programId, String debugLabel) {
        this.programId = programId;
        this.debugLabel = debugLabel;
    }

    public static GlProgram link(GlShaderModule vertexShader, GlShaderModule fragmentShader, VertexFormat vertexFormat, String debugLabel) throws ShaderManager.CompilationException {
        int i = GlStateManager.glCreateProgram();
        if (i <= 0) {
            throw new ShaderManager.CompilationException("Could not create shader program (returned program ID " + i + ")");
        }

        int j = 0;

        for (String string : vertexFormat.getElementAttributeNames()) {
            GlStateManager._glBindAttribLocation(i, j, string);
            j++;
        }

        GlStateManager.glAttachShader(i, vertexShader.getShaderId());
        GlStateManager.glAttachShader(i, fragmentShader.getShaderId());
        GlStateManager.glLinkProgram(i);
        int k = GlStateManager.glGetProgrami(i, 35714);
        String string2 = GlStateManager.glGetProgramInfoLog(i, 32768);
        if (k != 0 && !string2.contains("Failed for unknown reason")) {
            if (!string2.isEmpty()) {
                LOGGER.info("Info log when linking program containing VS {} and FS {}. Log output: {}", vertexShader.getId(), fragmentShader.getId(), string2);
            }

            return new GlProgram(i, debugLabel);
        } else {
            throw new ShaderManager.CompilationException(
                "Error encountered when linking program containing VS "
                    + vertexShader.getId()
                    + " and FS "
                    + fragmentShader.getId()
                    + ". Log output: "
                    + string2
            );
        }
    }

    public void setupUniforms(List<RenderPipeline.UniformDescription> uniforms, List<String> samplers) {
        int i = 0;
        int j = 0;

        for (RenderPipeline.UniformDescription uniformDescription : uniforms) {
            String string = uniformDescription.name();

            Uniform uniform = switch (uniformDescription.type()) {
                case UNIFORM_BUFFER -> {
                    int k = GL31.glGetUniformBlockIndex(this.programId, string);
                    if (k == -1) {
                        yield null;
                    } else {
                        int l = i++;
                        GL31.glUniformBlockBinding(this.programId, k, l);
                        yield new Uniform.Ubo(l);
                    }
                }
                case TEXEL_BUFFER -> {
                    int m = GlStateManager._glGetUniformLocation(this.programId, string);
                    if (m == -1) {
                        LOGGER.warn("{} shader program does not use utb {} defined in the pipeline. This might be a bug.", this.debugLabel, string);
                        yield null;
                    } else {
                        int n = j++;
                        yield new Uniform.Utb(m, n, Objects.requireNonNull(uniformDescription.textureFormat()));
                    }
                }
            };
            if (uniform != null) {
                this.uniformsByName.put(string, uniform);
            }
        }

        for (String string2 : samplers) {
            int o = GlStateManager._glGetUniformLocation(this.programId, string2);
            if (o == -1) {
                LOGGER.warn("{} shader program does not use sampler {} defined in the pipeline. This might be a bug.", this.debugLabel, string2);
            } else {
                int p = j++;
                this.uniformsByName.put(string2, new Uniform.Sampler(o, p));
            }
        }

        int q = GlStateManager.glGetProgrami(this.programId, 35382);

        for (int r = 0; r < q; r++) {
            String string3 = GL31.glGetActiveUniformBlockName(this.programId, r);
            if (!this.uniformsByName.containsKey(string3)) {
                if (!samplers.contains(string3) && BUILT_IN_UNIFORMS.contains(string3)) {
                    int s = i++;
                    GL31.glUniformBlockBinding(this.programId, r, s);
                    this.uniformsByName.put(string3, new Uniform.Ubo(s));
                } else {
                    LOGGER.warn("Found unknown and unsupported uniform {} in {}", string3, this.debugLabel);
                }
            }
        }
    }

    @Override
    public void close() {
        this.uniformsByName.values().forEach(Uniform::close);
        GlStateManager.glDeleteProgram(this.programId);
    }

    public @Nullable Uniform getUniform(String name) {
        RenderSystem.assertOnRenderThread();
        return this.uniformsByName.get(name);
    }

    @VisibleForTesting
    public int getProgramId() {
        return this.programId;
    }

    @Override
    public String toString() {
        return this.debugLabel;
    }

    public String getDebugLabel() {
        return this.debugLabel;
    }

    public Map<String, Uniform> getUniforms() {
        return this.uniformsByName;
    }
}

