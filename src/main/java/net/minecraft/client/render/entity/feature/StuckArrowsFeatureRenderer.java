package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.ModelBox;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class StuckArrowsFeatureRenderer implements FeatureRenderer {
    private final LivingEntityRenderer entityRenderer;

    public StuckArrowsFeatureRenderer(LivingEntityRenderer var1) {
        this.entityRenderer = var1;
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        int var9 = var1.getStuckArrows();
        if (var9 > 0) {
            AbstractArrowEntity var10 = new AbstractArrowEntity(var1.world, var1.x, var1.y, var1.z);
            Random var11 = new Random(var1.getEntityId());
            DiffuseLighting.disable();

            for (int var12 = 0; var12 < var9; var12++) {
                GlStateManager.pushMatrix();
                ModelPart var13 = this.entityRenderer.getModel().method_4273(var11);
                ModelBox var14 = (ModelBox)var13.cuboids.get(var11.nextInt(var13.cuboids.size()));
                var13.preRender(0.0625F);
                float var15 = var11.nextFloat();
                float var16 = var11.nextFloat();
                float var17 = var11.nextFloat();
                float var18 = (var14.minX + (var14.maxX - var14.minX) * var15) / 16.0F;
                float var19 = (var14.minY + (var14.maxY - var14.minY) * var16) / 16.0F;
                float var20 = (var14.minZ + (var14.maxZ - var14.minZ) * var17) / 16.0F;
                GlStateManager.translate(var18, var19, var20);
                var15 = var15 * 2.0F - 1.0F;
                var16 = var16 * 2.0F - 1.0F;
                var17 = var17 * 2.0F - 1.0F;
                var15 *= -1.0F;
                var16 *= -1.0F;
                var17 *= -1.0F;
                float var21 = MathHelper.sqrt(var15 * var15 + var17 * var17);
                var10.prevYaw = var10.yaw = (float)(Math.atan2(var15, var17) * 180.0 / (float) Math.PI);
                var10.prevPitch = var10.pitch = (float)(Math.atan2(var16, var21) * 180.0 / (float) Math.PI);
                double var22 = 0.0;
                double var24 = 0.0;
                double var26 = 0.0;
                this.entityRenderer.getRenderManager().render(var10, var22, var24, var26, 0.0F, var4);
                GlStateManager.popMatrix();
            }

            DiffuseLighting.enableNormally();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

