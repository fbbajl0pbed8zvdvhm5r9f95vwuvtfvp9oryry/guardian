package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.AnError;
import net.minecraft.client.util.Window;
import net.minecraft.util.ProgressListener;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LoadingScreenRenderer implements ProgressListener {
    private String field_1028 = "";
    private MinecraftClient client;
    private String title = "";
    private long field_1031 = MinecraftClient.getTime();
    private boolean field_1032;
    private Window window;
    private Framebuffer framebuffer;

    public LoadingScreenRenderer(MinecraftClient var1) {
        this.client = var1;
        this.window = new Window(var1.options, var1.width, var1.height);
        this.framebuffer = new Framebuffer(this.window.getWidth(), this.window.getHeight(), false);
        this.framebuffer.setTexFilter(9728);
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
            GL11.glClear(256);
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            if (GLX.supportsFbo()) {
                int var2 = this.window.getScaleFactor();
                GL11.glOrtho(0.0, this.window.getWidth() * var2, this.window.getHeight() * var2, 0.0, 100.0, 300.0);
            } else {
                Window var3 = new Window(this.client.options, this.client.width, this.client.height);
                GL11.glOrtho(0.0, var3.getScaledWidth(), var3.getScaledHeight(), 0.0, 100.0, 300.0);
            }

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
            long var2 = MinecraftClient.getTime();
            if (var2 - this.field_1031 >= 100L) {
                this.field_1031 = var2;
                Window var4 = new Window(this.client.options, this.client.width, this.client.height);
                int var5 = var4.getScaleFactor();
                int var6 = var4.getWidth();
                int var7 = var4.getHeight();
                if (GLX.supportsFbo()) {
                    this.framebuffer.clear();
                } else {
                    GL11.glClear(256);
                }

                this.framebuffer.bind(true);
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                if (GLX.supportsFbo()) {
                    GL11.glOrtho(0.0, var6, var7, 0.0, 100.0, 300.0);
                } else {
                    GL11.glOrtho(0.0, var4.getScaledWidth(), var4.getScaledHeight(), 0.0, 100.0, 300.0);
                }

                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                GL11.glTranslatef(0.0F, 0.0F, -200.0F);
                if (!GLX.supportsFbo()) {
                    GL11.glClear(16640);
                }

                Tessellator var8 = Tessellator.INSTANCE;
                this.client.getTextureManager().bindTexture(DrawableHelper.field_22503);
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
                GLX.glBlendFuncSeparate(770, 771, 1, 0);
                this.client.textRenderer.method_956(this.title, (var6 - this.client.textRenderer.getStringWidth(this.title)) / 2, var7 / 2 - 4 - 16, 16777215);
                this.client
                    .textRenderer
                    .method_956(this.field_1028, (var6 - this.client.textRenderer.getStringWidth(this.field_1028)) / 2, var7 / 2 - 4 + 8, 16777215);
                this.framebuffer.unbind();
                if (GLX.supportsFbo()) {
                    this.framebuffer.draw(var6 * var5, var7 * var5);
                }

                this.client.method_6648();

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

