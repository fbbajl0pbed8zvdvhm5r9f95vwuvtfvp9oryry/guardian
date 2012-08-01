package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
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
    private boolean noAbort = false;

    public ProgressRenderer(Minecraft var1) {
        this.minecraft = var1;
    }

    @Override
    public void progressStart(String var1) {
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
            Window var2 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
            GL11.glClear(256);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, var2.getScaledWidth(), var2.getScaledHeight(), 0.0, 100.0, 300.0);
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
                int var5 = var4.getWidth();
                int var6 = var4.getHeight();
                GL11.glClear(256);
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                GL11.glOrtho(0.0, var4.getScaledWidth(), var4.getScaledHeight(), 0.0, 100.0, 300.0);
                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                GL11.glTranslatef(0.0F, 0.0F, -200.0F);
                GL11.glClear(16640);
                Tesselator var7 = Tesselator.INSTANCE;
                int var8 = this.minecraft.textureManager.load("/gui/background.png");
                GL11.glBindTexture(3553, var8);
                float var9 = 32.0F;
                var7.begin();
                var7.color(4210752);
                var7.vertex(0.0, var6, 0.0, 0.0, var6 / var9);
                var7.vertex(var5, var6, 0.0, var5 / var9, var6 / var9);
                var7.vertex(var5, 0.0, 0.0, var5 / var9, 0.0);
                var7.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
                var7.end();
                if (var1 >= 0) {
                    byte var10 = 100;
                    byte var11 = 2;
                    int var12 = var5 / 2 - var10 / 2;
                    int var13 = var6 / 2 + 16;
                    GL11.glDisable(3553);
                    var7.begin();
                    var7.color(8421504);
                    var7.vertex(var12, var13, 0.0);
                    var7.vertex(var12, var13 + var11, 0.0);
                    var7.vertex(var12 + var10, var13 + var11, 0.0);
                    var7.vertex(var12 + var10, var13, 0.0);
                    var7.color(8454016);
                    var7.vertex(var12, var13, 0.0);
                    var7.vertex(var12, var13 + var11, 0.0);
                    var7.vertex(var12 + var1, var13 + var11, 0.0);
                    var7.vertex(var12 + var1, var13, 0.0);
                    var7.end();
                    GL11.glEnable(3553);
                }

                this.minecraft
                    .textRenderer
                    .drawWithShadow(this.title, (var5 - this.minecraft.textRenderer.getWidth(this.title)) / 2, var6 / 2 - 4 - 16, 16777215);
                this.minecraft
                    .textRenderer
                    .drawWithShadow(this.stage, (var5 - this.minecraft.textRenderer.getWidth(this.stage)) / 2, var6 / 2 - 4 + 8, 16777215);
                Display.update();

                try {
                    Thread.yield();
                } catch (Exception var14) {
                }
            }
        }
    }

    @Override
    public void progressDone() {
    }
}

