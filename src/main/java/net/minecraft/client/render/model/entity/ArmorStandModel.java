package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.ArmorStandEntity;

@Environment(EnvType.CLIENT)
public class ArmorStandModel extends ArmorStandArmorModel {
    public ModelPart rightBodyStick;
    public ModelPart leftBodyStick;
    public ModelPart shoulderStick;
    public ModelPart basePlate;

    public ArmorStandModel() {
        this(0.0F);
    }

    public ArmorStandModel(float var1) {
        super(var1, 64, 64);
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-1.0F, -7.0F, -1.0F, 2, 7, 2, var1);
        this.head.setPos(0.0F, 0.0F, 0.0F);
        this.body = new ModelPart(this, 0, 26);
        this.body.addBox(-6.0F, 0.0F, -1.5F, 12, 3, 3, var1);
        this.body.setPos(0.0F, 0.0F, 0.0F);
        this.rightArm = new ModelPart(this, 24, 0);
        this.rightArm.addBox(-2.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.rightArm.setPos(-5.0F, 2.0F, 0.0F);
        this.leftArm = new ModelPart(this, 32, 16);
        this.leftArm.flipped = true;
        this.leftArm.addBox(0.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.leftArm.setPos(5.0F, 2.0F, 0.0F);
        this.rightLeg = new ModelPart(this, 8, 0);
        this.rightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2, var1);
        this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);
        this.leftLeg = new ModelPart(this, 40, 16);
        this.leftLeg.flipped = true;
        this.leftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2, var1);
        this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
        this.rightBodyStick = new ModelPart(this, 16, 0);
        this.rightBodyStick.addBox(-3.0F, 3.0F, -1.0F, 2, 7, 2, var1);
        this.rightBodyStick.setPos(0.0F, 0.0F, 0.0F);
        this.rightBodyStick.visible = true;
        this.leftBodyStick = new ModelPart(this, 48, 16);
        this.leftBodyStick.addBox(1.0F, 3.0F, -1.0F, 2, 7, 2, var1);
        this.leftBodyStick.setPos(0.0F, 0.0F, 0.0F);
        this.shoulderStick = new ModelPart(this, 0, 48);
        this.shoulderStick.addBox(-4.0F, 10.0F, -1.0F, 8, 2, 2, var1);
        this.shoulderStick.setPos(0.0F, 0.0F, 0.0F);
        this.basePlate = new ModelPart(this, 0, 32);
        this.basePlate.addBox(-6.0F, 11.0F, -6.0F, 12, 1, 12, var1);
        this.basePlate.setPos(0.0F, 12.0F, 0.0F);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        if (var7 instanceof ArmorStandEntity) {
            ArmorStandEntity var8 = (ArmorStandEntity)var7;
            this.leftArm.visible = var8.isShowArms();
            this.rightArm.visible = var8.isShowArms();
            this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
            this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);
            this.rightBodyStick.rotationX = (float) (Math.PI / 180.0) * var8.getBodyRotation().getPitch();
            this.rightBodyStick.rotationY = (float) (Math.PI / 180.0) * var8.getBodyRotation().getYaw();
            this.rightBodyStick.rotationZ = (float) (Math.PI / 180.0) * var8.getBodyRotation().getRoll();
            this.leftBodyStick.rotationX = (float) (Math.PI / 180.0) * var8.getBodyRotation().getPitch();
            this.leftBodyStick.rotationY = (float) (Math.PI / 180.0) * var8.getBodyRotation().getYaw();
            this.leftBodyStick.rotationZ = (float) (Math.PI / 180.0) * var8.getBodyRotation().getRoll();
            this.shoulderStick.rotationX = (float) (Math.PI / 180.0) * var8.getBodyRotation().getPitch();
            this.shoulderStick.rotationY = (float) (Math.PI / 180.0) * var8.getBodyRotation().getYaw();
            this.shoulderStick.rotationZ = (float) (Math.PI / 180.0) * var8.getBodyRotation().getRoll();
            float var9 = (var8.getLeftLegRotation().getPitch() + var8.getRightLegRotation().getPitch()) / 2.0F;
            float var10 = (var8.getLeftLegRotation().getYaw() + var8.getRightLegRotation().getYaw()) / 2.0F;
            float var11 = (var8.getLeftLegRotation().getRoll() + var8.getRightLegRotation().getRoll()) / 2.0F;
            this.basePlate.rotationX = (float) (Math.PI / 180.0) * var9;
            this.basePlate.rotationY = (float) (Math.PI / 180.0) * (var10 - var7.yaw);
            this.basePlate.rotationZ = (float) (Math.PI / 180.0) * var11;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.render(var1, var2, var3, var4, var5, var6, var7);
        GlStateManager.pushMatrix();
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.rightBodyStick.render(var7);
            this.leftBodyStick.render(var7);
            this.shoulderStick.render(var7);
            this.basePlate.render(var7);
        } else {
            if (var1.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.2F, 0.0F);
            }

            this.rightBodyStick.render(var7);
            this.leftBodyStick.render(var7);
            this.shoulderStick.render(var7);
            this.basePlate.render(var7);
        }

        GlStateManager.popMatrix();
    }

    @Override
    public void translateRightArm(float var1) {
        boolean var2 = this.rightArm.visible;
        this.rightArm.visible = true;
        super.translateRightArm(var1);
        this.rightArm.visible = var2;
    }
}

