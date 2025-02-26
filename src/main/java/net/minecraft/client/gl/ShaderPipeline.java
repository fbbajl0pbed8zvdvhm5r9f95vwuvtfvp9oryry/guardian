package net.minecraft.client.gl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10879;
import net.minecraft.class_10880;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ShaderPipeline {
    private final Identifier id;
    private final Identifier vertices;
    private final Identifier pass;
    private final Defines defines;
    private final List<String> samples;
    private final List<ShaderPipeline.Uniform> glUniforms;
    private final DepthTestState depthTest;
    private final class_10880 field_57896;
    private final boolean hasCulling;
    private final class_10879 colorLogic;
    private final Optional<BlendPrograms> blender;
    private final boolean hasColor;
    private final boolean hasAlpha;
    private final boolean hasDepth;
    private final VertexFormat format;
    private final VertexFormat.DrawMode drawMode;
    private final float field_57897;
    private final float field_57898;

    protected ShaderPipeline(
        Identifier id,
        Identifier vertices,
        Identifier pass,
        Defines defines,
        List<String> samples,
        List<ShaderPipeline.Uniform> glUniforms,
        Optional<BlendPrograms> blender,
        DepthTestState depthTest,
        class_10880 enum_,
        boolean bl,
        boolean bl2,
        boolean bl3,
        boolean bl4,
        class_10879 enum_2,
        VertexFormat vertexFormat,
        VertexFormat.DrawMode drawMode,
        float f,
        float g
    ) {
        this.id = id;
        this.vertices = vertices;
        this.pass = pass;
        this.defines = defines;
        this.samples = samples;
        this.glUniforms = glUniforms;
        this.depthTest = depthTest;
        this.field_57896 = enum_;
        this.hasCulling = bl;
        this.blender = blender;
        this.hasColor = bl2;
        this.hasAlpha = bl3;
        this.hasDepth = bl4;
        this.colorLogic = enum_2;
        this.format = vertexFormat;
        this.drawMode = drawMode;
        this.field_57897 = f;
        this.field_57898 = g;
    }

    @Override
    public String toString() {
        return this.id.toString();
    }

    public DepthTestState method_68433() {
        return this.depthTest;
    }

    public class_10880 method_68434() {
        return this.field_57896;
    }

    public boolean hasCulling() {
        return this.hasCulling;
    }

    public class_10879 method_68435() {
        return this.colorLogic;
    }

    public Optional<BlendPrograms> method_68436() {
        return this.blender;
    }

    public boolean method_68437() {
        return this.hasColor;
    }

    public boolean method_68438() {
        return this.hasAlpha;
    }

    public boolean method_68439() {
        return this.hasDepth;
    }

    public float method_68440() {
        return this.field_57897;
    }

    public float method_68441() {
        return this.field_57898;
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

    public Identifier getVertices() {
        return this.vertices;
    }

    public Identifier getPass() {
        return this.pass;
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

    public boolean method_68442() {
        return this.depthTest != DepthTestState.NO_DEPTH_TEST || this.field_57898 != 0.0F || this.field_57897 != 0.0F || this.hasDepth;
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
        private Optional<Identifier> pass = Optional.empty();
        private Optional<Identifier> vertices = Optional.empty();
        private Optional<Defines.Builder> defines = Optional.empty();
        private Optional<List<String>> samples = Optional.empty();
        private Optional<List<ShaderPipeline.Uniform>> glUniforms = Optional.empty();
        private Optional<DepthTestState> depthTest = Optional.empty();
        private Optional<class_10880> field_57899 = Optional.empty();
        private Optional<Boolean> hasCulling = Optional.empty();
        private Optional<Boolean> hasColor = Optional.empty();
        private Optional<Boolean> hasAlpha = Optional.empty();
        private Optional<Boolean> hasDepth = Optional.empty();
        private Optional<class_10879> colorLogic = Optional.empty();
        private Optional<BlendPrograms> blender = Optional.empty();
        private Optional<VertexFormat> format = Optional.empty();
        private Optional<VertexFormat.DrawMode> drawMode = Optional.empty();
        private float field_57900;
        private float field_57901;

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

        public ShaderPipeline.Builder pass(String name) {
            this.pass = Optional.of(Identifier.ofVanilla(name));
            return this;
        }

        public ShaderPipeline.Builder pass(Identifier pass) {
            this.pass = Optional.of(pass);
            return this;
        }

        public ShaderPipeline.Builder vertices(String name) {
            this.vertices = Optional.of(Identifier.ofVanilla(name));
            return this;
        }

        public ShaderPipeline.Builder vertices(Identifier vertices) {
            this.vertices = Optional.of(vertices);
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

        public ShaderPipeline.Builder depthTest(DepthTestState depthTest) {
            this.depthTest = Optional.of(depthTest);
            return this;
        }

        public ShaderPipeline.Builder method_68444(class_10880 enum_) {
            this.field_57899 = Optional.of(enum_);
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

        public ShaderPipeline.Builder colorLogic(class_10879 logic) {
            this.colorLogic = Optional.of(logic);
            return this;
        }

        public ShaderPipeline.Builder format(VertexFormat format, VertexFormat.DrawMode drawMode) {
            this.format = Optional.of(format);
            this.drawMode = Optional.of(drawMode);
            return this;
        }

        public ShaderPipeline.Builder method_68443(float f, float g) {
            this.field_57900 = f;
            this.field_57901 = g;
            return this;
        }

        void addStage(ShaderPipeline.Stage stage) {
            if (stage.vertexShader.isPresent()) {
                this.vertices = stage.vertexShader;
            }

            if (stage.fragmentShader.isPresent()) {
                this.pass = stage.fragmentShader;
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
                this.depthTest = stage.depthTestFunction;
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

        public ShaderPipeline.Stage build() {
            return new ShaderPipeline.Stage(
                this.vertices,
                this.pass,
                this.defines.map(Defines.Builder::build),
                this.samples.map(Collections::unmodifiableList),
                this.glUniforms.map(Collections::unmodifiableList),
                this.blender,
                this.depthTest,
                this.field_57899,
                this.hasCulling,
                this.hasColor,
                this.hasAlpha,
                this.hasDepth,
                this.colorLogic,
                this.format,
                this.drawMode
            );
        }

        public ShaderPipeline create() {
            if (this.id.isEmpty()) {
                throw new IllegalStateException("Missing location");
            } else if (this.vertices.isEmpty()) {
                throw new IllegalStateException("Missing vertex shader");
            } else if (this.pass.isEmpty()) {
                throw new IllegalStateException("Missing fragment shader");
            } else if (this.format.isEmpty()) {
                throw new IllegalStateException("Missing vertex buffer format");
            } else if (this.drawMode.isEmpty()) {
                throw new IllegalStateException("Missing vertex mode");
            } else {
                return new ShaderPipeline(
                    this.id.get(),
                    this.vertices.get(),
                    this.pass.get(),
                    this.defines.orElse(Defines.builder()).build(),
                    List.copyOf(this.samples.orElse(new ArrayList<>())),
                    this.glUniforms.orElse(Collections.emptyList()),
                    this.blender,
                    this.depthTest.orElse(DepthTestState.LEQUAL_DEPTH_TEST),
                    this.field_57899.orElse(class_10880.FILL),
                    this.hasCulling.orElse(true),
                    this.hasColor.orElse(true),
                    this.hasAlpha.orElse(true),
                    this.hasDepth.orElse(true),
                    this.colorLogic.orElse(class_10879.NONE),
                    this.format.get(),
                    this.drawMode.get(),
                    this.field_57900,
                    this.field_57901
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
        Optional<class_10880> polygonMode,
        Optional<Boolean> cull,
        Optional<Boolean> writeColor,
        Optional<Boolean> writeAlpha,
        Optional<Boolean> writeDepth,
        Optional<class_10879> colorLogic,
        Optional<VertexFormat> vertexFormat,
        Optional<VertexFormat.DrawMode> vertexFormatMode
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record Uniform(String name, UniformType type) {
    }
}

