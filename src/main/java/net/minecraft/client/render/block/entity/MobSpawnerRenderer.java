package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MobSpawnerRenderer extends BlockEntityRenderer<MobSpawnerBlockEntity> {
    public void render(MobSpawnerBlockEntity mobSpawnerBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d + 0.5F, (float)e, (float)f + 0.5F);
        render(mobSpawnerBlockEntity.getSpawner(), d, e, f, g);
        GlStateManager.popMatrix();
    }

    public static void render(MobSpawner mobSpawner, double d, double e, double f, float g) {
        Entity entity = mobSpawner.getDisplayEntity();
        if (entity != null) {
            float h = 0.53125F;
            float i = Math.max(entity.m_2698934(), entity.m_1368493());
            if (i > 1.0) {
                h /= i;
            }

            GlStateManager.translatef(0.0F, 0.4F, 0.0F);
            GlStateManager.rotatef((float)MathHelper.m_4848186(g, mobSpawner.getLastRotation(), mobSpawner.getRotation()) * 10.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.2F, 0.0F);
            GlStateManager.rotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.scalef(h, h, h);
            entity.setPositionAndAngles(d, e, f, 0.0F, 0.0F);
            Minecraft.getInstance().getEntityRenderDispatcher().render(entity, 0.0, 0.0, 0.0, 0.0F, g, false);
        }
    }
}

