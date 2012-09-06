package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.entity.EnderCrystalModel;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer {
    private Model f_93076308 = new EnderCrystalModel(0.0F);

    public void render(BeaconBlockEntity var1, double var2, double var4, double var6, float var8) {
        if (var1.hasWorld()) {
            float var9 = (float)var1.getWorld().getTime() + var8;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2 + 0.5F, (float)var4 + 0.2F, (float)var6 + 0.5F);
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            this.bindTexture("/misc/beacon.png");
            float var10 = MathHelper.sin(var9 * 0.2F) / 2.0F + 0.5F;
            var10 = var10 * var10 + var10;
            this.f_93076308.render(null, 0.0F, var9 * 3.0F, var10 * 0.05F, 0.0F, 0.0F, 0.0625F);
            GL11.glPopMatrix();
        }

        float var25 = var1.getBeamAngle();
        if (var25 > 0.0F) {
            Tesselator var27 = Tesselator.INSTANCE;
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);

            for (int var11 = 0; var11 < 4; var11++) {
                var27.begin(5);
                var27.color(255, 255, 255, 32);
                double var12 = 0.1 + var11 * 0.2;
                double var14 = 0.1 + var11 * 0.2;
                var14 *= 0.9;

                for (int var16 = 0; var16 < 5; var16++) {
                    double var17 = -var12;
                    double var19 = -var12;
                    if (var16 == 1 || var16 == 2) {
                        var17 += var12 * 2.0;
                    }

                    if (var16 == 2 || var16 == 3) {
                        var19 += var12 * 2.0;
                    }

                    double var21 = -var14;
                    double var23 = -var14;
                    if (var16 == 1 || var16 == 2) {
                        var21 += var14 * 2.0;
                    }

                    if (var16 == 2 || var16 == 3) {
                        var23 += var14 * 2.0;
                    }

                    var27.vertex(var2 + 0.5 + var21, var4, var6 + 0.5 + var23);
                    var27.vertex(var2 + 0.5 + var17 * 1.0 * var25, var4 + 256.0F * var25, var6 + 0.5 + var19 * 1.0 * var25);
                }

                var27.end();
            }

            GL11.glDisable(3042);
            GL11.glEnable(2896);
            GL11.glEnable(3553);
            GL11.glDepthMask(true);
        }
    }
}

