package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.AnError;
import net.minecraft.client.util.Window;
import net.minecraft.util.ProgressListener;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LoadingScreenRenderer implements ProgressListener {
    private String field_1028 = "";
    private Minecraft client;
    private String title = "";
    private long field_1031 = Minecraft.getTime();
    private boolean field_1032 = false;

    public LoadingScreenRenderer(Minecraft var1) {
        this.client = var1;
    }

    @Override
    public void setTitleAndTask(String var1) {
        this.field_1032 = false;
        this.method_884(var1);
    }

    @Override
    public void setTitle(String var1) {
        this.field_1032 = true;
        this.method_884(var1);
    }

    public void method_884(String var1) {
        this.title = var1;
        if (!this.client.running) {
            if (!this.field_1032) {
                throw new AnError();
            }
        } else {
            Window var2 = new Window(this.client.options, this.client.width, this.client.height);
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
    public void setTask(String var1) {
        if (!this.client.running) {
            if (!this.field_1032) {
                throw new AnError();
            }
        } else {
            this.field_1031 = 0L;
            this.field_1028 = var1;
            this.setProgressPercentage(-1);
            this.field_1031 = 0L;
        }
    }

    @Override
    public void setProgressPercentage(int var1) {
        if (!this.client.running) {
            if (!this.field_1032) {
                throw new AnError();
            }
        } else {
            long var2 = Minecraft.getTime();
            if (var2 - this.field_1031 >= 100L) {
                this.field_1031 = var2;
                Window var4 = new Window(this.client.options, this.client.width, this.client.height);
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
                Tessellator var7 = Tessellator.INSTANCE;
                int var8 = this.client.textureManager.getTextureFromPath("/gui/background.png");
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

                this.client.textRenderer.method_956(this.title, (var5 - this.client.textRenderer.getStringWidth(this.title)) / 2, var6 / 2 - 4 - 16, 16777215);
                this.client
                    .textRenderer
                    .method_956(this.field_1028, (var5 - this.client.textRenderer.getStringWidth(this.field_1028)) / 2, var6 / 2 - 4 + 8, 16777215);
                Display.update();

                try {
                    Thread.yield();
                } catch (Exception var14) {
                }
            }
        }
    }

    @Override
    public void setFinished() {
    }
}

