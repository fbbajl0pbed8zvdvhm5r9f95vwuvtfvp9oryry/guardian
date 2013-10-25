package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.MinecartEntityModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MinecartEntityRenderer extends EntityRenderer {
    private static final Identifier field_6505 = new Identifier("textures/entity/minecart.png");
    protected EntityModel field_2129 = new MinecartEntityModel();
    protected final BlockRenderer field_5952;

    public MinecartEntityRenderer() {
        this.shadowSize = 0.5F;
        this.field_5952 = new BlockRenderer();
    }

    public void render(AbstractMinecartEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        this.method_5746(var1);
        long var10 = var1.getEntityId() * 493286711L;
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
            Vec3d var27 = var26.add(-var25.x, -var25.y, -var25.z);
            if (var27.length() != 0.0) {
                var27 = var27.normalize();
                var8 = (float)(Math.atan2(var27.z, var27.x) * 180.0 / Math.PI);
                var24 = (float)(Math.atan(var27.y) * 73.0);
            }
        }

        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(180.0F - var8, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-var24, 0.0F, 0.0F, 1.0F);
        float var32 = var1.getDamageWobbleTicks() - var9;
        float var33 = var1.getDamageWobbleStrength() - var9;
        if (var33 < 0.0F) {
            var33 = 0.0F;
        }

        if (var32 > 0.0F) {
            GL11.glRotatef(MathHelper.sin(var32) * var32 * var33 / 10.0F * var1.getDamageWobbleSide(), 1.0F, 0.0F, 0.0F);
        }

        int var35 = var1.getBlockOffset();
        Block var28 = var1.method_5419();
        int var29 = var1.method_5422();
        if (var28.getBlockType() != -1) {
            GL11.glPushMatrix();
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            float var30 = 0.75F;
            GL11.glScalef(var30, var30, var30);
            GL11.glTranslatef(0.0F, var35 / 16.0F, 0.0F);
            this.method_5180(var1, var9, var28, var29);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.method_5746(var1);
        }

        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        this.field_2129.render(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }

    protected Identifier getTexture(AbstractMinecartEntity var1) {
        return field_6505;
    }

    protected void method_5180(AbstractMinecartEntity var1, float var2, Block var3, int var4) {
        float var5 = var1.getBrightnessAtEyes(var2);
        GL11.glPushMatrix();
        this.field_5952.method_1447(var3, var4, var5);
        GL11.glPopMatrix();
    }
}

