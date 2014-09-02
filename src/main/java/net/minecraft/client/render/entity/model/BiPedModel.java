package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BiPedModel extends EntityModel {
    public ModelPart head;
    public ModelPart hat;
    public ModelPart body;
    public ModelPart rightArm;
    public ModelPart leftArm;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public int leftArmPose;
    public int rightArmPose;
    public boolean sneaking;
    public boolean aiming;

    public BiPedModel() {
        this(0.0F);
    }

    public BiPedModel(float var1) {
        this(var1, 0.0F, 64, 32);
    }

    public BiPedModel(float var1, float var2, int var3, int var4) {
        this.textureWidth = var3;
        this.textureHeight = var4;
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1);
        this.head.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 + 0.5F);
        this.hat.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addCuboid(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.body.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.rightArm = new ModelPart(this, 40, 16);
        this.rightArm.addCuboid(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.rightArm.setPivot(-5.0F, 2.0F + var2, 0.0F);
        this.leftArm = new ModelPart(this, 40, 16);
        this.leftArm.mirror = true;
        this.leftArm.addCuboid(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.leftArm.setPivot(5.0F, 2.0F + var2, 0.0F);
        this.rightLeg = new ModelPart(this, 0, 16);
        this.rightLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.rightLeg.setPivot(-1.9F, 12.0F + var2, 0.0F);
        this.leftLeg = new ModelPart(this, 0, 16);
        this.leftLeg.mirror = true;
        this.leftLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.leftLeg.setPivot(1.9F, 12.0F + var2, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        GlStateManager.pushMatrix();
        if (this.child) {
            float var8 = 2.0F;
            GlStateManager.scale(1.5F / var8, 1.5F / var8, 1.5F / var8);
            GlStateManager.translate(0.0F, 16.0F * var7, 0.0F);
            this.head.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.rightArm.render(var7);
            this.leftArm.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.hat.render(var7);
        } else {
            if (var1.isSneaking()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }

            this.head.render(var7);
            this.body.render(var7);
            this.rightArm.render(var7);
            this.leftArm.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.hat.render(var7);
        }

        GlStateManager.popMatrix();
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.posY = var4 / (180.0F / (float)Math.PI);
        this.head.posX = var5 / (180.0F / (float)Math.PI);
        this.rightArm.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 2.0F * var2 * 0.5F;
        this.leftArm.posX = MathHelper.cos(var1 * 0.6662F) * 2.0F * var2 * 0.5F;
        this.rightArm.posZ = 0.0F;
        this.leftArm.posZ = 0.0F;
        this.rightLeg.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.leftLeg.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.rightLeg.posY = 0.0F;
        this.leftLeg.posY = 0.0F;
        if (this.riding) {
            this.rightArm.posX += (float) (-Math.PI / 5);
            this.leftArm.posX += (float) (-Math.PI / 5);
            this.rightLeg.posX = (float) (-Math.PI * 2.0 / 5.0);
            this.leftLeg.posX = (float) (-Math.PI * 2.0 / 5.0);
            this.rightLeg.posY = (float) (Math.PI / 10);
            this.leftLeg.posY = (float) (-Math.PI / 10);
        }

        if (this.leftArmPose != 0) {
            this.leftArm.posX = this.leftArm.posX * 0.5F - (float) (Math.PI / 10) * this.leftArmPose;
        }

        this.rightArm.posY = 0.0F;
        this.rightArm.posZ = 0.0F;
        switch (this.rightArmPose) {
            case 0:
            case 2:
            default:
                break;
            case 1:
                this.rightArm.posX = this.rightArm.posX * 0.5F - (float) (Math.PI / 10) * this.rightArmPose;
                break;
            case 3:
                this.rightArm.posX = this.rightArm.posX * 0.5F - (float) (Math.PI / 10) * this.rightArmPose;
                this.rightArm.posY = (float) (-Math.PI / 6);
        }

        this.leftArm.posY = 0.0F;
        if (this.handSwingProgress > -9990.0F) {
            float var8 = this.handSwingProgress;
            this.body.posY = MathHelper.sin(MathHelper.sqrt(var8) * (float) Math.PI * 2.0F) * 0.2F;
            this.rightArm.pivotZ = MathHelper.sin(this.body.posY) * 5.0F;
            this.rightArm.pivotX = -MathHelper.cos(this.body.posY) * 5.0F;
            this.leftArm.pivotZ = -MathHelper.sin(this.body.posY) * 5.0F;
            this.leftArm.pivotX = MathHelper.cos(this.body.posY) * 5.0F;
            this.rightArm.posY = this.rightArm.posY + this.body.posY;
            this.leftArm.posY = this.leftArm.posY + this.body.posY;
            this.leftArm.posX = this.leftArm.posX + this.body.posY;
            var8 = 1.0F - this.handSwingProgress;
            var8 *= var8;
            var8 *= var8;
            var8 = 1.0F - var8;
            float var9 = MathHelper.sin(var8 * (float) Math.PI);
            float var10 = MathHelper.sin(this.handSwingProgress * (float) Math.PI) * -(this.head.posX - 0.7F) * 0.75F;
            this.rightArm.posX = (float)(this.rightArm.posX - (var9 * 1.2 + var10));
            this.rightArm.posY = this.rightArm.posY + this.body.posY * 2.0F;
            this.rightArm.posZ = this.rightArm.posZ + MathHelper.sin(this.handSwingProgress * (float) Math.PI) * -0.4F;
        }

        if (this.sneaking) {
            this.body.posX = 0.5F;
            this.rightArm.posX += 0.4F;
            this.leftArm.posX += 0.4F;
            this.rightLeg.pivotZ = 4.0F;
            this.leftLeg.pivotZ = 4.0F;
            this.rightLeg.pivotY = 9.0F;
            this.leftLeg.pivotY = 9.0F;
            this.head.pivotY = 1.0F;
        } else {
            this.body.posX = 0.0F;
            this.rightLeg.pivotZ = 0.1F;
            this.leftLeg.pivotZ = 0.1F;
            this.rightLeg.pivotY = 12.0F;
            this.leftLeg.pivotY = 12.0F;
            this.head.pivotY = 0.0F;
        }

        this.rightArm.posZ = this.rightArm.posZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.leftArm.posZ = this.leftArm.posZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.rightArm.posX = this.rightArm.posX + MathHelper.sin(var3 * 0.067F) * 0.05F;
        this.leftArm.posX = this.leftArm.posX - MathHelper.sin(var3 * 0.067F) * 0.05F;
        if (this.aiming) {
            float var15 = 0.0F;
            float var16 = 0.0F;
            this.rightArm.posZ = 0.0F;
            this.leftArm.posZ = 0.0F;
            this.rightArm.posY = -(0.1F - var15 * 0.6F) + this.head.posY;
            this.leftArm.posY = 0.1F - var15 * 0.6F + this.head.posY + 0.4F;
            this.rightArm.posX = (float) (-Math.PI / 2) + this.head.posX;
            this.leftArm.posX = (float) (-Math.PI / 2) + this.head.posX;
            this.rightArm.posX -= var15 * 1.2F - var16 * 0.4F;
            this.leftArm.posX -= var15 * 1.2F - var16 * 0.4F;
            this.rightArm.posZ = this.rightArm.posZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
            this.leftArm.posZ = this.leftArm.posZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
            this.rightArm.posX = this.rightArm.posX + MathHelper.sin(var3 * 0.067F) * 0.05F;
            this.leftArm.posX = this.leftArm.posX - MathHelper.sin(var3 * 0.067F) * 0.05F;
        }

        copyModelPart(this.head, this.hat);
    }

    @Override
    public void copy(EntityModel var1) {
        super.copy(var1);
        if (var1 instanceof BiPedModel) {
            BiPedModel var2 = (BiPedModel)var1;
            this.leftArmPose = var2.leftArmPose;
            this.rightArmPose = var2.rightArmPose;
            this.sneaking = var2.sneaking;
            this.aiming = var2.aiming;
        }
    }

    public void setVisible(boolean var1) {
        this.head.visible = var1;
        this.hat.visible = var1;
        this.body.visible = var1;
        this.rightArm.visible = var1;
        this.leftArm.visible = var1;
        this.rightLeg.visible = var1;
        this.leftLeg.visible = var1;
    }

    public void setArmAngle(float var1) {
        this.rightArm.preRender(var1);
    }
}

