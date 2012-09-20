package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class EndermanModel extends HumanoidModel {
    public boolean carryingBlock = false;
    public boolean angry = false;

    public EndermanModel() {
        super(0.0F, -14.0F, 64, 32);
        float var1 = -14.0F;
        float var2 = 0.0F;
        this.hat = new ModelPart(this, 0, 16);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, var2 - 0.5F);
        this.hat.setPos(0.0F, 0.0F + var1, 0.0F);
        this.body = new ModelPart(this, 32, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, var2);
        this.body.setPos(0.0F, 0.0F + var1, 0.0F);
        this.rightArm = new ModelPart(this, 56, 0);
        this.rightArm.addBox(-1.0F, -2.0F, -1.0F, 2, 30, 2, var2);
        this.rightArm.setPos(-3.0F, 2.0F + var1, 0.0F);
        this.leftArm = new ModelPart(this, 56, 0);
        this.leftArm.flipped = true;
        this.leftArm.addBox(-1.0F, -2.0F, -1.0F, 2, 30, 2, var2);
        this.leftArm.setPos(5.0F, 2.0F + var1, 0.0F);
        this.rightLeg = new ModelPart(this, 56, 0);
        this.rightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 30, 2, var2);
        this.rightLeg.setPos(-2.0F, 12.0F + var1, 0.0F);
        this.leftLeg = new ModelPart(this, 56, 0);
        this.leftLeg.flipped = true;
        this.leftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 30, 2, var2);
        this.leftLeg.setPos(2.0F, 12.0F + var1, 0.0F);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        this.head.visible = true;
        float var8 = -14.0F;
        this.body.rotationX = 0.0F;
        this.body.y = var8;
        this.body.z = -0.0F;
        this.rightLeg.rotationX -= 0.0F;
        this.leftLeg.rotationX -= 0.0F;
        this.rightArm.rotationX = (float)(this.rightArm.rotationX * 0.5);
        this.leftArm.rotationX = (float)(this.leftArm.rotationX * 0.5);
        this.rightLeg.rotationX = (float)(this.rightLeg.rotationX * 0.5);
        this.leftLeg.rotationX = (float)(this.leftLeg.rotationX * 0.5);
        float var9 = 0.4F;
        if (this.rightArm.rotationX > var9) {
            this.rightArm.rotationX = var9;
        }

        if (this.leftArm.rotationX > var9) {
            this.leftArm.rotationX = var9;
        }

        if (this.rightArm.rotationX < -var9) {
            this.rightArm.rotationX = -var9;
        }

        if (this.leftArm.rotationX < -var9) {
            this.leftArm.rotationX = -var9;
        }

        if (this.rightLeg.rotationX > var9) {
            this.rightLeg.rotationX = var9;
        }

        if (this.leftLeg.rotationX > var9) {
            this.leftLeg.rotationX = var9;
        }

        if (this.rightLeg.rotationX < -var9) {
            this.rightLeg.rotationX = -var9;
        }

        if (this.leftLeg.rotationX < -var9) {
            this.leftLeg.rotationX = -var9;
        }

        if (this.carryingBlock) {
            this.rightArm.rotationX = -0.5F;
            this.leftArm.rotationX = -0.5F;
            this.rightArm.rotationZ = 0.05F;
            this.leftArm.rotationZ = -0.05F;
        }

        this.rightArm.z = 0.0F;
        this.leftArm.z = 0.0F;
        this.rightLeg.z = 0.0F;
        this.leftLeg.z = 0.0F;
        this.rightLeg.y = 9.0F + var8;
        this.leftLeg.y = 9.0F + var8;
        this.head.z = -0.0F;
        this.head.y = var8 + 1.0F;
        this.hat.x = this.head.x;
        this.hat.y = this.head.y;
        this.hat.z = this.head.z;
        this.hat.rotationX = this.head.rotationX;
        this.hat.rotationY = this.head.rotationY;
        this.hat.rotationZ = this.head.rotationZ;
        if (this.angry) {
            float var10 = 1.0F;
            this.head.y -= var10 * 5.0F;
        }
    }
}

