package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class MobSpawnerBlockEntityRenderer extends BlockEntityRenderer {
    public void render(MobSpawnerBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2 + 0.5F, (float)var4, (float)var6 + 0.5F);
        renderEntity(var1.getLogic(), var2, var4, var6, var8);
        GlStateManager.popMatrix();
    }

    public static void renderEntity(SpawnerBlockEntityBehavior var0, double var1, double var3, double var5, float var7) {
        Entity var8 = var0.getRenderedEntity(var0.getWorld());
        if (var8 != null) {
            float var9 = 0.4375F;
            GlStateManager.translate(0.0F, 0.4F, 0.0F);
            GlStateManager.rotate((float)(var0.method_8464() + (var0.method_8463() - var0.method_8464()) * var7) * 10.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-30.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.4F, 0.0F);
            GlStateManager.scale(var9, var9, var9);
            var8.refreshPositionAndAngles(var1, var3, var5, 0.0F, 0.0F);
            MinecraftClient.getInstance().getEntityRenderManager().render(var8, 0.0, 0.0, 0.0, 0.0F, var7);
        }
    }
}

