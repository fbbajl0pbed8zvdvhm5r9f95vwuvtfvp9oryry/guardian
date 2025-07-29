package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.BakedGlyph;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public record GlyphEffectGuiElementRenderState(Matrix3x2f pose, BakedGlyph whiteGlyph, BakedGlyph.Rectangle effect, @Nullable ScreenRect scissorArea)
    implements SimpleGuiElementRenderState {
    @Override
    public void setupVertices(VertexConsumer vertices) {
        this.whiteGlyph.drawRectangle(this.effect, new Matrix4f().mul(this.pose), vertices, 15728880, true);
    }

    @Override
    public RenderPipeline pipeline() {
        return this.whiteGlyph.getPipeline();
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.of(Objects.requireNonNull(this.whiteGlyph.getTexture()));
    }

    @Nullable
    @Override
    public ScreenRect bounds() {
        return null;
    }
}

