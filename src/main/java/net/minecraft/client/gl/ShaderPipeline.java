package net.minecraft.client.gl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.PolygonMode;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ShaderPipeline {
    private final Identifier id;
    private final Identifier vertexShader;
    private final Identifier fragmentShader;
    private final Defines defines;
    private final List<String> samples;
    private final List<ShaderPipeline.Uniform> glUniforms;
    private final DepthTestState depthTestState;
    private final PolygonMode polygonMode;
    private final boolean hasCulling;
    private final ColorLogic colorLogic;
    private final Optional<BlendPrograms> blender;
    private final boolean hasColor;
    private final boolean hasAlpha;
    private final boolean hasDepth;
    private final VertexFormat format;
    private final VertexFormat.DrawMode drawMode;
    private final float polygonOffsetFactor;
    private final float polygonOffsetUnits;

    protected ShaderPipeline(
        Identifier id,
        Identifier vertexShader,
        Identifier fragmentShader,
        Defines defines,
        List<String> samples,
        List<ShaderPipeline.Uniform> glUniforms,
        Optional<BlendPrograms> blender,
        DepthTestState depthTestState,
        PolygonMode polygonMode,
        boolean hasCulling,
        boolean hasColor,
        boolean hasAlpha,
        boolean hasDepth,
        ColorLogic colorLogic,
        VertexFormat format,
        VertexFormat.DrawMode drawMode,
        float polygonOffsetFactor,
        float polygonOffsetUnits
    ) {
        this.id = id;
        this.vertexShader = vertexShader;
        this.fragmentShader = fragmentShader;
        this.defines = defines;
        this.samples = samples;
        this.glUniforms = glUniforms;
        this.depthTestState = depthTestState;
        this.polygonMode = polygonMode;
        this.hasCulling = hasCulling;
        this.blender = blender;
        this.hasColor = hasColor;
        this.hasAlpha = hasAlpha;
        this.hasDepth = hasDepth;
        this.colorLogic = colorLogic;
        this.format = format;
        this.drawMode = drawMode;
        this.polygonOffsetFactor = polygonOffsetFactor;
        this.polygonOffsetUnits = polygonOffsetUnits;
    }

    @Override
    public String toString() {
        return this.id.toString();
    }

    public DepthTestState getDepthTestState() {
        return this.depthTestState;
    }

    public PolygonMode getPolygonMode() {
        return this.polygonMode;
    }

    public boolean hasCulling() {
        return this.hasCulling;
    }

    public ColorLogic getColorLogic() {
        return this.colorLogic;
    }

    public Optional<BlendPrograms> getBlender() {
        return this.blender;
    }

    public boolean hasColor() {
        return this.hasColor;
    }

    public boolean hasAlpha() {
        return this.hasAlpha;
    }

    public boolean hasDepth() {
        return this.hasDepth;
    }

    public float getPolygonOffsetFactor() {
        return this.polygonOffsetFactor;
    }

    public float getPolygonOffsetUnits() {
        return this.polygonOffsetUnits;
    }

    public Identifier getId() {
        return this.id;
    }

    public VertexFormat getFormat() {
        return this.format;
    }

    public VertexFormat.DrawMode getDrawMode() {
        return this.drawMode;
    }

    public Identifier getVertexShader() {
        return this.vertexShader;
    }

    public Identifier getFragmentShader() {
        return this.fragmentShader;
    }

    public Defines getDefines() {
        return this.defines;
    }

    public List<String> getSamples() {
        return this.samples;
    }

    public List<ShaderPipeline.Uniform> getGlUniforms() {
        return this.glUniforms;
    }

    public boolean needsDepthBuffer() {
        return this.depthTestState != DepthTestState.NO_DEPTH_TEST || this.polygonOffsetUnits != 0.0F || this.polygonOffsetFactor != 0.0F || this.hasDepth;
    }

    public static ShaderPipeline.Builder builder(ShaderPipeline.Stage... stages) {
        ShaderPipeline.Builder builder = new ShaderPipeline.Builder();

        for (ShaderPipeline.Stage stage : stages) {
            builder.addStage(stage);
        }

        return builder;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private Optional<Identifier> id = Optional.empty();
        private Optional<Identifier> fragmentShader = Optional.empty();
        private Optional<Identifier> vertexShader = Optional.empty();
        private Optional<Defines.Builder> defines = Optional.empty();
        private Optional<List<String>> samples = Optional.empty();
        private Optional<List<ShaderPipeline.Uniform>> glUniforms = Optional.empty();
        private Optional<DepthTestState> depthTestState = Optional.empty();
        private Optional<PolygonMode> polygonMode = Optional.empty();
        private Optional<Boolean> hasCulling = Optional.empty();
        private Optional<Boolean> hasColor = Optional.empty();
        private Optional<Boolean> hasAlpha = Optional.empty();
        private Optional<Boolean> hasDepth = Optional.empty();
        private Optional<ColorLogic> colorLogic = Optional.empty();
        private Optional<BlendPrograms> blender = Optional.empty();
        private Optional<VertexFormat> format = Optional.empty();
        private Optional<VertexFormat.DrawMode> drawMode = Optional.empty();
        private float polygonOffsetFactor;
        private float polygonOffsetUnits;

        Builder() {
        }

        public ShaderPipeline.Builder id(String name) {
            this.id = Optional.of(Identifier.ofVanilla(name));
            return this;
        }

        public ShaderPipeline.Builder id(Identifier id) {
            this.id = Optional.of(id);
            return this;
        }

        public ShaderPipeline.Builder fragmentShader(String fragmentShader) {
            this.fragmentShader = Optional.of(Identifier.ofVanilla(fragmentShader));
            return this;
        }

        public ShaderPipeline.Builder fragmentShader(Identifier fragmentShader) {
            this.fragmentShader = Optional.of(fragmentShader);
            return this;
        }

        public ShaderPipeline.Builder vertexShader(String vertexShader) {
            this.vertexShader = Optional.of(Identifier.ofVanilla(vertexShader));
            return this;
        }

        public ShaderPipeline.Builder vertexShader(Identifier vertexShader) {
            this.vertexShader = Optional.of(vertexShader);
            return this;
        }

        public ShaderPipeline.Builder defines(String flag) {
            if (this.defines.isEmpty()) {
                this.defines = Optional.of(Defines.builder());
            }

            this.defines.get().flag(flag);
            return this;
        }

        public ShaderPipeline.Builder defines(String name, int value) {
            if (this.defines.isEmpty()) {
                this.defines = Optional.of(Defines.builder());
            }

            this.defines.get().define(name, value);
            return this;
        }

        public ShaderPipeline.Builder defines(String name, float value) {
            if (this.defines.isEmpty()) {
                this.defines = Optional.of(Defines.builder());
            }

            this.defines.get().define(name, value);
            return this;
        }

        public ShaderPipeline.Builder samples(String name) {
            if (this.samples.isEmpty()) {
                this.samples = Optional.of(new ArrayList<>());
            }

            this.samples.get().add(name);
            return this;
        }

        public ShaderPipeline.Builder uniform(String name, UniformType type) {
            if (this.glUniforms.isEmpty()) {
                this.glUniforms = Optional.of(new ArrayList<>());
            }

            this.glUniforms.get().add(new ShaderPipeline.Uniform(name, type));
            return this;
        }

        public ShaderPipeline.Builder depthTestState(DepthTestState depthTestState) {
            this.depthTestState = Optional.of(depthTestState);
            return this;
        }

        public ShaderPipeline.Builder polygonMode(PolygonMode mode) {
            this.polygonMode = Optional.of(mode);
            return this;
        }

        public ShaderPipeline.Builder culling(boolean cull) {
            this.hasCulling = Optional.of(cull);
            return this;
        }

        public ShaderPipeline.Builder blender(BlendPrograms blender) {
            this.blender = Optional.of(blender);
            return this;
        }

        public ShaderPipeline.Builder noBlender() {
            this.blender = Optional.empty();
            return this;
        }

        public ShaderPipeline.Builder color(boolean color) {
            this.hasColor = Optional.of(color);
            this.hasAlpha = Optional.of(color);
            return this;
        }

        public ShaderPipeline.Builder color(boolean color, boolean alpha) {
            this.hasColor = Optional.of(color);
            this.hasAlpha = Optional.of(alpha);
            return this;
        }

        public ShaderPipeline.Builder depth(boolean depth) {
            this.hasDepth = Optional.of(depth);
            return this;
        }

        public ShaderPipeline.Builder colorLogic(ColorLogic logic) {
            this.colorLogic = Optional.of(logic);
            return this;
        }

        public ShaderPipeline.Builder format(VertexFormat format, VertexFormat.DrawMode drawMode) {
            this.format = Optional.of(format);
            this.drawMode = Optional.of(drawMode);
            return this;
        }

        public ShaderPipeline.Builder polygonOffset(float factor, float units) {
            this.polygonOffsetFactor = factor;
            this.polygonOffsetUnits = units;
            return this;
        }

        void addStage(ShaderPipeline.Stage stage) {
            if (stage.vertexShader.isPresent()) {
                this.vertexShader = stage.vertexShader;
            }

            if (stage.fragmentShader.isPresent()) {
                this.fragmentShader = stage.fragmentShader;
            }

            if (stage.shaderDefines.isPresent()) {
                if (this.defines.isEmpty()) {
                    this.defines = Optional.of(Defines.builder());
                }

                Defines defines = stage.shaderDefines.get();

                for (Entry<String, String> entry : defines.values().entrySet()) {
                    this.defines.get().define(entry.getKey(), entry.getValue());
                }

                for (String string : defines.flags()) {
                    this.defines.get().flag(string);
                }
            }

            stage.samplers.ifPresent(sampler -> {
                if (this.samples.isPresent()) {
                    this.samples.get().addAll((Collection<? extends String>)sampler);
                } else {
                    this.samples = Optional.of(new ArrayList<>((Collection<? extends String>)sampler));
                }
            });
            stage.uniforms.ifPresent(uniform -> {
                if (this.glUniforms.isPresent()) {
                    this.glUniforms.get().addAll((Collection<? extends ShaderPipeline.Uniform>)uniform);
                } else {
                    this.glUniforms = Optional.of(new ArrayList<>((Collection<? extends ShaderPipeline.Uniform>)uniform));
                }
            });
            if (stage.depthTestFunction.isPresent()) {
                this.depthTestState = stage.depthTestFunction;
            }

            if (stage.cull.isPresent()) {
                this.hasCulling = stage.cull;
            }

            if (stage.writeColor.isPresent()) {
                this.hasColor = stage.writeColor;
            }

            if (stage.writeAlpha.isPresent()) {
                this.hasAlpha = stage.writeAlpha;
            }

            if (stage.writeDepth.isPresent()) {
                this.hasDepth = stage.writeDepth;
            }

            if (stage.colorLogic.isPresent()) {
                this.colorLogic = stage.colorLogic;
            }

            if (stage.blendFunction.isPresent()) {
                this.blender = stage.blendFunction;
            }

            if (stage.vertexFormat.isPresent()) {
                this.format = stage.vertexFormat;
            }

            if (stage.vertexFormatMode.isPresent()) {
                this.drawMode = stage.vertexFormatMode;
            }
        }

        public ShaderPipeline.Stage buildStage() {
            return new ShaderPipeline.Stage(
                this.vertexShader,
                this.fragmentShader,
                this.defines.map(Defines.Builder::build),
                this.samples.map(Collections::unmodifiableList),
                this.glUniforms.map(Collections::unmodifiableList),
                this.blender,
                this.depthTestState,
                this.polygonMode,
                this.hasCulling,
                this.hasColor,
                this.hasAlpha,
                this.hasDepth,
                this.colorLogic,
                this.format,
                this.drawMode
            );
        }

        public ShaderPipeline buildPipeline() {
            if (this.id.isEmpty()) {
                throw new IllegalStateException("Missing location");
            } else if (this.vertexShader.isEmpty()) {
                throw new IllegalStateException("Missing vertex shader");
            } else if (this.fragmentShader.isEmpty()) {
                throw new IllegalStateException("Missing fragment shader");
            } else if (this.format.isEmpty()) {
                throw new IllegalStateException("Missing vertex buffer format");
            } else if (this.drawMode.isEmpty()) {
                throw new IllegalStateException("Missing vertex mode");
            } else {
                return new ShaderPipeline(
                    this.id.get(),
                    this.vertexShader.get(),
                    this.fragmentShader.get(),
                    this.defines.orElse(Defines.builder()).build(),
                    List.copyOf(this.samples.orElse(new ArrayList<>())),
                    this.glUniforms.orElse(Collections.emptyList()),
                    this.blender,
                    this.depthTestState.orElse(DepthTestState.LEQUAL_DEPTH_TEST),
                    this.polygonMode.orElse(PolygonMode.FILL),
                    this.hasCulling.orElse(true),
                    this.hasColor.orElse(true),
                    this.hasAlpha.orElse(true),
                    this.hasDepth.orElse(true),
                    this.colorLogic.orElse(ColorLogic.NONE),
                    this.format.get(),
                    this.drawMode.get(),
                    this.polygonOffsetFactor,
                    this.polygonOffsetUnits
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public record Stage(
        Optional<Identifier> vertexShader,
        Optional<Identifier> fragmentShader,
        Optional<Defines> shaderDefines,
        Optional<List<String>> samplers,
        Optional<List<ShaderPipeline.Uniform>> uniforms,
        Optional<BlendPrograms> blendFunction,
        Optional<DepthTestState> depthTestFunction,
        Optional<PolygonMode> polygonMode,
        Optional<Boolean> cull,
        Optional<Boolean> writeColor,
        Optional<Boolean> writeAlpha,
        Optional<Boolean> writeDepth,
        Optional<ColorLogic> colorLogic,
        Optional<VertexFormat> vertexFormat,
        Optional<VertexFormat.DrawMode> vertexFormatMode
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record Uniform(String name, UniformType type) {
    }
}

