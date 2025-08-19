package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11767;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public record GlyphGuiElementRenderState(Matrix3x2f pose, class_11767 renderable, @Nullable ScreenRect scissorArea) implements SimpleGuiElementRenderState {
    @Override
    public void setupVertices(VertexConsumer vertices) {
        this.renderable.method_73403(new Matrix4f().mul(this.pose), vertices, 15728880, true);
    }

    @Override
    public RenderPipeline pipeline() {
        return this.renderable.method_73400();
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.of(Objects.requireNonNull(this.renderable.textureView()));
    }

    @Nullable
    @Override
    public ScreenRect bounds() {
        return null;
    }
}

