package net.minecraft.client.gui.render;

import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.gui.render.state.special.SpecialGuiElementRenderState;
import net.minecraft.client.render.ProjectionMatrix2;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public abstract class SpecialGuiElementRenderer<T extends SpecialGuiElementRenderState> implements AutoCloseable {
    private static final Matrix3x2f POSE_MATRIX = new Matrix3x2f();
    protected final VertexConsumerProvider.Immediate vertexConsumers;
    @Nullable
    private GpuTexture outputColorTextureOverride;
    @Nullable
    private GpuTexture outputDepthTextureOverride;
    private final ProjectionMatrix2 projectionMatrix = new ProjectionMatrix2("PIP - " + this.getClass().getSimpleName(), -1000.0F, 1000.0F, true);

    protected SpecialGuiElementRenderer(VertexConsumerProvider.Immediate vertexConsumers) {
        this.vertexConsumers = vertexConsumers;
    }

    public void render(T elementState, GuiRenderState guiState, int windowScaleFactor) {
        int i = (elementState.x2() - elementState.x1()) * windowScaleFactor;
        int j = (elementState.y2() - elementState.y1()) * windowScaleFactor;
        this.prepareTextures(i, j);
        RenderSystem.outputColorTextureOverride = this.outputColorTextureOverride;
        RenderSystem.outputDepthTextureOverride = this.outputDepthTextureOverride;
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(i / 2.0F, this.getYOffset(j, windowScaleFactor), 0.0F);
        float f = windowScaleFactor * elementState.scale();
        matrixStack.scale(f, f, -f);
        this.render(elementState, matrixStack);
        this.vertexConsumers.draw();
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        guiState.forceAddSimpleElementToCurrentLayer(
            new TexturedQuadGuiElementRenderState(
                RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                TextureSetup.withoutGlTexture(this.outputColorTextureOverride),
                POSE_MATRIX,
                elementState.x1(),
                elementState.y1(),
                elementState.x2(),
                elementState.y2(),
                0.0F,
                1.0F,
                1.0F,
                0.0F,
                -1,
                elementState.scissorArea(),
                null
            )
        );
    }

    private void prepareTextures(int width, int height) {
        if (this.outputColorTextureOverride != null
            && (this.outputColorTextureOverride.getWidth(0) != width || this.outputColorTextureOverride.getHeight(0) != height)) {
            this.outputColorTextureOverride.close();
            this.outputColorTextureOverride = null;
            this.outputDepthTextureOverride.close();
            this.outputDepthTextureOverride = null;
        }

        if (this.outputColorTextureOverride == null) {
            this.outputColorTextureOverride = RenderSystem.getDevice()
                .createTexture(() -> "UI " + this.getName() + " texture", 12, TextureFormat.RGBA8, width, height, 1);
            this.outputColorTextureOverride.setTextureFilter(FilterMode.NEAREST, false);
            this.outputDepthTextureOverride = RenderSystem.getDevice()
                .createTexture(() -> "UI " + this.getName() + " depth texture", 8, TextureFormat.DEPTH32, width, height, 1);
        }

        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(this.outputColorTextureOverride, 0, this.outputDepthTextureOverride, 1.0);
        RenderSystem.setProjectionMatrix(this.projectionMatrix.set(width, height), ProjectionType.ORTHOGRAPHIC);
    }

    protected float getYOffset(int height, int windowScaleFactor) {
        return height;
    }

    @Override
    public void close() {
        if (this.outputColorTextureOverride != null) {
            this.outputColorTextureOverride.close();
        }

        if (this.outputDepthTextureOverride != null) {
            this.outputDepthTextureOverride.close();
        }

        this.projectionMatrix.close();
    }

    public abstract Class<T> getElementClass();

    protected abstract void render(T state, MatrixStack matrices);

    protected abstract String getName();
}

