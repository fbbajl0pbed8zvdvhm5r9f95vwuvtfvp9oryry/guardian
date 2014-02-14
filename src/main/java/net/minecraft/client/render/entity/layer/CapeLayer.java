package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CapeLayer implements EntityRenderLayer {
    private final PlayerRenderer parent;

    public CapeLayer(PlayerRenderer var1) {
        this.parent = var1;
    }

    public void render(ClientPlayerEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.hasCapeTexture() && !var1.isInvisible() && var1.isModelPartVisible(PlayerModelPart.CAPE) && var1.getCapeTextureLocation() != null) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.parent.bindTexture(var1.getCapeTextureLocation());
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 0.125F);
            double var9 = var1.lastCapeX + (var1.capeX - var1.lastCapeX) * var4 - (var1.lastX + (var1.x - var1.lastX) * var4);
            double var11 = var1.lastCapeY + (var1.capeY - var1.lastCapeY) * var4 - (var1.lastY + (var1.y - var1.lastY) * var4);
            double var13 = var1.lastCapeZ + (var1.capeZ - var1.lastCapeZ) * var4 - (var1.lastZ + (var1.z - var1.lastZ) * var4);
            float var15 = var1.lastBodyYaw + (var1.bodyYaw - var1.lastBodyYaw) * var4;
            double var16 = MathHelper.sin(var15 * (float) Math.PI / 180.0F);
            double var18 = -MathHelper.cos(var15 * (float) Math.PI / 180.0F);
            float var20 = (float)var11 * 10.0F;
            if (var20 < -6.0F) {
                var20 = -6.0F;
            }

            if (var20 > 32.0F) {
                var20 = 32.0F;
            }

            float var21 = (float)(var9 * var16 + var13 * var18) * 100.0F;
            float var22 = (float)(var9 * var18 - var13 * var16) * 100.0F;
            if (var21 < 0.0F) {
                var21 = 0.0F;
            }

            float var23 = var1.lastBob + (var1.bob - var1.lastBob) * var4;
            var20 += MathHelper.sin((var1.lastWalkDistance + (var1.walkDistance - var1.lastWalkDistance) * var4) * 6.0F) * 32.0F * var23;
            if (var1.isSneaking()) {
                var20 += 25.0F;
            }

            GL11.glRotatef(6.0F + var21 / 2.0F + var20, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var22 / 2.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-var22 / 2.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            this.parent.getModel().renderCape(0.0625F);
            GL11.glPopMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

