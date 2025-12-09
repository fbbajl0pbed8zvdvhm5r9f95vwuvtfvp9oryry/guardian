package net.minecraft.client.gui.render.state;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public record TiledBlitRenderState(
    RenderPipeline pipeline,
    TextureSetup textureSetup,
    Matrix3x2f pose,
    int tileWidth,
    int tileHeight,
    int x0,
    int y0,
    int x1,
    int y1,
    float u0,
    float u1,
    float v0,
    float v1,
    int color,
    @Nullable ScreenRectangle scissorArea,
    @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {
    public TiledBlitRenderState(
        RenderPipeline pipeline,
        TextureSetup textureSetup,
        Matrix3x2f pose,
        int tileWidth,
        int tileHeight,
        int x0,
        int y0,
        int x1,
        int y1,
        float u0,
        float u1,
        float v0,
        float v1,
        int color,
        @Nullable ScreenRectangle scissorArea
    ) {
        this(
            pipeline,
            textureSetup,
            pose,
            tileWidth,
            tileHeight,
            x0,
            y0,
            x1,
            y1,
            u0,
            u1,
            v0,
            v1,
            color,
            scissorArea,
            getBounds(x0, y0, x1, y1, pose, scissorArea)
        );
    }

    @Override
    public void buildVertices(VertexConsumer consumer) {
        int i = this.x1() - this.x0();
        int j = this.y1() - this.y0();

        for (int k = 0; k < i; k += this.tileWidth()) {
            int l = i - k;
            int m;
            float f;
            if (this.tileWidth() <= l) {
                m = this.tileWidth();
                f = this.u1();
            } else {
                m = l;
                f = Mth.lerp((float)l / this.tileWidth(), this.u0(), this.u1());
            }

            for (int o = 0; o < j; o += this.tileHeight()) {
                int p = j - o;
                int q;
                float h;
                if (this.tileHeight() <= p) {
                    q = this.tileHeight();
                    h = this.v1();
                } else {
                    q = p;
                    h = Mth.lerp((float)p / this.tileHeight(), this.v0(), this.v1());
                }

                int t = this.x0() + k;
                int u = this.x0() + k + m;
                int v = this.y0() + o;
                int w = this.y0() + o + q;
                consumer.addVertexWith2DPose(this.pose(), t, v).setUv(this.u0(), this.v0()).setColor(this.color());
                consumer.addVertexWith2DPose(this.pose(), t, w).setUv(this.u0(), h).setColor(this.color());
                consumer.addVertexWith2DPose(this.pose(), u, w).setUv(f, h).setColor(this.color());
                consumer.addVertexWith2DPose(this.pose(), u, v).setUv(f, this.v0()).setColor(this.color());
            }
        }
    }

    private static @Nullable ScreenRectangle getBounds(int x0, int y0, int x1, int y1, Matrix3x2f pose, @Nullable ScreenRectangle scissorArea) {
        ScreenRectangle screenRectangle = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformMaxBounds(pose);
        return scissorArea != null ? scissorArea.intersection(screenRectangle) : screenRectangle;
    }
}

