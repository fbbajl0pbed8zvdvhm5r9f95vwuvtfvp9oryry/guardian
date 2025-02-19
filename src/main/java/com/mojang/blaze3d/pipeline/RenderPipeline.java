package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.DepthTestFunction;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class RenderPipeline {
    private final ResourceLocation location;
    private final ResourceLocation vertexShader;
    private final ResourceLocation fragmentShader;
    private final ShaderDefines shaderDefines;
    private final List<String> samplers;
    private final List<RenderPipeline.UniformDescription> uniforms;
    private final DepthTestFunction depthTestFunction;
    private final boolean cull;
    private final GlStateManager.LogicOp colorLogic;
    private final Optional<BlendFunction> blendFunction;
    private final boolean writeColor;
    private final boolean writeAlpha;
    private final boolean writeDepth;
    private final VertexFormat vertexFormat;
    private final VertexFormat.Mode vertexFormatMode;

    protected RenderPipeline(
        ResourceLocation resourceLocation,
        ResourceLocation resourceLocation2,
        ResourceLocation resourceLocation3,
        ShaderDefines shaderDefines,
        List<String> list,
        List<RenderPipeline.UniformDescription> list2,
        Optional<BlendFunction> optional,
        DepthTestFunction depthTestFunction,
        boolean bl,
        boolean bl2,
        boolean bl3,
        boolean bl4,
        GlStateManager.LogicOp logicOp,
        VertexFormat vertexFormat,
        VertexFormat.Mode mode
    ) {
        this.location = resourceLocation;
        this.vertexShader = resourceLocation2;
        this.fragmentShader = resourceLocation3;
        this.shaderDefines = shaderDefines;
        this.samplers = list;
        this.uniforms = list2;
        this.depthTestFunction = depthTestFunction;
        this.cull = bl;
        this.blendFunction = optional;
        this.writeColor = bl2;
        this.writeAlpha = bl3;
        this.writeDepth = bl4;
        this.colorLogic = logicOp;
        this.vertexFormat = vertexFormat;
        this.vertexFormatMode = mode;
    }

    @Override
    public String toString() {
        return this.location.toString();
    }

    public void apply() {
        if (this.depthTestFunction != DepthTestFunction.NO_DEPTH_TEST) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(this.toGl(this.depthTestFunction));
        } else {
            RenderSystem.disableDepthTest();
        }

        if (!this.cull) {
            RenderSystem.disableCull();
        }

        if (this.blendFunction.isPresent()) {
            RenderSystem.enableBlend();
            this.blendFunction.get().apply();
        } else {
            RenderSystem.disableBlend();
        }

        if (!this.writeDepth) {
            RenderSystem.depthMask(this.writeDepth);
        }

        RenderSystem.colorMask(this.writeColor, this.writeColor, this.writeColor, this.writeAlpha);
        switch (this.colorLogic) {
            case NONE:
                RenderSystem.disableColorLogicOp();
                break;
            case OR_REVERSE:
                RenderSystem.enableColorLogicOp();
                RenderSystem.logicOp(GlStateManager.LogicOp.OR_REVERSE);
        }
    }

    @Nullable
    public CompiledShaderProgram getCompiledShaderProgram() {
        return Minecraft.getInstance().getShaderManager().getProgram(this);
    }

    public void clear() {
        if (this.depthTestFunction != DepthTestFunction.NO_DEPTH_TEST) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthFunc(515);
        }

        if (!this.cull) {
            RenderSystem.enableCull();
        }

        if (this.blendFunction.isPresent()) {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }

        if (!this.writeDepth) {
            RenderSystem.depthMask(true);
        }

        if (!this.writeColor) {
            RenderSystem.colorMask(true, true, true, true);
        }

        if (this.colorLogic == GlStateManager.LogicOp.OR_REVERSE) {
            RenderSystem.disableColorLogicOp();
        }
    }

    private int toGl(DepthTestFunction depthTestFunction) {
        return switch (depthTestFunction) {
            case NO_DEPTH_TEST -> 519;
            case EQUAL_DEPTH_TEST -> 514;
            case GREATER_DEPTH_TEST -> 516;
            default -> 515;
        };
    }

    public ResourceLocation getLocation() {
        return this.location;
    }

    public Boolean cull() {
        return this.cull;
    }

    public VertexFormat getVertexFormat() {
        return this.vertexFormat;
    }

    public VertexFormat.Mode getVertexFormatMode() {
        return this.vertexFormatMode;
    }

    public ResourceLocation getVertexShader() {
        return this.vertexShader;
    }

    public ResourceLocation getFragmentShader() {
        return this.fragmentShader;
    }

    public ShaderDefines getShaderDefines() {
        return this.shaderDefines;
    }

    public List<String> getSamplers() {
        return this.samplers;
    }

    public List<RenderPipeline.UniformDescription> getUniforms() {
        return this.uniforms;
    }

    public static RenderPipeline.Builder builder(RenderPipeline.Snippet... snippets) {
        RenderPipeline.Builder builder = new RenderPipeline.Builder();

        for (RenderPipeline.Snippet snippet : snippets) {
            builder.withSnippet(snippet);
        }

        return builder;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private Optional<ResourceLocation> location = Optional.empty();
        private Optional<ResourceLocation> fragmentShader = Optional.empty();
        private Optional<ResourceLocation> vertexShader = Optional.empty();
        private Optional<ShaderDefines.Builder> definesBuilder = Optional.empty();
        private Optional<List<String>> samplers = Optional.empty();
        private Optional<List<RenderPipeline.UniformDescription>> uniforms = Optional.empty();
        private Optional<DepthTestFunction> depthTestFunction = Optional.empty();
        private Optional<Boolean> cull = Optional.empty();
        private Optional<Boolean> writeColor = Optional.empty();
        private Optional<Boolean> writeAlpha = Optional.empty();
        private Optional<Boolean> writeDepth = Optional.empty();
        private Optional<GlStateManager.LogicOp> colorLogic = Optional.empty();
        private Optional<BlendFunction> blendFunction = Optional.empty();
        private Optional<VertexFormat> vertexFormat = Optional.empty();
        private Optional<VertexFormat.Mode> vertexFormatMode = Optional.empty();

        Builder() {
        }

        public RenderPipeline.Builder withLocation(String string) {
            this.location = Optional.of(ResourceLocation.withDefaultNamespace(string));
            return this;
        }

        public RenderPipeline.Builder withLocation(ResourceLocation resourceLocation) {
            this.location = Optional.of(resourceLocation);
            return this;
        }

        public RenderPipeline.Builder withFragmentShader(String string) {
            this.fragmentShader = Optional.of(ResourceLocation.withDefaultNamespace(string));
            return this;
        }

        public RenderPipeline.Builder withFragmentShader(ResourceLocation resourceLocation) {
            this.fragmentShader = Optional.of(resourceLocation);
            return this;
        }

        public RenderPipeline.Builder withVertexShader(String string) {
            this.vertexShader = Optional.of(ResourceLocation.withDefaultNamespace(string));
            return this;
        }

        public RenderPipeline.Builder withVertexShader(ResourceLocation resourceLocation) {
            this.vertexShader = Optional.of(resourceLocation);
            return this;
        }

        public RenderPipeline.Builder withShaderDefine(String string) {
            if (this.definesBuilder.isEmpty()) {
                this.definesBuilder = Optional.of(ShaderDefines.builder());
            }

            this.definesBuilder.get().define(string);
            return this;
        }

        public RenderPipeline.Builder withShaderDefine(String string, int i) {
            if (this.definesBuilder.isEmpty()) {
                this.definesBuilder = Optional.of(ShaderDefines.builder());
            }

            this.definesBuilder.get().define(string, i);
            return this;
        }

        public RenderPipeline.Builder withShaderDefine(String string, float f) {
            if (this.definesBuilder.isEmpty()) {
                this.definesBuilder = Optional.of(ShaderDefines.builder());
            }

            this.definesBuilder.get().define(string, f);
            return this;
        }

        public RenderPipeline.Builder withSampler(String string) {
            if (this.samplers.isEmpty()) {
                this.samplers = Optional.of(new ArrayList<>());
            }

            this.samplers.get().add(string);
            return this;
        }

        public RenderPipeline.Builder withUniform(String string, Uniform.Type type) {
            if (this.uniforms.isEmpty()) {
                this.uniforms = Optional.of(new ArrayList<>());
            }

            this.uniforms.get().add(new RenderPipeline.UniformDescription(string, type));
            return this;
        }

        public RenderPipeline.Builder withDepthTestFunction(DepthTestFunction depthTestFunction) {
            this.depthTestFunction = Optional.of(depthTestFunction);
            return this;
        }

        public RenderPipeline.Builder withCull(boolean bl) {
            this.cull = Optional.of(bl);
            return this;
        }

        public RenderPipeline.Builder withBlend(BlendFunction blendFunction) {
            this.blendFunction = Optional.of(blendFunction);
            return this;
        }

        public RenderPipeline.Builder withoutBlend() {
            this.blendFunction = Optional.empty();
            return this;
        }

        public RenderPipeline.Builder withColorWrite(boolean bl) {
            this.writeColor = Optional.of(bl);
            this.writeAlpha = Optional.of(bl);
            return this;
        }

        public RenderPipeline.Builder withColorWrite(boolean bl, boolean bl2) {
            this.writeColor = Optional.of(bl);
            this.writeAlpha = Optional.of(bl2);
            return this;
        }

        public RenderPipeline.Builder withDepthWrite(boolean bl) {
            this.writeDepth = Optional.of(bl);
            return this;
        }

        public RenderPipeline.Builder withColorLogic(GlStateManager.LogicOp logicOp) {
            this.colorLogic = Optional.of(logicOp);
            return this;
        }

        public RenderPipeline.Builder withVertexFormat(VertexFormat vertexFormat, VertexFormat.Mode mode) {
            this.vertexFormat = Optional.of(vertexFormat);
            this.vertexFormatMode = Optional.of(mode);
            return this;
        }

        void withSnippet(RenderPipeline.Snippet snippet) {
            if (snippet.vertexShader.isPresent()) {
                this.vertexShader = snippet.vertexShader;
            }

            if (snippet.fragmentShader.isPresent()) {
                this.fragmentShader = snippet.fragmentShader;
            }

            if (snippet.shaderDefines.isPresent()) {
                if (this.definesBuilder.isEmpty()) {
                    this.definesBuilder = Optional.of(ShaderDefines.builder());
                }

                ShaderDefines shaderDefines = snippet.shaderDefines.get();

                for (Entry<String, String> entry : shaderDefines.values().entrySet()) {
                    this.definesBuilder.get().define(entry.getKey(), entry.getValue());
                }

                for (String string : shaderDefines.flags()) {
                    this.definesBuilder.get().define(string);
                }
            }

            snippet.samplers.ifPresent(list -> {
                if (this.samplers.isPresent()) {
                    this.samplers.get().addAll((Collection<? extends String>)list);
                } else {
                    this.samplers = Optional.of(new ArrayList<>((Collection<? extends String>)list));
                }
            });
            snippet.uniforms.ifPresent(list -> {
                if (this.uniforms.isPresent()) {
                    this.uniforms.get().addAll((Collection<? extends RenderPipeline.UniformDescription>)list);
                } else {
                    this.uniforms = Optional.of(new ArrayList<>((Collection<? extends RenderPipeline.UniformDescription>)list));
                }
            });
            if (snippet.depthTestFunction.isPresent()) {
                this.depthTestFunction = snippet.depthTestFunction;
            }

            if (snippet.cull.isPresent()) {
                this.cull = snippet.cull;
            }

            if (snippet.writeColor.isPresent()) {
                this.writeColor = snippet.writeColor;
            }

            if (snippet.writeAlpha.isPresent()) {
                this.writeAlpha = snippet.writeAlpha;
            }

            if (snippet.writeDepth.isPresent()) {
                this.writeDepth = snippet.writeDepth;
            }

            if (snippet.colorLogic.isPresent()) {
                this.colorLogic = snippet.colorLogic;
            }

            if (snippet.blendFunction.isPresent()) {
                this.blendFunction = snippet.blendFunction;
            }

            if (snippet.vertexFormat.isPresent()) {
                this.vertexFormat = snippet.vertexFormat;
            }

            if (snippet.vertexFormatMode.isPresent()) {
                this.vertexFormatMode = snippet.vertexFormatMode;
            }
        }

        public RenderPipeline.Snippet buildSnippet() {
            return new RenderPipeline.Snippet(
                this.vertexShader,
                this.fragmentShader,
                this.definesBuilder.map(ShaderDefines.Builder::build),
                this.samplers.map(Collections::unmodifiableList),
                this.uniforms.map(Collections::unmodifiableList),
                this.blendFunction,
                this.depthTestFunction,
                this.cull,
                this.writeColor,
                this.writeAlpha,
                this.writeDepth,
                this.colorLogic,
                this.vertexFormat,
                this.vertexFormatMode
            );
        }

        public RenderPipeline build() {
            if (this.location.isEmpty()) {
                throw new IllegalStateException("Missing location");
            } else if (this.vertexShader.isEmpty()) {
                throw new IllegalStateException("Missing vertex shader");
            } else if (this.fragmentShader.isEmpty()) {
                throw new IllegalStateException("Missing fragment shader");
            } else if (this.vertexFormat.isEmpty()) {
                throw new IllegalStateException("Missing vertex buffer format");
            } else if (this.vertexFormatMode.isEmpty()) {
                throw new IllegalStateException("Missing vertex mode");
            } else {
                return new RenderPipeline(
                    this.location.get(),
                    this.vertexShader.get(),
                    this.fragmentShader.get(),
                    this.definesBuilder.orElse(ShaderDefines.builder()).build(),
                    List.copyOf(this.samplers.orElse(new ArrayList<>())),
                    this.uniforms.orElse(Collections.emptyList()),
                    this.blendFunction,
                    this.depthTestFunction.orElse(DepthTestFunction.LEQUAL_DEPTH_TEST),
                    this.cull.orElse(true),
                    this.writeColor.orElse(true),
                    this.writeAlpha.orElse(true),
                    this.writeDepth.orElse(true),
                    this.colorLogic.orElse(GlStateManager.LogicOp.NONE),
                    this.vertexFormat.get(),
                    this.vertexFormatMode.get()
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public record Snippet(
        Optional<ResourceLocation> vertexShader,
        Optional<ResourceLocation> fragmentShader,
        Optional<ShaderDefines> shaderDefines,
        Optional<List<String>> samplers,
        Optional<List<RenderPipeline.UniformDescription>> uniforms,
        Optional<BlendFunction> blendFunction,
        Optional<DepthTestFunction> depthTestFunction,
        Optional<Boolean> cull,
        Optional<Boolean> writeColor,
        Optional<Boolean> writeAlpha,
        Optional<Boolean> writeDepth,
        Optional<GlStateManager.LogicOp> colorLogic,
        Optional<VertexFormat> vertexFormat,
        Optional<VertexFormat.Mode> vertexFormatMode
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record UniformDescription(String name, Uniform.Type type) {
    }
}

