package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.MinecartEntityModel;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MinecartEntityRenderer extends EntityRenderer {
    protected EntityModel field_2129;

    public MinecartEntityRenderer() {
        this.shadowSize = 0.5F;
        this.field_2129 = new MinecartEntityModel();
    }

    public void render(AbstractMinecartEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        long var10 = var1.id * 493286711L;
        var10 = var10 * var10 * 4392167121L + var10 * 98761L;
        float var12 = (((float)(var10 >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var13 = (((float)(var10 >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var14 = (((float)(var10 >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        GL11.glTranslatef(var12, var13, var14);
        double var15 = var1.prevTickX + (var1.x - var1.prevTickX) * var9;
        double var17 = var1.prevTickY + (var1.y - var1.prevTickY) * var9;
        double var19 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var9;
        double var21 = 0.3F;
        Vec3d var23 = var1.snapPositionToRail(var15, var17, var19);
        float var24 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var9;
        if (var23 != null) {
            Vec3d var25 = var1.snapPositionToRailWithOffset(var15, var17, var19, var21);
            Vec3d var26 = var1.snapPositionToRailWithOffset(var15, var17, var19, -var21);
            if (var25 == null) {
                var25 = var23;
            }

            if (var26 == null) {
                var26 = var23;
            }

            var2 += var23.x - var15;
            var4 += (var25.y + var26.y) / 2.0 - var17;
            var6 += var23.z - var19;
            Vec3d var27 = var26.offset(-var25.x, -var25.y, -var25.z);
            if (var27.length() != 0.0) {
                var27 = var27.normalize();
                var8 = (float)(Math.atan2(var27.z, var27.x) * 180.0 / Math.PI);
                var24 = (float)(Math.atan(var27.y) * 73.0);
            }
        }

        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(180.0F - var8, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-var24, 0.0F, 0.0F, 1.0F);
        float var29 = var1.getDamageWobbleTicks() - var9;
        float var30 = var1.method_3065() - var9;
        if (var30 < 0.0F) {
            var30 = 0.0F;
        }

        if (var29 > 0.0F) {
            GL11.glRotatef(MathHelper.sin(var29) * var29 * var30 / 10.0F * var1.getDamageWobbleSide(), 1.0F, 0.0F, 0.0F);
        }

        if (var1.field_3897 != 0) {
            this.method_1529("/terrain.png");
            float var32 = 0.75F;
            GL11.glScalef(var32, var32, var32);
            if (var1.field_3897 == 1) {
                GL11.glTranslatef(0.0F, 0.5F, 0.0F);
                new BlockRenderer().method_1447(Block.field_407, 0, var1.getBrightnessAtEyes(var9));
                GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.5F, 0.0F, -0.5F);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            } else if (var1.field_3897 == 2) {
                GL11.glTranslatef(0.0F, 0.3125F, 0.0F);
                new BlockRenderer().method_1447(Block.FURNACE, 0, var1.getBrightnessAtEyes(var9));
                GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.0F, -0.3125F, 0.0F);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }

            GL11.glScalef(1.0F / var32, 1.0F / var32, 1.0F / var32);
        }

        this.method_1529("/item/cart.png");
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        this.field_2129.render(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }
}

