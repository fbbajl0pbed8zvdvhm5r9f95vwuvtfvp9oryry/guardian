package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class MobSpawnerRenderer extends BlockEntityRenderer {
    public void render(MobSpawnerBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2 + 0.5F, (float)var4, (float)var6 + 0.5F);
        renderDisplayEntity(var1.getSpawner(), var2, var4, var6, var8);
        GlStateManager.popMatrix();
    }

    public static void renderDisplayEntity(MobSpawner var0, double var1, double var3, double var5, float var7) {
        Entity var8 = var0.getDisplayEntity(var0.getWorld());
        if (var8 != null) {
            float var9 = 0.4375F;
            GlStateManager.translatef(0.0F, 0.4F, 0.0F);
            GlStateManager.rotatef((float)(var0.getLastRotation() + (var0.getRotation() - var0.getLastRotation()) * var7) * 10.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.4F, 0.0F);
            GlStateManager.scalef(var9, var9, var9);
            var8.setPositionAndAngles(var1, var3, var5, 0.0F, 0.0F);
            Minecraft.getInstance().getEntityRenderDispatcher().render(var8, 0.0, 0.0, 0.0, 0.0F, var7);
        }
    }
}

