package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record TexturedQuadGuiElementRenderState(
    RenderPipeline pipeline,
    TextureSetup textureSetup,
    Matrix3x2f pose,
    int x1,
    int y1,
    int x2,
    int y2,
    float u1,
    float u2,
    float v1,
    float v2,
    int color,
    @Nullable ScreenRect scissorArea
) implements SimpleGuiElementRenderState {
    @Override
    public void setupVertices(VertexConsumer vertices, float depth) {
        vertices.vertex(this.pose(), this.x1(), this.y1(), depth).texture(this.u1(), this.v1()).color(this.color());
        vertices.vertex(this.pose(), this.x1(), this.y2(), depth).texture(this.u1(), this.v2()).color(this.color());
        vertices.vertex(this.pose(), this.x2(), this.y2(), depth).texture(this.u2(), this.v2()).color(this.color());
        vertices.vertex(this.pose(), this.x2(), this.y1(), depth).texture(this.u2(), this.v1()).color(this.color());
    }
}

