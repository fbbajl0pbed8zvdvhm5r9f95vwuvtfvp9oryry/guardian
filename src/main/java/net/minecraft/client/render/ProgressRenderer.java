package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.ProgressListener;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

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
        this.window = new Window(var1.options, var1.width, var1.height);
        this.target = new RenderTarget(this.window.getWidth(), this.window.getHeight(), false);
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

    public void start(String var1) {
        this.title = var1;
        if (!this.minecraft.running) {
            if (!this.noAbort) {
                throw new ProgressRenderError();
            }
        } else {
            GL11.glClear(256);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            if (GLX.useFramebufferObjects) {
                int var2 = this.window.getScale();
                GL11.glOrtho(0.0, this.window.getWidth() * var2, this.window.getHeight() * var2, 0.0, 100.0, 300.0);
            } else {
                Window var3 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
                GL11.glOrtho(0.0, var3.getScaledWidth(), var3.getScaledHeight(), 0.0, 100.0, 300.0);
            }

            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -200.0F);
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
                Window var4 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
                int var5 = var4.getScale();
                int var6 = var4.getWidth();
                int var7 = var4.getHeight();
                if (GLX.useFramebufferObjects) {
                    this.target.clear();
                } else {
                    GL11.glClear(256);
                }

                this.target.bindWrite();
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                if (GLX.useFramebufferObjects) {
                    GL11.glOrtho(0.0, var6, var7, 0.0, 100.0, 300.0);
                } else {
                    GL11.glOrtho(0.0, var4.getScaledWidth(), var4.getScaledHeight(), 0.0, 100.0, 300.0);
                }

                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                GL11.glTranslatef(0.0F, 0.0F, -200.0F);
                if (!GLX.useFramebufferObjects) {
                    GL11.glClear(16640);
                }

                Tesselator var8 = Tesselator.INSTANCE;
                this.minecraft.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
                float var9 = 32.0F;
                var8.begin();
                var8.color(4210752);
                var8.vertex(0.0, var7, 0.0, 0.0, var7 / var9);
                var8.vertex(var6, var7, 0.0, var6 / var9, var7 / var9);
                var8.vertex(var6, 0.0, 0.0, var6 / var9, 0.0);
                var8.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
                var8.end();
                if (var1 >= 0) {
                    byte var10 = 100;
                    byte var11 = 2;
                    int var12 = var6 / 2 - var10 / 2;
                    int var13 = var7 / 2 + 16;
                    GL11.glDisable(3553);
                    var8.begin();
                    var8.color(8421504);
                    var8.vertex(var12, var13, 0.0);
                    var8.vertex(var12, var13 + var11, 0.0);
                    var8.vertex(var12 + var10, var13 + var11, 0.0);
                    var8.vertex(var12 + var10, var13, 0.0);
                    var8.color(8454016);
                    var8.vertex(var12, var13, 0.0);
                    var8.vertex(var12, var13 + var11, 0.0);
                    var8.vertex(var12 + var1, var13 + var11, 0.0);
                    var8.vertex(var12 + var1, var13, 0.0);
                    var8.end();
                    GL11.glEnable(3553);
                }

                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                this.minecraft
                    .textRenderer
                    .drawWithShadow(this.title, (var6 - this.minecraft.textRenderer.getWidth(this.title)) / 2, var7 / 2 - 4 - 16, 16777215);
                this.minecraft
                    .textRenderer
                    .drawWithShadow(this.stage, (var6 - this.minecraft.textRenderer.getWidth(this.stage)) / 2, var7 / 2 - 4 + 8, 16777215);
                this.target.unbindWrite();
                if (GLX.useFramebufferObjects) {
                    this.target.draw(var6 * var5, var7 * var5);
                }

                Display.update();

                try {
                    Thread.yield();
                } catch (Exception var14) {
                }
            }
        }
    }

    @Override
    public void setDone() {
    }
}

