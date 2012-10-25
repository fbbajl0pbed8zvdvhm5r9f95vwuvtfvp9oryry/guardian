package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BiPedModel extends EntityModel {
    public ModelPart head;
    public ModelPart hat;
    public ModelPart body;
    public ModelPart field_1476;
    public ModelPart field_1477;
    public ModelPart field_1478;
    public ModelPart field_1479;
    public ModelPart field_1480;
    public ModelPart field_1481;
    public int leftArmPose = 0;
    public int rightArmPose = 0;
    public boolean sneaking = false;
    public boolean aiming = false;

    public BiPedModel() {
        this(0.0F);
    }

    public BiPedModel(float var1) {
        this(var1, 0.0F, 64, 32);
    }

    public BiPedModel(float var1, float var2, int var3, int var4) {
        this.textureWidth = var3;
        this.textureHeight = var4;
        this.field_1481 = new ModelPart(this, 0, 0);
        this.field_1481.addCuboid(-5.0F, 0.0F, -1.0F, 10, 16, 1, var1);
        this.field_1480 = new ModelPart(this, 24, 0);
        this.field_1480.addCuboid(-3.0F, -6.0F, -1.0F, 6, 6, 1, var1);
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1);
        this.head.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 + 0.5F);
        this.hat.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addCuboid(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.body.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.field_1476 = new ModelPart(this, 40, 16);
        this.field_1476.addCuboid(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.field_1476.setPivot(-5.0F, 2.0F + var2, 0.0F);
        this.field_1477 = new ModelPart(this, 40, 16);
        this.field_1477.mirror = true;
        this.field_1477.addCuboid(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.field_1477.setPivot(5.0F, 2.0F + var2, 0.0F);
        this.field_1478 = new ModelPart(this, 0, 16);
        this.field_1478.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.field_1478.setPivot(-1.9F, 12.0F + var2, 0.0F);
        this.field_1479 = new ModelPart(this, 0, 16);
        this.field_1479.mirror = true;
        this.field_1479.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.field_1479.setPivot(1.9F, 12.0F + var2, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        if (this.child) {
            float var8 = 2.0F;
            GL11.glPushMatrix();
            GL11.glScalef(1.5F / var8, 1.5F / var8, 1.5F / var8);
            GL11.glTranslatef(0.0F, 16.0F * var7, 0.0F);
            this.head.render(var7);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GL11.glTranslatef(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.field_1476.render(var7);
            this.field_1477.render(var7);
            this.field_1478.render(var7);
            this.field_1479.render(var7);
            this.hat.render(var7);
            GL11.glPopMatrix();
        } else {
            this.head.render(var7);
            this.body.render(var7);
            this.field_1476.render(var7);
            this.field_1477.render(var7);
            this.field_1478.render(var7);
            this.field_1479.render(var7);
            this.hat.render(var7);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.posY = var4 / (180.0F / (float)Math.PI);
        this.head.posX = var5 / (180.0F / (float)Math.PI);
        this.hat.posY = this.head.posY;
        this.hat.posX = this.head.posX;
        this.field_1476.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 2.0F * var2 * 0.5F;
        this.field_1477.posX = MathHelper.cos(var1 * 0.6662F) * 2.0F * var2 * 0.5F;
        this.field_1476.posZ = 0.0F;
        this.field_1477.posZ = 0.0F;
        this.field_1478.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.field_1479.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.field_1478.posY = 0.0F;
        this.field_1479.posY = 0.0F;
        if (this.riding) {
            this.field_1476.posX += (float) (-Math.PI / 5);
            this.field_1477.posX += (float) (-Math.PI / 5);
            this.field_1478.posX = (float) (-Math.PI * 2.0 / 5.0);
            this.field_1479.posX = (float) (-Math.PI * 2.0 / 5.0);
            this.field_1478.posY = (float) (Math.PI / 10);
            this.field_1479.posY = (float) (-Math.PI / 10);
        }

        if (this.leftArmPose != 0) {
            this.field_1477.posX = this.field_1477.posX * 0.5F - (float) (Math.PI / 10) * this.leftArmPose;
        }

        if (this.rightArmPose != 0) {
            this.field_1476.posX = this.field_1476.posX * 0.5F - (float) (Math.PI / 10) * this.rightArmPose;
        }

        this.field_1476.posY = 0.0F;
        this.field_1477.posY = 0.0F;
        if (this.handSwingProgress > -9990.0F) {
            float var8 = this.handSwingProgress;
            this.body.posY = MathHelper.sin(MathHelper.sqrt(var8) * (float) Math.PI * 2.0F) * 0.2F;
            this.field_1476.pivotZ = MathHelper.sin(this.body.posY) * 5.0F;
            this.field_1476.pivotX = -MathHelper.cos(this.body.posY) * 5.0F;
            this.field_1477.pivotZ = -MathHelper.sin(this.body.posY) * 5.0F;
            this.field_1477.pivotX = MathHelper.cos(this.body.posY) * 5.0F;
            this.field_1476.posY = this.field_1476.posY + this.body.posY;
            this.field_1477.posY = this.field_1477.posY + this.body.posY;
            this.field_1477.posX = this.field_1477.posX + this.body.posY;
            var8 = 1.0F - this.handSwingProgress;
            var8 *= var8;
            var8 *= var8;
            var8 = 1.0F - var8;
            float var9 = MathHelper.sin(var8 * (float) Math.PI);
            float var10 = MathHelper.sin(this.handSwingProgress * (float) Math.PI) * -(this.head.posX - 0.7F) * 0.75F;
            this.field_1476.posX = (float)(this.field_1476.posX - (var9 * 1.2 + var10));
            this.field_1476.posY = this.field_1476.posY + this.body.posY * 2.0F;
            this.field_1476.posZ = MathHelper.sin(this.handSwingProgress * (float) Math.PI) * -0.4F;
        }

        if (this.sneaking) {
            this.body.posX = 0.5F;
            this.field_1476.posX += 0.4F;
            this.field_1477.posX += 0.4F;
            this.field_1478.pivotZ = 4.0F;
            this.field_1479.pivotZ = 4.0F;
            this.field_1478.pivotY = 9.0F;
            this.field_1479.pivotY = 9.0F;
            this.head.pivotY = 1.0F;
            this.hat.pivotY = 1.0F;
        } else {
            this.body.posX = 0.0F;
            this.field_1478.pivotZ = 0.1F;
            this.field_1479.pivotZ = 0.1F;
            this.field_1478.pivotY = 12.0F;
            this.field_1479.pivotY = 12.0F;
            this.head.pivotY = 0.0F;
            this.hat.pivotY = 0.0F;
        }

        this.field_1476.posZ = this.field_1476.posZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.field_1477.posZ = this.field_1477.posZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.field_1476.posX = this.field_1476.posX + MathHelper.sin(var3 * 0.067F) * 0.05F;
        this.field_1477.posX = this.field_1477.posX - MathHelper.sin(var3 * 0.067F) * 0.05F;
        if (this.aiming) {
            float var15 = 0.0F;
            float var16 = 0.0F;
            this.field_1476.posZ = 0.0F;
            this.field_1477.posZ = 0.0F;
            this.field_1476.posY = -(0.1F - var15 * 0.6F) + this.head.posY;
            this.field_1477.posY = 0.1F - var15 * 0.6F + this.head.posY + 0.4F;
            this.field_1476.posX = (float) (-Math.PI / 2) + this.head.posX;
            this.field_1477.posX = (float) (-Math.PI / 2) + this.head.posX;
            this.field_1476.posX -= var15 * 1.2F - var16 * 0.4F;
            this.field_1477.posX -= var15 * 1.2F - var16 * 0.4F;
            this.field_1476.posZ = this.field_1476.posZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
            this.field_1477.posZ = this.field_1477.posZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
            this.field_1476.posX = this.field_1476.posX + MathHelper.sin(var3 * 0.067F) * 0.05F;
            this.field_1477.posX = this.field_1477.posX - MathHelper.sin(var3 * 0.067F) * 0.05F;
        }
    }

    public void method_1170(float var1) {
        this.field_1480.posY = this.head.posY;
        this.field_1480.posX = this.head.posX;
        this.field_1480.pivotX = 0.0F;
        this.field_1480.pivotY = 0.0F;
        this.field_1480.render(var1);
    }

    public void method_1171(float var1) {
        this.field_1481.render(var1);
    }
}

