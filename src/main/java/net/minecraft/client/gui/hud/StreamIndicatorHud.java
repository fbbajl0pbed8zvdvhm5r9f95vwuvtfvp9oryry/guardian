package net.minecraft.client.gui.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class StreamIndicatorHud {
    private static final Identifier STREAM_INDICATOR = new Identifier("textures/gui/stream_indicator.png");
    private final MinecraftClient client;
    private float streamIndicatorAlpha = 1.0F;
    private int streamIndicatorAlphaFade = 1;

    public StreamIndicatorHud(MinecraftClient var1) {
        this.client = var1;
    }

    public void render(float var1, float var2) {
        if (this.client.getTwitchStreamProvider().method_7257()) {
            GL11.glEnable(3042);
            int var3 = this.client.getTwitchStreamProvider().method_7240();
            int var4 = 0;
            if (var3 > 0) {
                String var5 = "" + var3;
                var4 = this.client.textRenderer.getStringWidth(var5);
                int var6 = (int)var1 + 16 - var4 - 1;
                int var7 = (int)var2 + 20 - 1;
                int var8 = (int)var1 + 16;
                int var9 = (int)var2 + 20 + this.client.textRenderer.fontHeight - 1;
                GL11.glDisable(3553);
                Tessellator var10 = Tessellator.INSTANCE;
                GL11.glColor4f(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.streamIndicatorAlpha) / 2.0F);
                var10.begin();
                var10.vertex(var6, var9, 0.0);
                var10.vertex(var8, var9, 0.0);
                var10.vertex(var8, var7, 0.0);
                var10.vertex(var6, var7, 0.0);
                var10.end();
                GL11.glEnable(3553);
                this.client.textRenderer.draw(var5, (int)var1 + 16 - var4, (int)var2 + 20, 16777215);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.streamIndicatorAlpha);
            this.client.getTextureManager().bindTexture(STREAM_INDICATOR);
            float var12 = 150.0F;
            int var13 = this.getPauseTextureStart();
            float var14 = 0.0F;
            float var15 = var13 * 0.015625F;
            float var16 = 1.0F;
            float var17 = (var13 + 16) * 0.015625F;
            Tessellator var11 = Tessellator.INSTANCE;
            var11.begin();
            var11.vertex(var1 + 0.0F - (var4 / 2 - 8), var2 + 16.0F, var12, var14, var17);
            var11.vertex(var1 + 16.0F - (var4 / 2 - 8), var2 + 16.0F, var12, var16, var17);
            var11.vertex(var1 + 16.0F - (var4 / 2 - 8), var2 + 0.0F, var12, var16, var15);
            var11.vertex(var1 + 0.0F - (var4 / 2 - 8), var2 + 0.0F, var12, var14, var15);
            var11.end();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private int getPauseTextureStart() {
        return this.client.getTwitchStreamProvider().method_7258() ? 16 : 0;
    }

    public void tick() {
        if (this.client.getTwitchStreamProvider().method_7257()) {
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

