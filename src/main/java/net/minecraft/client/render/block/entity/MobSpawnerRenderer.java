package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MobSpawnerRenderer extends BlockEntityRenderer<MobSpawnerBlockEntity> {
    public void render(MobSpawnerBlockEntity var1, double var2, double var4, double var6, float var8) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2 + 0.5F, (float)var4, (float)var6 + 0.5F);
        renderDisplayEntity(var1.getSpawner(), var2, var4, var6, var8);
        GL11.glPopMatrix();
    }

    public static void renderDisplayEntity(MobSpawner var0, double var1, double var3, double var5, float var7) {
        Entity var8 = var0.getDisplayEntity();
        if (var8 != null) {
            var8.setWorld(var0.getWorld());
            float var9 = 0.4375F;
            GL11.glTranslatef(0.0F, 0.4F, 0.0F);
            GL11.glRotatef((float)(var0.lastRotation + (var0.rotation - var0.lastRotation) * var7) * 10.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.4F, 0.0F);
            GL11.glScalef(var9, var9, var9);
            var8.setPositionAndAngles(var1, var3, var5, 0.0F, 0.0F);
            EntityRenderDispatcher.INSTANCE.render(var8, 0.0, 0.0, 0.0, 0.0F, var7);
        }
    }
}

