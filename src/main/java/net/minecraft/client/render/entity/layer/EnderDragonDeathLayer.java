package net.minecraft.client.render.entity.layer;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EnderDragonDeathLayer implements EntityRenderLayer {
    public void render(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        Tesselator var9 = Tesselator.getInstance();
        if (var1.ticksSinceDeath > 0) {
            Lighting.turnOff();
            float var10 = (var1.ticksSinceDeath + var4) / 200.0F;
            float var11 = 0.0F;
            if (var10 > 0.8F) {
                var11 = (var10 - 0.8F) / 0.2F;
            }

            Random var12 = new Random(432L);
            GlStateManager.disableTexture();
            GlStateManager.shadeModel(7425);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 1);
            GlStateManager.disableAlphaTest();
            GlStateManager.enableCull();
            GlStateManager.depthMask(false);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -1.0F, -2.0F);

            for (int var13 = 0; var13 < (var10 + var10 * var10) / 2.0F * 60.0F; var13++) {
                GL11.glRotatef(var12.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var12.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var12.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(var12.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var12.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var12.nextFloat() * 360.0F + var10 * 90.0F, 0.0F, 0.0F, 1.0F);
                var9.begin(6);
                float var14 = var12.nextFloat() * 20.0F + 5.0F + var11 * 10.0F;
                float var15 = var12.nextFloat() * 2.0F + 1.0F + var11 * 2.0F;
                var9.color(16777215, (int)(255.0F * (1.0F - var11)));
                var9.vertex(0.0, 0.0, 0.0);
                var9.color(16711935, 0);
                var9.vertex(-0.866 * var15, var14, -0.5F * var15);
                var9.vertex(0.866 * var15, var14, -0.5F * var15);
                var9.vertex(0.0, var14, 1.0F * var15);
                var9.vertex(-0.866 * var15, var14, -0.5F * var15);
                var9.end();
            }

            GL11.glPopMatrix();
            GlStateManager.depthMask(true);
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.shadeModel(7424);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableTexture();
            GlStateManager.enableAlphaTest();
            Lighting.turnOn();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

