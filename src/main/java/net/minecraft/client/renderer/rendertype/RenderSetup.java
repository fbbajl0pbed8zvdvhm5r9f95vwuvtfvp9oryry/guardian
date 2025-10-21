package net.minecraft.client.renderer.rendertype;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public final class RenderSetup {
    final RenderPipeline pipeline;
    final Map<String, ResourceLocation> textures;
    final TextureTransform textureTransform;
    final OutputTarget outputTarget;
    final RenderSetup.OutlineProperty outlineProperty;
    final boolean useLightmap;
    final boolean useOverlay;
    final boolean affectsCrumbling;
    final boolean sortOnUpload;
    final int bufferSize;
    final LayeringTransform layeringTransform;

    RenderSetup(
        RenderPipeline renderPipeline,
        Map<String, ResourceLocation> map,
        boolean bl,
        boolean bl2,
        LayeringTransform layeringTransform,
        OutputTarget outputTarget,
        TextureTransform textureTransform,
        RenderSetup.OutlineProperty outlineProperty,
        boolean bl3,
        boolean bl4,
        int i
    ) {
        this.pipeline = renderPipeline;
        this.textures = map;
        this.outputTarget = outputTarget;
        this.textureTransform = textureTransform;
        this.useLightmap = bl;
        this.useOverlay = bl2;
        this.outlineProperty = outlineProperty;
        this.layeringTransform = layeringTransform;
        this.affectsCrumbling = bl3;
        this.sortOnUpload = bl4;
        this.bufferSize = i;
    }

    @Override
    public String toString() {
        return "RenderSetup[layeringTransform="
            + this.layeringTransform
            + ", textureTransform="
            + this.textureTransform
            + ", textures="
            + this.textures
            + ", outlineProperty="
            + this.outlineProperty
            + ", useLightmap="
            + this.useLightmap
            + ", useOverlay="
            + this.useOverlay
            + "]";
    }

    public static RenderSetup.RenderSetupBuilder builder(RenderPipeline renderPipeline) {
        return new RenderSetup.RenderSetupBuilder(renderPipeline);
    }

    public Map<String, AbstractTexture> getTextures() {
        if (this.textures.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, AbstractTexture> map = new HashMap<>();
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();

        for (Entry<String, ResourceLocation> entry : this.textures.entrySet()) {
            map.put(entry.getKey(), textureManager.getTexture(entry.getValue()));
        }

        return map;
    }

    @Environment(EnvType.CLIENT)
    public enum OutlineProperty {
        NONE("none"),
        IS_OUTLINE("is_outline"),
        AFFECTS_OUTLINE("affects_outline");

        private final String name;

        OutlineProperty(final String string) {
            this.name = string;
        }

        @Override
        public String toString() {
            return this.name;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class RenderSetupBuilder {
        private final RenderPipeline pipeline;
        private boolean useLightmap = false;
        private boolean useOverlay = false;
        private LayeringTransform layeringTransform = LayeringTransform.NO_LAYERING;
        private OutputTarget outputTarget = OutputTarget.MAIN_TARGET;
        private TextureTransform textureTransform = TextureTransform.DEFAULT_TEXTURING;
        private boolean affectsCrumbling = false;
        private boolean sortOnUpload = false;
        private int bufferSize = 1536;
        private RenderSetup.OutlineProperty outlineProperty = RenderSetup.OutlineProperty.NONE;
        private final Map<String, ResourceLocation> textures = new HashMap<>();

        RenderSetupBuilder(RenderPipeline renderPipeline) {
            this.pipeline = renderPipeline;
        }

        public RenderSetup.RenderSetupBuilder withTexture(String string, ResourceLocation resourceLocation) {
            this.textures.put(string, resourceLocation);
            return this;
        }

        public RenderSetup.RenderSetupBuilder useLightmap() {
            this.useLightmap = true;
            return this;
        }

        public RenderSetup.RenderSetupBuilder useOverlay() {
            this.useOverlay = true;
            return this;
        }

        public RenderSetup.RenderSetupBuilder affectsCrumbling() {
            this.affectsCrumbling = true;
            return this;
        }

        public RenderSetup.RenderSetupBuilder sortOnUpload() {
            this.sortOnUpload = true;
            return this;
        }

        public RenderSetup.RenderSetupBuilder bufferSize(int i) {
            this.bufferSize = i;
            return this;
        }

        public RenderSetup.RenderSetupBuilder setLayeringTransform(LayeringTransform layeringTransform) {
            this.layeringTransform = layeringTransform;
            return this;
        }

        public RenderSetup.RenderSetupBuilder setOutputTarget(OutputTarget outputTarget) {
            this.outputTarget = outputTarget;
            return this;
        }

        public RenderSetup.RenderSetupBuilder setTextureTransform(TextureTransform textureTransform) {
            this.textureTransform = textureTransform;
            return this;
        }

        public RenderSetup.RenderSetupBuilder setOutline(RenderSetup.OutlineProperty outlineProperty) {
            this.outlineProperty = outlineProperty;
            return this;
        }

        public RenderSetup createRenderSetup() {
            return new RenderSetup(
                this.pipeline,
                this.textures,
                this.useLightmap,
                this.useOverlay,
                this.layeringTransform,
                this.outputTarget,
                this.textureTransform,
                this.outlineProperty,
                this.affectsCrumbling,
                this.sortOnUpload,
                this.bufferSize
            );
        }
    }
}

