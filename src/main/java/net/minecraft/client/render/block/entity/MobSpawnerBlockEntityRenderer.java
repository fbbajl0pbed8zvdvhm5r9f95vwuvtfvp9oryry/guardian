package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MobSpawnerBlockEntityRenderer extends BlockEntityRenderer {
    @Override
    public void setDispatcher(BlockEntityRenderDispatcher var1) {
        super.setDispatcher(var1);
    }

    public void render(MobSpawnerBlockEntity var1, double var2, double var4, double var6, float var8) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2 + 0.5F, (float)var4, (float)var6 + 0.5F);
        Entity var9 = var1.method_530();
        if (var9 != null) {
            var9.setWorld(var1.getEntityWorld());
            float var10 = 0.4375F;
            GL11.glTranslatef(0.0F, 0.4F, 0.0F);
            GL11.glRotatef((float)(var1.field_551 + (var1.field_550 - var1.field_551) * var8) * 10.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-30.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.4F, 0.0F);
            GL11.glScalef(var10, var10, var10);
            var9.refreshPositionAndAngles(var2, var4, var6, 0.0F, 0.0F);
            EntityRenderDispatcher.INSTANCE.render(var9, 0.0, 0.0, 0.0, 0.0F, var8);
        }

        GL11.glPopMatrix();
    }
}

