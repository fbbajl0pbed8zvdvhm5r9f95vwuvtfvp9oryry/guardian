package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.AnError;
import net.minecraft.client.util.Window;
import net.minecraft.util.ProgressListener;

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
        this.window = new Window(var1, var1.width, var1.height);
        this.framebuffer = new Framebuffer(var1.width, var1.height, false);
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

    private void method_884(String var1) {
        this.title = var1;
        if (!this.client.running) {
            if (!this.field_1032) {
                throw new AnError();
            }
        } else {
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            if (GLX.supportsFbo()) {
                int var2 = this.window.getScaleFactor();
                GlStateManager.ortho(0.0, this.window.getWidth() * var2, this.window.getHeight() * var2, 0.0, 100.0, 300.0);
            } else {
                Window var3 = new Window(this.client, this.client.width, this.client.height);
                GlStateManager.ortho(0.0, var3.getScaledWidth(), var3.getScaledHeight(), 0.0, 100.0, 300.0);
            }

            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, 0.0F, -200.0F);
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
                Window var4 = new Window(this.client, this.client.width, this.client.height);
                int var5 = var4.getScaleFactor();
                int var6 = var4.getWidth();
                int var7 = var4.getHeight();
                if (GLX.supportsFbo()) {
                    this.framebuffer.clear();
                } else {
                    GlStateManager.clear(256);
                }

                this.framebuffer.bind(false);
                GlStateManager.matrixMode(5889);
                GlStateManager.loadIdentity();
                GlStateManager.ortho(0.0, var4.getScaledWidth(), var4.getScaledHeight(), 0.0, 100.0, 300.0);
                GlStateManager.matrixMode(5888);
                GlStateManager.loadIdentity();
                GlStateManager.translate(0.0F, 0.0F, -200.0F);
                if (!GLX.supportsFbo()) {
                    GlStateManager.clear(16640);
                }

                Tessellator var8 = Tessellator.getInstance();
                BufferBuilder var9 = var8.getBuffer();
                this.client.getTextureManager().bindTexture(DrawableHelper.OPTIONS_BACKGROUND_TEXTURE);
                float var10 = 32.0F;
                var9.method_21806();
                var9.method_21807(4210752);
                var9.method_9728(0.0, var7, 0.0, 0.0, var7 / var10);
                var9.method_9728(var6, var7, 0.0, var6 / var10, var7 / var10);
                var9.method_9728(var6, 0.0, 0.0, var6 / var10, 0.0);
                var9.method_9728(0.0, 0.0, 0.0, 0.0, 0.0);
                var8.method_9927();
                if (var1 >= 0) {
                    byte var11 = 100;
                    byte var12 = 2;
                    int var13 = var6 / 2 - var11 / 2;
                    int var14 = var7 / 2 + 16;
                    GlStateManager.disableTexture();
                    var9.method_21806();
                    var9.method_21807(8421504);
                    var9.method_9742(var13, var14, 0.0);
                    var9.method_9742(var13, var14 + var12, 0.0);
                    var9.method_9742(var13 + var11, var14 + var12, 0.0);
                    var9.method_9742(var13 + var11, var14, 0.0);
                    var9.method_21807(8454016);
                    var9.method_9742(var13, var14, 0.0);
                    var9.method_9742(var13, var14 + var12, 0.0);
                    var9.method_9742(var13 + var1, var14 + var12, 0.0);
                    var9.method_9742(var13 + var1, var14, 0.0);
                    var8.method_9927();
                    GlStateManager.enableTexture();
                }

                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                this.client
                    .textRenderer
                    .drawWithShadow(this.title, (var6 - this.client.textRenderer.getStringWidth(this.title)) / 2, var7 / 2 - 4 - 16, 16777215);
                this.client
                    .textRenderer
                    .drawWithShadow(this.field_1028, (var6 - this.client.textRenderer.getStringWidth(this.field_1028)) / 2, var7 / 2 - 4 + 8, 16777215);
                this.framebuffer.unbind();
                if (GLX.supportsFbo()) {
                    this.framebuffer.draw(var6 * var5, var7 * var5);
                }

                this.client.updateDisplay();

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

