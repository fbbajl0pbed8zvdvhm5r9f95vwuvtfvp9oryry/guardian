package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
public class ProgressRenderer implements ProgressListener {
    private String stage = "";
    private final Minecraft minecraft;
    private String title = "";
    private long lastTime = Minecraft.getTime();
    private boolean noAbort;
    private final Window window;
    private final RenderTarget target;

    public ProgressRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.window = new Window(minecraft);
        this.target = new RenderTarget(minecraft.width, minecraft.height, false);
        this.target.setFilterMode(9728);
    }

    @Override
    public void updateTitle(String string) {
        this.noAbort = false;
        this.start(string);
    }

    @Override
    public void progressStartNoAbort(String string) {
        this.noAbort = true;
        this.start(string);
    }

    private void start(String string) {
        this.title = string;
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            if (GLX.useFbo()) {
                int i = this.window.getScale();
                GlStateManager.ortho(0.0, this.window.getWidth() * i, this.window.getHeight() * i, 0.0, 100.0, 300.0);
            } else {
                Window window = new Window(this.minecraft);
                GlStateManager.ortho(0.0, window.getScaledWidth(), window.getScaledHeight(), 0.0, 100.0, 300.0);
            }

            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, 0.0F, -200.0F);
        }
    }

    @Override
    public void progressStage(String string) {
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            this.lastTime = 0L;
            this.stage = string;
            this.progressStagePercentage(-1);
            this.lastTime = 0L;
        }
    }

    @Override
    public void progressStagePercentage(int i) {
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            long l = Minecraft.getTime();
            if (l - this.lastTime >= 100L) {
                this.lastTime = l;
                Window window = new Window(this.minecraft);
                int j = window.getScale();
                int k = window.getWidth();
                int m = window.getHeight();
                if (GLX.useFbo()) {
                    this.target.clear();
                } else {
                    GlStateManager.clear(256);
                }

                this.target.bindWrite(false);
                GlStateManager.matrixMode(5889);
                GlStateManager.loadIdentity();
                GlStateManager.ortho(0.0, window.getScaledWidth(), window.getScaledHeight(), 0.0, 100.0, 300.0);
                GlStateManager.matrixMode(5888);
                GlStateManager.loadIdentity();
                GlStateManager.translatef(0.0F, 0.0F, -200.0F);
                if (!GLX.useFbo()) {
                    GlStateManager.clear(16640);
                }

                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();
                this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
                float f = 32.0F;
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(0.0, m, 0.0).texture(0.0, m / 32.0F).color(64, 64, 64, 255).nextVertex();
                bufferBuilder.vertex(k, m, 0.0).texture(k / 32.0F, m / 32.0F).color(64, 64, 64, 255).nextVertex();
                bufferBuilder.vertex(k, 0.0, 0.0).texture(k / 32.0F, 0.0).color(64, 64, 64, 255).nextVertex();
                bufferBuilder.vertex(0.0, 0.0, 0.0).texture(0.0, 0.0).color(64, 64, 64, 255).nextVertex();
                tesselator.end();
                if (i >= 0) {
                    int n = 100;
                    int o = 2;
                    int p = k / 2 - 50;
                    int q = m / 2 + 16;
                    GlStateManager.disableTexture();
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder.vertex(p, q, 0.0).color(128, 128, 128, 255).nextVertex();
                    bufferBuilder.vertex(p, q + 2, 0.0).color(128, 128, 128, 255).nextVertex();
                    bufferBuilder.vertex(p + 100, q + 2, 0.0).color(128, 128, 128, 255).nextVertex();
                    bufferBuilder.vertex(p + 100, q, 0.0).color(128, 128, 128, 255).nextVertex();
                    bufferBuilder.vertex(p, q, 0.0).color(128, 255, 128, 255).nextVertex();
                    bufferBuilder.vertex(p, q + 2, 0.0).color(128, 255, 128, 255).nextVertex();
                    bufferBuilder.vertex(p + i, q + 2, 0.0).color(128, 255, 128, 255).nextVertex();
                    bufferBuilder.vertex(p + i, q, 0.0).color(128, 255, 128, 255).nextVertex();
                    tesselator.end();
                    GlStateManager.enableTexture();
                }

                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
                );
                this.minecraft.textRenderer.drawWithShadow(this.title, (k - this.minecraft.textRenderer.getWidth(this.title)) / 2, m / 2 - 4 - 16, 16777215);
                this.minecraft.textRenderer.drawWithShadow(this.stage, (k - this.minecraft.textRenderer.getWidth(this.stage)) / 2, m / 2 - 4 + 8, 16777215);
                this.target.unbindWrite();
                if (GLX.useFbo()) {
                    this.target.draw(k * j, m * j);
                }

                this.minecraft.updateDisplay();

                try {
                    Thread.yield();
                } catch (Exception var15) {
                }
            }
        }
    }

    @Override
    public void setDone() {
    }
}

