package net.minecraft.client.gui.render.pip;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.BlitRenderState;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public abstract class PictureInPictureRenderer<T extends PictureInPictureRenderState> implements AutoCloseable {
    private static final Matrix3x2f IDENTITY_POSE = new Matrix3x2f();
    protected final MultiBufferSource.BufferSource bufferSource;
    @Nullable
    private GpuTexture texture;
    @Nullable
    private GpuTexture depthTexture;
    private final CachedOrthoProjectionMatrixBuffer projectionMatrixBuffer = new CachedOrthoProjectionMatrixBuffer(
        "PIP - " + this.getClass().getSimpleName(), -1000.0F, 1000.0F, true
    );

    protected PictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource) {
        this.bufferSource = bufferSource;
    }

    public void prepare(T pictureInPictureRenderState, GuiRenderState guiRenderState, int i) {
        int j = (pictureInPictureRenderState.x1() - pictureInPictureRenderState.x0()) * i;
        int k = (pictureInPictureRenderState.y1() - pictureInPictureRenderState.y0()) * i;
        this.prepareTexturesAndProjection(j, k);
        RenderSystem.outputColorTextureOverride = this.texture;
        RenderSystem.outputDepthTextureOverride = this.depthTexture;
        PoseStack poseStack = new PoseStack();
        poseStack.translate(j / 2.0F, this.getTranslateY(k, i), 0.0F);
        float f = i * pictureInPictureRenderState.scale();
        poseStack.scale(f, f, -f);
        this.renderToTexture(pictureInPictureRenderState, poseStack);
        this.bufferSource.endBatch();
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        guiRenderState.submitGuiElementToCurrentLayer(
            new BlitRenderState(
                RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                TextureSetup.singleTexture(this.texture),
                IDENTITY_POSE,
                pictureInPictureRenderState.x0(),
                pictureInPictureRenderState.y0(),
                pictureInPictureRenderState.x1(),
                pictureInPictureRenderState.y1(),
                0.0F,
                1.0F,
                1.0F,
                0.0F,
                -1,
                pictureInPictureRenderState.scissorArea(),
                null
            )
        );
    }

    private void prepareTexturesAndProjection(int i, int j) {
        if (this.texture != null && (this.texture.getWidth(0) != i || this.texture.getHeight(0) != j)) {
            this.texture.close();
            this.texture = null;
            this.depthTexture.close();
            this.depthTexture = null;
        }

        if (this.texture == null) {
            this.texture = RenderSystem.getDevice().createTexture(() -> "UI " + this.getTextureLabel() + " texture", 12, TextureFormat.RGBA8, i, j, 1);
            this.texture.setTextureFilter(FilterMode.NEAREST, false);
            this.depthTexture = RenderSystem.getDevice()
                .createTexture(() -> "UI " + this.getTextureLabel() + " depth texture", 8, TextureFormat.DEPTH32, i, j, 1);
        }

        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.texture, 0, this.depthTexture, 1.0);
        RenderSystem.setProjectionMatrix(this.projectionMatrixBuffer.getBuffer(i, j), ProjectionType.ORTHOGRAPHIC);
    }

    protected float getTranslateY(int i, int j) {
        return i;
    }

    @Override
    public void close() {
        if (this.texture != null) {
            this.texture.close();
        }

        if (this.depthTexture != null) {
            this.depthTexture.close();
        }

        this.projectionMatrixBuffer.close();
    }

    public abstract Class<T> getRenderStateClass();

    protected abstract void renderToTexture(T pictureInPictureRenderState, PoseStack poseStack);

    protected abstract String getTextureLabel();
}

