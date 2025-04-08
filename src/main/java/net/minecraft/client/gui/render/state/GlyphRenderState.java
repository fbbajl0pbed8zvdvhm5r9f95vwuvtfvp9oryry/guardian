package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiLayer;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public record GlyphRenderState(
    RenderPipeline pipeline,
    TextureSetup textureSetup,
    Matrix3x2f pose,
    float x0,
    float y0,
    float x1,
    float y1,
    float shearY0,
    float shearY1,
    float z,
    float u0,
    float u1,
    float v0,
    float v1,
    int color,
    int packedLightCoords,
    GuiLayer layer,
    @Nullable ScreenRectangle scissorArea
) implements GuiElementRenderState {
    @Override
    public void buildVertices(VertexConsumer vertexConsumer) {
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x0() + this.shearY0(), this.y0(), this.z())
            .setUv(this.u0(), this.v0())
            .setLight(this.packedLightCoords())
            .setColor(this.color());
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x0() + this.shearY1(), this.y1(), this.z())
            .setUv(this.u0(), this.v1())
            .setLight(this.packedLightCoords())
            .setColor(this.color());
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x1() + this.shearY1(), this.y1(), this.z())
            .setUv(this.u1(), this.v1())
            .setLight(this.packedLightCoords())
            .setColor(this.color());
        vertexConsumer.addVertexWith2DPose(this.pose(), this.x1() + this.shearY0(), this.y0(), this.z())
            .setUv(this.u1(), this.v0())
            .setLight(this.packedLightCoords())
            .setColor(this.color());
    }
}

