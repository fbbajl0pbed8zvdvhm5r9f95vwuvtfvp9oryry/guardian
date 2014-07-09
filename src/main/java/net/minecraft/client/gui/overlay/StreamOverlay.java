package net.minecraft.client.gui.overlay;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class StreamOverlay {
    private static final Identifier STREAM_INDICATOR_TEXTURE = new Identifier("textures/gui/stream_indicator.png");
    private final Minecraft minecraft;
    private float f_3884854 = 1.0F;
    private int f_1320308 = 1;

    public StreamOverlay(Minecraft var1) {
        this.minecraft = var1;
    }

    public void render(int var1, int var2) {
        if (this.minecraft.getTwitchStream().isBroadcasting()) {
            GlStateManager.enableBlend();
            int var3 = this.minecraft.getTwitchStream().getViewerCount();
            if (var3 > 0) {
                String var4 = "" + var3;
                int var5 = this.minecraft.textRenderer.getWidth(var4);
                byte var6 = 20;
                int var7 = var1 - var5 - 1;
                int var8 = var2 + 20 - 1;
                int var9 = var1;
                int var10 = var2 + 20 + this.minecraft.textRenderer.fontHeight - 1;
                GlStateManager.disableTexture();
                Tesselator var11 = Tesselator.getInstance();
                BufferBuilder var12 = var11.getBuffer();
                GlStateManager.color4f(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.f_3884854) / 2.0F);
                var12.begin();
                var12.vertex(var7, var10, 0.0);
                var12.vertex(var9, var10, 0.0);
                var12.vertex(var9, var8, 0.0);
                var12.vertex(var7, var8, 0.0);
                var11.end();
                GlStateManager.enableTexture();
                this.minecraft.textRenderer.draw(var4, var1 - var5, var2 + 20, 16777215);
            }

            this.m_4136843(var1, var2, this.m_2344031(), 0);
            this.m_4136843(var1, var2, this.m_2041700(), 17);
        }
    }

    private void m_4136843(int var1, int var2, int var3, int var4) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.f_3884854);
        this.minecraft.getTextureManager().bind(STREAM_INDICATOR_TEXTURE);
        float var5 = 150.0F;
        float var6 = 0.0F;
        float var7 = var3 * 0.015625F;
        float var8 = 1.0F;
        float var9 = (var3 + 16) * 0.015625F;
        Tesselator var10 = Tesselator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        var11.begin();
        var11.vertex(var1 - 16 - var4, var2 + 16, var5, var6, var9);
        var11.vertex(var1 - var4, var2 + 16, var5, var8, var9);
        var11.vertex(var1 - var4, var2 + 0, var5, var8, var7);
        var11.vertex(var1 - 16 - var4, var2 + 0, var5, var6, var7);
        var10.end();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int m_2344031() {
        return this.minecraft.getTwitchStream().isPaused() ? 16 : 0;
    }

    private int m_2041700() {
        return this.minecraft.getTwitchStream().m_1283038() ? 48 : 32;
    }

    public void m_6080915() {
        if (this.minecraft.getTwitchStream().isBroadcasting()) {
            this.f_3884854 = this.f_3884854 + 0.025F * this.f_1320308;
            if (this.f_3884854 < 0.0F) {
                this.f_1320308 *= -1;
                this.f_3884854 = 0.0F;
            } else if (this.f_3884854 > 1.0F) {
                this.f_1320308 *= -1;
                this.f_3884854 = 1.0F;
            }
        } else {
            this.f_3884854 = 1.0F;
            this.f_1320308 = 1;
        }
    }
}

