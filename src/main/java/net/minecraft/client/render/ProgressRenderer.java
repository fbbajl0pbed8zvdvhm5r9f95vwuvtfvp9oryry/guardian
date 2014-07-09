package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.ProgressListener;

@Environment(EnvType.CLIENT)
public class ProgressRenderer implements ProgressListener {
    private String stage = "";
    private Minecraft minecraft;
    private String title = "";
    private long lastTime = Minecraft.getTime();
    private boolean noAbort;
    private Window window;
    private RenderTarget target;

    public ProgressRenderer(Minecraft var1) {
        this.minecraft = var1;
        this.window = new Window(var1, var1.width, var1.height);
        this.target = new RenderTarget(var1.width, var1.height, false);
        this.target.setFilterMode(9728);
    }

    @Override
    public void updateTitle(String var1) {
        this.noAbort = false;
        this.start(var1);
    }

    @Override
    public void progressStartNoAbort(String var1) {
        this.noAbort = true;
        this.start(var1);
    }

    private void start(String var1) {
        this.title = var1;
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            if (GLX.useFbo()) {
                int var2 = this.window.getScale();
                GlStateManager.ortho(0.0, this.window.getWidth() * var2, this.window.getHeight() * var2, 0.0, 100.0, 300.0);
            } else {
                Window var3 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
                GlStateManager.ortho(0.0, var3.getScaledWidth(), var3.getScaledHeight(), 0.0, 100.0, 300.0);
            }

            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, 0.0F, -200.0F);
        }
    }

    @Override
    public void progressStage(String var1) {
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            this.lastTime = 0L;
            this.stage = var1;
            this.progressStagePercentage(-1);
            this.lastTime = 0L;
        }
    }

    @Override
    public void progressStagePercentage(int var1) {
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            long var2 = Minecraft.getTime();
            if (var2 - this.lastTime >= 100L) {
                this.lastTime = var2;
                Window var4 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
                int var5 = var4.getScale();
                int var6 = var4.getWidth();
                int var7 = var4.getHeight();
                if (GLX.useFbo()) {
                    this.target.clear();
                } else {
                    GlStateManager.clear(256);
                }

                this.target.bindWrite(false);
                GlStateManager.matrixMode(5889);
                GlStateManager.loadIdentity();
                GlStateManager.ortho(0.0, var4.getScaledWidth(), var4.getScaledHeight(), 0.0, 100.0, 300.0);
                GlStateManager.matrixMode(5888);
                GlStateManager.loadIdentity();
                GlStateManager.translatef(0.0F, 0.0F, -200.0F);
                if (!GLX.useFbo()) {
                    GlStateManager.clear(16640);
                }

                Tesselator var8 = Tesselator.getInstance();
                BufferBuilder var9 = var8.getBuffer();
                this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
                float var10 = 32.0F;
                var9.begin();
                var9.color(4210752);
                var9.vertex(0.0, var7, 0.0, 0.0, var7 / var10);
                var9.vertex(var6, var7, 0.0, var6 / var10, var7 / var10);
                var9.vertex(var6, 0.0, 0.0, var6 / var10, 0.0);
                var9.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
                var8.end();
                if (var1 >= 0) {
                    byte var11 = 100;
                    byte var12 = 2;
                    int var13 = var6 / 2 - var11 / 2;
                    int var14 = var7 / 2 + 16;
                    GlStateManager.disableTexture();
                    var9.begin();
                    var9.color(8421504);
                    var9.vertex(var13, var14, 0.0);
                    var9.vertex(var13, var14 + var12, 0.0);
                    var9.vertex(var13 + var11, var14 + var12, 0.0);
                    var9.vertex(var13 + var11, var14, 0.0);
                    var9.color(8454016);
                    var9.vertex(var13, var14, 0.0);
                    var9.vertex(var13, var14 + var12, 0.0);
                    var9.vertex(var13 + var1, var14 + var12, 0.0);
                    var9.vertex(var13 + var1, var14, 0.0);
                    var8.end();
                    GlStateManager.enableTexture();
                }

                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                this.minecraft
                    .textRenderer
                    .drawWithShadow(this.title, (var6 - this.minecraft.textRenderer.getWidth(this.title)) / 2, var7 / 2 - 4 - 16, 16777215);
                this.minecraft
                    .textRenderer
                    .drawWithShadow(this.stage, (var6 - this.minecraft.textRenderer.getWidth(this.stage)) / 2, var7 / 2 - 4 + 8, 16777215);
                this.target.unbindWrite();
                if (GLX.useFbo()) {
                    this.target.draw(var6 * var5, var7 * var5);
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

