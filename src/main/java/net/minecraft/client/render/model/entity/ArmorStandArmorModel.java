package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.ArmorStandEntity;

@Environment(EnvType.CLIENT)
public class ArmorStandArmorModel extends HumanoidModel {
    public ArmorStandArmorModel() {
        this(0.0F);
    }

    public ArmorStandArmorModel(float var1) {
        this(var1, 64, 32);
    }

    protected ArmorStandArmorModel(float var1, int var2, int var3) {
        super(var1, 0.0F, var2, var3);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        if (var7 instanceof ArmorStandEntity) {
            ArmorStandEntity var8 = (ArmorStandEntity)var7;
            this.head.rotationX = (float) (Math.PI / 180.0) * var8.getHeadRotation().getPitch();
            this.head.rotationY = (float) (Math.PI / 180.0) * var8.getHeadRotation().getYaw();
            this.head.rotationZ = (float) (Math.PI / 180.0) * var8.getHeadRotation().getRoll();
            this.head.setPos(0.0F, 1.0F, 0.0F);
            this.body.rotationX = (float) (Math.PI / 180.0) * var8.getBodyRotation().getPitch();
            this.body.rotationY = (float) (Math.PI / 180.0) * var8.getBodyRotation().getYaw();
            this.body.rotationZ = (float) (Math.PI / 180.0) * var8.getBodyRotation().getRoll();
            this.leftArm.rotationX = (float) (Math.PI / 180.0) * var8.getLeftArmRotation().getPitch();
            this.leftArm.rotationY = (float) (Math.PI / 180.0) * var8.getLeftArmRotation().getYaw();
            this.leftArm.rotationZ = (float) (Math.PI / 180.0) * var8.getLeftArmRotation().getRoll();
            this.rightArm.rotationX = (float) (Math.PI / 180.0) * var8.getRightArmRotation().getPitch();
            this.rightArm.rotationY = (float) (Math.PI / 180.0) * var8.getRightArmRotation().getYaw();
            this.rightArm.rotationZ = (float) (Math.PI / 180.0) * var8.getRightArmRotation().getRoll();
            this.leftLeg.rotationX = (float) (Math.PI / 180.0) * var8.getLeftLegRotation().getPitch();
            this.leftLeg.rotationY = (float) (Math.PI / 180.0) * var8.getLeftLegRotation().getYaw();
            this.leftLeg.rotationZ = (float) (Math.PI / 180.0) * var8.getLeftLegRotation().getRoll();
            this.leftLeg.setPos(1.9F, 11.0F, 0.0F);
            this.rightLeg.rotationX = (float) (Math.PI / 180.0) * var8.getRightLegRotation().getPitch();
            this.rightLeg.rotationY = (float) (Math.PI / 180.0) * var8.getRightLegRotation().getYaw();
            this.rightLeg.rotationZ = (float) (Math.PI / 180.0) * var8.getRightLegRotation().getRoll();
            this.rightLeg.setPos(-1.9F, 11.0F, 0.0F);
            copyRotation(this.head, this.hat);
        }
    }
}

