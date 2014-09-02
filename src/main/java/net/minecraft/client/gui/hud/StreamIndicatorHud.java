package net.minecraft.client.gui.hud;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class StreamIndicatorHud {
    private static final Identifier STREAM_INDICATOR = new Identifier("textures/gui/stream_indicator.png");
    private final MinecraftClient client;
    private float streamIndicatorAlpha = 1.0F;
    private int streamIndicatorAlphaFade = 1;

    public StreamIndicatorHud(MinecraftClient var1) {
        this.client = var1;
    }

    public void render(int var1, int var2) {
        if (this.client.getTwitchStreamProvider().isLive()) {
            GlStateManager.enableBlend();
            int var3 = this.client.getTwitchStreamProvider().getViewerCount();
            if (var3 > 0) {
                String var4 = "" + var3;
                int var5 = this.client.textRenderer.getStringWidth(var4);
                byte var6 = 20;
                int var7 = var1 - var5 - 1;
                int var8 = var2 + 20 - 1;
                int var9 = var1;
                int var10 = var2 + 20 + this.client.textRenderer.fontHeight - 1;
                GlStateManager.disableTexture();
                Tessellator var11 = Tessellator.getInstance();
                BufferBuilder var12 = var11.getBuffer();
                GlStateManager.color(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.streamIndicatorAlpha) / 2.0F);
                var12.method_21806();
                var12.method_9742(var7, var10, 0.0);
                var12.method_9742(var9, var10, 0.0);
                var12.method_9742(var9, var8, 0.0);
                var12.method_9742(var7, var8, 0.0);
                var11.method_9927();
                GlStateManager.enableTexture();
                this.client.textRenderer.draw(var4, var1 - var5, var2 + 20, 16777215);
            }

            this.render(var1, var2, this.getPauseTextureStart(), 0);
            this.render(var1, var2, this.getMuteTextureStart(), 17);
        }
    }

    private void render(int var1, int var2, int var3, int var4) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.streamIndicatorAlpha);
        this.client.getTextureManager().bindTexture(STREAM_INDICATOR);
        float var5 = 150.0F;
        float var6 = 0.0F;
        float var7 = var3 * 0.015625F;
        float var8 = 1.0F;
        float var9 = (var3 + 16) * 0.015625F;
        Tessellator var10 = Tessellator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        var11.method_21806();
        var11.method_9728(var1 - 16 - var4, var2 + 16, var5, var6, var9);
        var11.method_9728(var1 - var4, var2 + 16, var5, var8, var9);
        var11.method_9728(var1 - var4, var2 + 0, var5, var8, var7);
        var11.method_9728(var1 - 16 - var4, var2 + 0, var5, var6, var7);
        var10.method_9927();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int getPauseTextureStart() {
        return this.client.getTwitchStreamProvider().isPaused() ? 16 : 0;
    }

    private int getMuteTextureStart() {
        return this.client.getTwitchStreamProvider().isMuted() ? 48 : 32;
    }

    public void tick() {
        if (this.client.getTwitchStreamProvider().isLive()) {
            this.streamIndicatorAlpha = this.streamIndicatorAlpha + 0.025F * this.streamIndicatorAlphaFade;
            if (this.streamIndicatorAlpha < 0.0F) {
                this.streamIndicatorAlphaFade *= -1;
                this.streamIndicatorAlpha = 0.0F;
            } else if (this.streamIndicatorAlpha > 1.0F) {
                this.streamIndicatorAlphaFade *= -1;
                this.streamIndicatorAlpha = 1.0F;
            }
        } else {
            this.streamIndicatorAlpha = 1.0F;
            this.streamIndicatorAlphaFade = 1;
        }
    }
}

