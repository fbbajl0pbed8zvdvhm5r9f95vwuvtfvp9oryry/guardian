package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class HumanoidModel extends Model {
    public ModelPart head;
    public ModelPart hat;
    public ModelPart body;
    public ModelPart rightArm;
    public ModelPart leftArm;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public int itemInLeftHand;
    public int itemInRightHand;
    public boolean sneaking;
    public boolean aimingBow;

    public HumanoidModel() {
        this(0.0F);
    }

    public HumanoidModel(float var1) {
        this(var1, 0.0F, 64, 32);
    }

    public HumanoidModel(float var1, float var2, int var3, int var4) {
        this.textureWidth = var3;
        this.textureHeight = var4;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1);
        this.head.setPos(0.0F, 0.0F + var2, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 + 0.5F);
        this.hat.setPos(0.0F, 0.0F + var2, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.body.setPos(0.0F, 0.0F + var2, 0.0F);
        this.rightArm = new ModelPart(this, 40, 16);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.rightArm.setPos(-5.0F, 2.0F + var2, 0.0F);
        this.leftArm = new ModelPart(this, 40, 16);
        this.leftArm.flipped = true;
        this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.leftArm.setPos(5.0F, 2.0F + var2, 0.0F);
        this.rightLeg = new ModelPart(this, 0, 16);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.rightLeg.setPos(-1.9F, 12.0F + var2, 0.0F);
        this.leftLeg = new ModelPart(this, 0, 16);
        this.leftLeg.flipped = true;
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.leftLeg.setPos(1.9F, 12.0F + var2, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        GlStateManager.pushMatrix();
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.scalef(1.5F / var8, 1.5F / var8, 1.5F / var8);
            GlStateManager.translatef(0.0F, 16.0F * var7, 0.0F);
            this.head.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.rightArm.render(var7);
            this.leftArm.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.hat.render(var7);
        } else {
            if (var1.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.2F, 0.0F);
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
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.rightArm.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 2.0F * var2 * 0.5F;
        this.leftArm.rotationX = MathHelper.cos(var1 * 0.6662F) * 2.0F * var2 * 0.5F;
        this.rightArm.rotationZ = 0.0F;
        this.leftArm.rotationZ = 0.0F;
        this.rightLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.leftLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
        if (this.riding) {
            this.rightArm.rotationX += (float) (-Math.PI / 5);
            this.leftArm.rotationX += (float) (-Math.PI / 5);
            this.rightLeg.rotationX = (float) (-Math.PI * 2.0 / 5.0);
            this.leftLeg.rotationX = (float) (-Math.PI * 2.0 / 5.0);
            this.rightLeg.rotationY = (float) (Math.PI / 10);
            this.leftLeg.rotationY = (float) (-Math.PI / 10);
        }

        if (this.itemInLeftHand != 0) {
            this.leftArm.rotationX = this.leftArm.rotationX * 0.5F - (float) (Math.PI / 10) * this.itemInLeftHand;
        }

        this.rightArm.rotationY = 0.0F;
        this.rightArm.rotationZ = 0.0F;
        switch (this.itemInRightHand) {
            case 0:
            case 2:
            default:
                break;
            case 1:
                this.rightArm.rotationX = this.rightArm.rotationX * 0.5F - (float) (Math.PI / 10) * this.itemInRightHand;
                break;
            case 3:
                this.rightArm.rotationX = this.rightArm.rotationX * 0.5F - (float) (Math.PI / 10) * this.itemInRightHand;
                this.rightArm.rotationY = (float) (-Math.PI / 6);
        }

        this.leftArm.rotationY = 0.0F;
        if (this.attackAnimationProgress > -9990.0F) {
            float var8 = this.attackAnimationProgress;
            this.body.rotationY = MathHelper.sin(MathHelper.sqrt(var8) * (float) Math.PI * 2.0F) * 0.2F;
            this.rightArm.z = MathHelper.sin(this.body.rotationY) * 5.0F;
            this.rightArm.x = -MathHelper.cos(this.body.rotationY) * 5.0F;
            this.leftArm.z = -MathHelper.sin(this.body.rotationY) * 5.0F;
            this.leftArm.x = MathHelper.cos(this.body.rotationY) * 5.0F;
            this.rightArm.rotationY = this.rightArm.rotationY + this.body.rotationY;
            this.leftArm.rotationY = this.leftArm.rotationY + this.body.rotationY;
            this.leftArm.rotationX = this.leftArm.rotationX + this.body.rotationY;
            var8 = 1.0F - this.attackAnimationProgress;
            var8 *= var8;
            var8 *= var8;
            var8 = 1.0F - var8;
            float var9 = MathHelper.sin(var8 * (float) Math.PI);
            float var10 = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI) * -(this.head.rotationX - 0.7F) * 0.75F;
            this.rightArm.rotationX = (float)(this.rightArm.rotationX - (var9 * 1.2 + var10));
            this.rightArm.rotationY = this.rightArm.rotationY + this.body.rotationY * 2.0F;
            this.rightArm.rotationZ = this.rightArm.rotationZ + MathHelper.sin(this.attackAnimationProgress * (float) Math.PI) * -0.4F;
        }

        if (this.sneaking) {
            this.body.rotationX = 0.5F;
            this.rightArm.rotationX += 0.4F;
            this.leftArm.rotationX += 0.4F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 9.0F;
            this.leftLeg.y = 9.0F;
            this.head.y = 1.0F;
        } else {
            this.body.rotationX = 0.0F;
            this.rightLeg.z = 0.1F;
            this.leftLeg.z = 0.1F;
            this.rightLeg.y = 12.0F;
            this.leftLeg.y = 12.0F;
            this.head.y = 0.0F;
        }

        this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(var3 * 0.067F) * 0.05F;
        this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(var3 * 0.067F) * 0.05F;
        if (this.aimingBow) {
            float var15 = 0.0F;
            float var16 = 0.0F;
            this.rightArm.rotationZ = 0.0F;
            this.leftArm.rotationZ = 0.0F;
            this.rightArm.rotationY = -(0.1F - var15 * 0.6F) + this.head.rotationY;
            this.leftArm.rotationY = 0.1F - var15 * 0.6F + this.head.rotationY + 0.4F;
            this.rightArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
            this.leftArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
            this.rightArm.rotationX -= var15 * 1.2F - var16 * 0.4F;
            this.leftArm.rotationX -= var15 * 1.2F - var16 * 0.4F;
            this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
            this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
            this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(var3 * 0.067F) * 0.05F;
            this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(var3 * 0.067F) * 0.05F;
        }

        copyRotation(this.head, this.hat);
    }

    @Override
    public void copyPropertiesFrom(Model var1) {
        super.copyPropertiesFrom(var1);
        if (var1 instanceof HumanoidModel) {
            HumanoidModel var2 = (HumanoidModel)var1;
            this.itemInLeftHand = var2.itemInLeftHand;
            this.itemInRightHand = var2.itemInRightHand;
            this.sneaking = var2.sneaking;
            this.aimingBow = var2.aimingBow;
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

    public void translateRightArm(float var1) {
        this.rightArm.transform(var1);
    }
}

