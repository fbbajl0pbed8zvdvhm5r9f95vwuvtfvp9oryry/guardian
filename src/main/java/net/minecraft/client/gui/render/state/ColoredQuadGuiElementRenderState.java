package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiLayer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record ColoredQuadGuiElementRenderState(
    RenderPipeline pipeline,
    TextureSetup textureSetup,
    Matrix3x2f pose,
    int x0,
    int y0,
    int x1,
    int y1,
    float z,
    int col1,
    int col2,
    GuiLayer layer,
    @Nullable ScreenRect scissorArea
) implements SimpleGuiElementRenderState {
    @Override
    public void setupVertices(VertexConsumer vertices) {
        vertices.vertex(this.pose(), this.x0(), this.y0(), this.z()).color(this.col1());
        vertices.vertex(this.pose(), this.x0(), this.y1(), this.z()).color(this.col2());
        vertices.vertex(this.pose(), this.x1(), this.y1(), this.z()).color(this.col2());
        vertices.vertex(this.pose(), this.x1(), this.y0(), this.z()).color(this.col1());
    }
}

