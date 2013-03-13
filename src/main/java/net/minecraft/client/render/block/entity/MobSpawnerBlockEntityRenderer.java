package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.SpawnerBlockEntityBehavior;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MobSpawnerBlockEntityRenderer extends BlockEntityRenderer {
    public void render(MobSpawnerBlockEntity var1, double var2, double var4, double var6, float var8) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2 + 0.5F, (float)var4, (float)var6 + 0.5F);
        renderEntity(var1.getLogic(), var2, var4, var6, var8);
        GL11.glPopMatrix();
    }

    public static void renderEntity(SpawnerBlockEntityBehavior var0, double var1, double var3, double var5, float var7) {
        Entity var8 = var0.method_5483();
        if (var8 != null) {
            var8.setWorld(var0.getWorld());
            float var9 = 0.4375F;
            GL11.glTranslatef(0.0F, 0.4F, 0.0F);
            GL11.glRotatef((float)(var0.mobAngle + (var0.mobAngleNext - var0.mobAngle) * var7) * 10.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.4F, 0.0F);
            GL11.glScalef(var9, var9, var9);
            var8.refreshPositionAndAngles(var1, var3, var5, 0.0F, 0.0F);
            EntityRenderDispatcher.INSTANCE.render(var8, 0.0, 0.0, 0.0, 0.0F, var7);
        }
    }
}

