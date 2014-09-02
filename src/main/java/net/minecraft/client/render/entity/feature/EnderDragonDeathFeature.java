package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;

@Environment(EnvType.CLIENT)
public class EnderDragonDeathFeature implements FeatureRenderer {
    public void render(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.field_3746 > 0) {
            Tessellator var9 = Tessellator.getInstance();
            BufferBuilder var10 = var9.getBuffer();
            DiffuseLighting.disable();
            float var11 = (var1.field_3746 + var4) / 200.0F;
            float var12 = 0.0F;
            if (var11 > 0.8F) {
                var12 = (var11 - 0.8F) / 0.2F;
            }

            Random var13 = new Random(432L);
            GlStateManager.disableTexture();
            GlStateManager.shadeModel(7425);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 1);
            GlStateManager.disableAlphaTest();
            GlStateManager.enableCull();
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, -1.0F, -2.0F);

            for (int var14 = 0; var14 < (var11 + var11 * var11) / 2.0F * 60.0F; var14++) {
                GlStateManager.rotate(var13.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(var13.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(var13.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(var13.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(var13.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(var13.nextFloat() * 360.0F + var11 * 90.0F, 0.0F, 0.0F, 1.0F);
                var10.method_9737(6);
                float var15 = var13.nextFloat() * 20.0F + 5.0F + var12 * 10.0F;
                float var16 = var13.nextFloat() * 2.0F + 1.0F + var12 * 2.0F;
                var10.method_21800(16777215, (int)(255.0F * (1.0F - var12)));
                var10.method_9742(0.0, 0.0, 0.0);
                var10.method_21800(16711935, 0);
                var10.method_9742(-0.866 * var16, var15, -0.5F * var16);
                var10.method_9742(0.866 * var16, var15, -0.5F * var16);
                var10.method_9742(0.0, var15, 1.0F * var16);
                var10.method_9742(-0.866 * var16, var15, -0.5F * var16);
                var9.method_9927();
            }

            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.shadeModel(7424);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableTexture();
            GlStateManager.enableAlphaTest();
            DiffuseLighting.enableNormally();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

