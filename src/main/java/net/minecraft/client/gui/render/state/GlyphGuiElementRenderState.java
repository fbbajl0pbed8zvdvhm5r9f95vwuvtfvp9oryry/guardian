package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public record GlyphGuiElementRenderState(Matrix3x2f pose, TextDrawable renderable, @Nullable ScreenRect scissorArea) implements SimpleGuiElementRenderState {
    @Override
    public void setupVertices(VertexConsumer vertices) {
        this.renderable.render(new Matrix4f().mul(this.pose), vertices, 15728880, true);
    }

    @Override
    public RenderPipeline pipeline() {
        return this.renderable.getPipeline();
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.of(this.renderable.textureView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
    }

    @Nullable
    @Override
    public ScreenRect bounds() {
        return null;
    }
}

