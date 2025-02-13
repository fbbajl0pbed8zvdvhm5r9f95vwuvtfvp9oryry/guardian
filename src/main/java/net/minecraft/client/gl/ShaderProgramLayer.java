package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ShaderProgramLayer {
    private final Identifier id;
    private final Identifier vertices;
    private final Identifier pass;
    private final Defines defs;
    private final List<String> samples;
    private final List<ShaderProgramLayer.Uniform> glUniforms;
    private final DepthTestState depthTest;
    private final boolean hasCulling;
    private final GlStateManager.LogicOp colorLogic;
    private final Optional<BlendPrograms> blender;
    private final boolean hasColor;
    private final boolean hasAlpha;
    private final boolean hasDepth;
    private final VertexFormat format;
    private final VertexFormat.DrawMode drawMode;

    protected ShaderProgramLayer(
        Identifier identifier,
        Identifier vertexId,
        Identifier pass,
        Defines defines,
        List<String> samples,
        List<ShaderProgramLayer.Uniform> glUniforms,
        Optional<BlendPrograms> blender,
        DepthTestState depthTest,
        boolean hasCulling,
        boolean hasColor,
        boolean hasAlpha,
        boolean hasDepth,
        GlStateManager.LogicOp colorLogic,
        VertexFormat format,
        VertexFormat.DrawMode drawMode
    ) {
        this.id = identifier;
        this.vertices = vertexId;
        this.pass = pass;
        this.defs = defines;
        this.samples = samples;
        this.glUniforms = glUniforms;
        this.depthTest = depthTest;
        this.hasCulling = hasCulling;
        this.blender = blender;
        this.hasColor = hasColor;
        this.hasAlpha = hasAlpha;
        this.hasDepth = hasDepth;
        this.colorLogic = colorLogic;
        this.format = format;
        this.drawMode = drawMode;
    }

    @Override
    public String toString() {
        return this.id.toString();
    }

    public void begin() {
        if (this.depthTest != DepthTestState.NO_DEPTH_TEST) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(this.applyDepthTest(this.depthTest));
        }

        if (!this.hasCulling) {
            RenderSystem.disableCull();
        }

        if (this.blender.isPresent()) {
            RenderSystem.enableBlend();
            this.blender.get().init();
        } else {
            RenderSystem.disableBlend();
        }

        if (!this.hasDepth) {
            RenderSystem.depthMask(this.hasDepth);
        }

        RenderSystem.colorMask(this.hasColor, this.hasColor, this.hasColor, this.hasAlpha);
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
    public ShaderProgram getProgram() {
        return MinecraftClient.getInstance().getShaderLoader().getOrCreateProgram(this);
    }

    public void reset() {
        if (this.depthTest != DepthTestState.NO_DEPTH_TEST) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthFunc(515);
        }

        if (!this.hasCulling) {
            RenderSystem.enableCull();
        }

        if (this.blender.isPresent()) {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }

        if (!this.hasDepth) {
            RenderSystem.depthMask(true);
        }

        if (!this.hasColor) {
            RenderSystem.colorMask(true, true, true, true);
        }

        if (this.colorLogic == GlStateManager.LogicOp.OR_REVERSE) {
            RenderSystem.disableColorLogicOp();
        }
    }

    private int applyDepthTest(DepthTestState mode) {
        return switch (mode) {
            case NO_DEPTH_TEST -> 519;
            case EQUAL_DEPTH_TEST -> 514;
            case GREATER_DEPTH_TEST -> 516;
            default -> 515;
        };
    }

    public Identifier getId() {
        return this.id;
    }

    public Boolean hasCulling() {
        return this.hasCulling;
    }

    public VertexFormat getFormat() {
        return this.format;
    }

    public VertexFormat.DrawMode getDrawMode() {
        return this.drawMode;
    }

    public Identifier getVerticies() {
        return this.vertices;
    }

    public Identifier getPass() {
        return this.pass;
    }

    public Defines getDefs() {
        return this.defs;
    }

    public List<String> getSamples() {
        return this.samples;
    }

    public List<ShaderProgramLayer.Uniform> getNames() {
        return this.glUniforms;
    }

    public static ShaderProgramLayer.Builder create(ShaderProgramLayer.Stage... stages) {
        ShaderProgramLayer.Builder builder = new ShaderProgramLayer.Builder();

        for (ShaderProgramLayer.Stage stage : stages) {
            builder.addStage(stage);
        }

        return builder;
    }

    @Environment(EnvType.CLIENT)
    public static class Builder {
        private Optional<Identifier> id = Optional.empty();
        private Optional<Identifier> pass = Optional.empty();
        private Optional<Identifier> vertices = Optional.empty();
        private Optional<Defines.Builder> defs = Optional.empty();
        private Optional<List<String>> samples = Optional.empty();
        private Optional<List<ShaderProgramLayer.Uniform>> names = Optional.empty();
        private Optional<DepthTestState> depthTest = Optional.empty();
        private Optional<Boolean> hasCulling = Optional.empty();
        private Optional<Boolean> hasColor = Optional.empty();
        private Optional<Boolean> hasAlpha = Optional.empty();
        private Optional<Boolean> hasDepth = Optional.empty();
        private Optional<GlStateManager.LogicOp> colorLogic = Optional.empty();
        private Optional<BlendPrograms> blender = Optional.empty();
        private Optional<VertexFormat> format = Optional.empty();
        private Optional<VertexFormat.DrawMode> drawMode = Optional.empty();

        Builder() {
        }

        public ShaderProgramLayer.Builder id(String name) {
            this.id = Optional.of(Identifier.ofVanilla(name));
            return this;
        }

        public ShaderProgramLayer.Builder id(Identifier id) {
            this.id = Optional.of(id);
            return this;
        }

        public ShaderProgramLayer.Builder pass(String name) {
            this.pass = Optional.of(Identifier.ofVanilla(name));
            return this;
        }

        public ShaderProgramLayer.Builder pass(Identifier pass) {
            this.pass = Optional.of(pass);
            return this;
        }

        public ShaderProgramLayer.Builder vertices(String name) {
            this.vertices = Optional.of(Identifier.ofVanilla(name));
            return this;
        }

        public ShaderProgramLayer.Builder vertices(Identifier vertices) {
            this.vertices = Optional.of(vertices);
            return this;
        }

        public ShaderProgramLayer.Builder defs(String name) {
            if (this.defs.isEmpty()) {
                this.defs = Optional.of(Defines.builder());
            }

            this.defs.get().flag(name);
            return this;
        }

        public ShaderProgramLayer.Builder defs(String name, int value) {
            if (this.defs.isEmpty()) {
                this.defs = Optional.of(Defines.builder());
            }

            this.defs.get().replace(name, value);
            return this;
        }

        public ShaderProgramLayer.Builder defs(String name, float value) {
            if (this.defs.isEmpty()) {
                this.defs = Optional.of(Defines.builder());
            }

            this.defs.get().define(name, value);
            return this;
        }

        public ShaderProgramLayer.Builder samples(String name) {
            if (this.samples.isEmpty()) {
                this.samples = Optional.of(new ArrayList<>());
            }

            this.samples.get().add(name);
            return this;
        }

        public ShaderProgramLayer.Builder uniform(String name, GlUniform.UniformType type) {
            if (this.names.isEmpty()) {
                this.names = Optional.of(new ArrayList<>());
            }

            this.names.get().add(new ShaderProgramLayer.Uniform(name, type));
            return this;
        }

        public ShaderProgramLayer.Builder depthTest(DepthTestState depthTest) {
            this.depthTest = Optional.of(depthTest);
            return this;
        }

        public ShaderProgramLayer.Builder culling(boolean cull) {
            this.hasCulling = Optional.of(cull);
            return this;
        }

        public ShaderProgramLayer.Builder blender(BlendPrograms blender) {
            this.blender = Optional.of(blender);
            return this;
        }

        public ShaderProgramLayer.Builder noBlender() {
            this.blender = Optional.empty();
            return this;
        }

        public ShaderProgramLayer.Builder color(boolean color) {
            this.hasColor = Optional.of(color);
            this.hasAlpha = Optional.of(color);
            return this;
        }

        public ShaderProgramLayer.Builder color(boolean color, boolean alpha) {
            this.hasColor = Optional.of(color);
            this.hasAlpha = Optional.of(alpha);
            return this;
        }

        public ShaderProgramLayer.Builder depth(boolean depth) {
            this.hasDepth = Optional.of(depth);
            return this;
        }

        public ShaderProgramLayer.Builder colorLogic(GlStateManager.LogicOp logic) {
            this.colorLogic = Optional.of(logic);
            return this;
        }

        public ShaderProgramLayer.Builder format(VertexFormat format, VertexFormat.DrawMode drawMode) {
            this.format = Optional.of(format);
            this.drawMode = Optional.of(drawMode);
            return this;
        }

        void addStage(ShaderProgramLayer.Stage stage) {
            if (stage.vertexShader.isPresent()) {
                this.vertices = stage.vertexShader;
            }

            if (stage.fragmentShader.isPresent()) {
                this.pass = stage.fragmentShader;
            }

            if (stage.shaderDefines.isPresent()) {
                if (this.defs.isEmpty()) {
                    this.defs = Optional.of(Defines.builder());
                }

                Defines defines = stage.shaderDefines.get();

                for (Entry<String, String> entry : defines.values().entrySet()) {
                    this.defs.get().define(entry.getKey(), entry.getValue());
                }

                for (String string : defines.flags()) {
                    this.defs.get().flag(string);
                }
            }

            stage.samplers.ifPresent(list -> {
                if (this.samples.isPresent()) {
                    this.samples.get().addAll((Collection<? extends String>)list);
                } else {
                    this.samples = Optional.of(new ArrayList<>((Collection<? extends String>)list));
                }
            });
            stage.uniforms.ifPresent(list -> {
                if (this.names.isPresent()) {
                    this.names.get().addAll((Collection<? extends ShaderProgramLayer.Uniform>)list);
                } else {
                    this.names = Optional.of(new ArrayList<>((Collection<? extends ShaderProgramLayer.Uniform>)list));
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

        public ShaderProgramLayer.Stage build() {
            return new ShaderProgramLayer.Stage(
                this.vertices,
                this.pass,
                this.defs.map(Defines.Builder::build),
                this.samples.map(Collections::unmodifiableList),
                this.names.map(Collections::unmodifiableList),
                this.blender,
                this.depthTest,
                this.hasCulling,
                this.hasColor,
                this.hasAlpha,
                this.hasDepth,
                this.colorLogic,
                this.format,
                this.drawMode
            );
        }

        public ShaderProgramLayer create() {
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
                return new ShaderProgramLayer(
                    this.id.get(),
                    this.vertices.get(),
                    this.pass.get(),
                    this.defs.orElse(Defines.builder()).build(),
                    List.copyOf(this.samples.orElse(new ArrayList<>())),
                    this.names.orElse(Collections.emptyList()),
                    this.blender,
                    this.depthTest.orElse(DepthTestState.LEQUAL_DEPTH_TEST),
                    this.hasCulling.orElse(true),
                    this.hasColor.orElse(true),
                    this.hasAlpha.orElse(true),
                    this.hasDepth.orElse(true),
                    this.colorLogic.orElse(GlStateManager.LogicOp.NONE),
                    this.format.get(),
                    this.drawMode.get()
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
        Optional<List<ShaderProgramLayer.Uniform>> uniforms,
        Optional<BlendPrograms> blendFunction,
        Optional<DepthTestState> depthTestFunction,
        Optional<Boolean> cull,
        Optional<Boolean> writeColor,
        Optional<Boolean> writeAlpha,
        Optional<Boolean> writeDepth,
        Optional<GlStateManager.LogicOp> colorLogic,
        Optional<VertexFormat> vertexFormat,
        Optional<VertexFormat.DrawMode> vertexFormatMode
    ) {
    }

    @Environment(EnvType.CLIENT)
    public record Uniform(String name, GlUniform.UniformType type) {
    }
}

