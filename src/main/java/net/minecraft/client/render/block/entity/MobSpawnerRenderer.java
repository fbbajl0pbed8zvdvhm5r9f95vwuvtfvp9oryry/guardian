package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class MobSpawnerRenderer extends BlockEntityRenderer<MobSpawnerBlockEntity> {
    public void render(MobSpawnerBlockEntity mobSpawnerBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d + 0.5F, (float)e, (float)f + 0.5F);
        renderDisplayEntity(mobSpawnerBlockEntity.getSpawner(), d, e, f, g);
        GlStateManager.popMatrix();
    }

    public static void renderDisplayEntity(MobSpawner mobSpawner, double d, double e, double f, float g) {
        Entity entity = mobSpawner.getDisplayEntity();
        if (entity != null) {
            float h = 0.53125F;
            float i = Math.max(entity.width, entity.height);
            if (i > 1.0) {
                h /= i;
            }

            GlStateManager.translatef(0.0F, 0.4F, 0.0F);
            GlStateManager.rotatef(
                (float)(mobSpawner.getLastRotation() + (mobSpawner.getRotation() - mobSpawner.getLastRotation()) * g) * 10.0F, 0.0F, 1.0F, 0.0F
            );
            GlStateManager.translatef(0.0F, -0.2F, 0.0F);
            GlStateManager.rotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.scalef(h, h, h);
            entity.setPositionAndAngles(d, e, f, 0.0F, 0.0F);
            Minecraft.getInstance().getEntityRenderDispatcher().render(entity, 0.0, 0.0, 0.0, 0.0F, g, false);
        }
    }
}

