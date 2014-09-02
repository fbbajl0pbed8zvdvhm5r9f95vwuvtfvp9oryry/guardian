package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class EndermanEntityModel extends BiPedModel {
    public boolean carryingBlock;
    public boolean angry;

    public EndermanEntityModel(float var1) {
        super(0.0F, -14.0F, 64, 32);
        float var2 = -14.0F;
        this.hat = new ModelPart(this, 0, 16);
        this.hat.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 - 0.5F);
        this.hat.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.body = new ModelPart(this, 32, 16);
        this.body.addCuboid(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.body.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.rightArm = new ModelPart(this, 56, 0);
        this.rightArm.addCuboid(-1.0F, -2.0F, -1.0F, 2, 30, 2, var1);
        this.rightArm.setPivot(-3.0F, 2.0F + var2, 0.0F);
        this.leftArm = new ModelPart(this, 56, 0);
        this.leftArm.mirror = true;
        this.leftArm.addCuboid(-1.0F, -2.0F, -1.0F, 2, 30, 2, var1);
        this.leftArm.setPivot(5.0F, 2.0F + var2, 0.0F);
        this.rightLeg = new ModelPart(this, 56, 0);
        this.rightLeg.addCuboid(-1.0F, 0.0F, -1.0F, 2, 30, 2, var1);
        this.rightLeg.setPivot(-2.0F, 12.0F + var2, 0.0F);
        this.leftLeg = new ModelPart(this, 56, 0);
        this.leftLeg.mirror = true;
        this.leftLeg.addCuboid(-1.0F, 0.0F, -1.0F, 2, 30, 2, var1);
        this.leftLeg.setPivot(2.0F, 12.0F + var2, 0.0F);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.head.visible = true;
        float var8 = -14.0F;
        this.body.posX = 0.0F;
        this.body.pivotY = var8;
        this.body.pivotZ = -0.0F;
        this.rightLeg.posX -= 0.0F;
        this.leftLeg.posX -= 0.0F;
        this.rightArm.posX = (float)(this.rightArm.posX * 0.5);
        this.leftArm.posX = (float)(this.leftArm.posX * 0.5);
        this.rightLeg.posX = (float)(this.rightLeg.posX * 0.5);
        this.leftLeg.posX = (float)(this.leftLeg.posX * 0.5);
        float var9 = 0.4F;
        if (this.rightArm.posX > var9) {
            this.rightArm.posX = var9;
        }

        if (this.leftArm.posX > var9) {
            this.leftArm.posX = var9;
        }

        if (this.rightArm.posX < -var9) {
            this.rightArm.posX = -var9;
        }

        if (this.leftArm.posX < -var9) {
            this.leftArm.posX = -var9;
        }

        if (this.rightLeg.posX > var9) {
            this.rightLeg.posX = var9;
        }

        if (this.leftLeg.posX > var9) {
            this.leftLeg.posX = var9;
        }

        if (this.rightLeg.posX < -var9) {
            this.rightLeg.posX = -var9;
        }

        if (this.leftLeg.posX < -var9) {
            this.leftLeg.posX = -var9;
        }

        if (this.carryingBlock) {
            this.rightArm.posX = -0.5F;
            this.leftArm.posX = -0.5F;
            this.rightArm.posZ = 0.05F;
            this.leftArm.posZ = -0.05F;
        }

        this.rightArm.pivotZ = 0.0F;
        this.leftArm.pivotZ = 0.0F;
        this.rightLeg.pivotZ = 0.0F;
        this.leftLeg.pivotZ = 0.0F;
        this.rightLeg.pivotY = 9.0F + var8;
        this.leftLeg.pivotY = 9.0F + var8;
        this.head.pivotZ = -0.0F;
        this.head.pivotY = var8 + 1.0F;
        this.hat.pivotX = this.head.pivotX;
        this.hat.pivotY = this.head.pivotY;
        this.hat.pivotZ = this.head.pivotZ;
        this.hat.posX = this.head.posX;
        this.hat.posY = this.head.posY;
        this.hat.posZ = this.head.posZ;
        if (this.angry) {
            float var10 = 1.0F;
            this.head.pivotY -= var10 * 5.0F;
        }
    }
}

