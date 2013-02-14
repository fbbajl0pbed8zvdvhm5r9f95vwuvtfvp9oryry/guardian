package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.entity.projectile.WitherSkullEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitherSkullRenderer extends EntityRenderer<WitherSkullEntity> {
    SkullModel model = new SkullModel();

    private float getYaw(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void render(WitherSkullEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        float var10 = this.getYaw(var1.lastYaw, var1.yaw, var9);
        float var11 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var9;
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var12 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        if (var1.isCharged()) {
            this.bindHttpTexture(null, "/mob/wither_invul.png");
        } else {
            this.bindHttpTexture(null, "/mob/wither.png");
        }

        this.model.render(var1, 0.0F, 0.0F, 0.0F, var10, var11, var12);
        GL11.glPopMatrix();
    }
}

