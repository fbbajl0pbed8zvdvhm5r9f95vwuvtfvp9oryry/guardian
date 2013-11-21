package net.minecraft.client.gui.overlay;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class StreamOverlay {
    private static final Identifier STREAM_INDICATOR_TEXTURE = new Identifier("textures/gui/stream_indicator.png");
    private final Minecraft minecraft;
    private float f_38568307 = 1.0F;
    private int f_41291574 = 1;

    public StreamOverlay(Minecraft var1) {
        this.minecraft = var1;
    }

    public void render(float var1, float var2) {
        if (this.minecraft.getTwitchStream().isBroadcasting()) {
            GL11.glEnable(3042);
            int var3 = this.minecraft.getTwitchStream().getViewerCount();
            int var4 = 0;
            if (var3 > 0) {
                String var5 = "" + var3;
                var4 = this.minecraft.textRenderer.getWidth(var5);
                int var6 = (int)var1 + 16 - var4 - 1;
                int var7 = (int)var2 + 20 - 1;
                int var8 = (int)var1 + 16;
                int var9 = (int)var2 + 20 + this.minecraft.textRenderer.fontHeight - 1;
                GL11.glDisable(3553);
                Tesselator var10 = Tesselator.INSTANCE;
                GL11.glColor4f(0.0F, 0.0F, 0.0F, (0.65F + 0.35000002F * this.f_38568307) / 2.0F);
                var10.begin();
                var10.vertex(var6, var9, 0.0);
                var10.vertex(var8, var9, 0.0);
                var10.vertex(var8, var7, 0.0);
                var10.vertex(var6, var7, 0.0);
                var10.end();
                GL11.glEnable(3553);
                this.minecraft.textRenderer.draw(var5, (int)var1 + 16 - var4, (int)var2 + 20, 16777215);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.65F + 0.35000002F * this.f_38568307);
            this.minecraft.getTextureManager().bind(STREAM_INDICATOR_TEXTURE);
            float var12 = 150.0F;
            int var13 = this.m_81856840();
            float var14 = 0.0F;
            float var15 = var13 * 0.015625F;
            float var16 = 1.0F;
            float var17 = (var13 + 16) * 0.015625F;
            Tesselator var11 = Tesselator.INSTANCE;
            var11.begin();
            var11.vertex(var1 + 0.0F - (var4 / 2 - 8), var2 + 16.0F, var12, var14, var17);
            var11.vertex(var1 + 16.0F - (var4 / 2 - 8), var2 + 16.0F, var12, var16, var17);
            var11.vertex(var1 + 16.0F - (var4 / 2 - 8), var2 + 0.0F, var12, var16, var15);
            var11.vertex(var1 + 0.0F - (var4 / 2 - 8), var2 + 0.0F, var12, var14, var15);
            var11.end();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private int m_81856840() {
        return this.minecraft.getTwitchStream().isPaused() ? 16 : 0;
    }

    public void m_61253298() {
        if (this.minecraft.getTwitchStream().isBroadcasting()) {
            this.f_38568307 = this.f_38568307 + 0.025F * this.f_41291574;
            if (this.f_38568307 < 0.0F) {
                this.f_41291574 *= -1;
                this.f_38568307 = 0.0F;
            } else if (this.f_38568307 > 1.0F) {
                this.f_41291574 *= -1;
                this.f_38568307 = 1.0F;
            }
        } else {
            this.f_38568307 = 1.0F;
            this.f_41291574 = 1;
        }
    }
}

