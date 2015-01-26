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

    public ArmorStandArmorModel(float f) {
        this(f, 64, 32);
    }

    protected ArmorStandArmorModel(float f, int i, int j) {
        super(f, 0.0F, i, j);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        if (entity instanceof ArmorStandEntity) {
            ArmorStandEntity armorStandEntity = (ArmorStandEntity)entity;
            this.head.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getHeadRotation().getPitch();
            this.head.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getHeadRotation().getYaw();
            this.head.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getHeadRotation().getRoll();
            this.head.setPos(0.0F, 1.0F, 0.0F);
            this.body.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getPitch();
            this.body.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getYaw();
            this.body.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getRoll();
            this.leftArm.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getLeftArmRotation().getPitch();
            this.leftArm.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getLeftArmRotation().getYaw();
            this.leftArm.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getLeftArmRotation().getRoll();
            this.rightArm.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getRightArmRotation().getPitch();
            this.rightArm.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getRightArmRotation().getYaw();
            this.rightArm.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getRightArmRotation().getRoll();
            this.leftLeg.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getLeftLegRotation().getPitch();
            this.leftLeg.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getLeftLegRotation().getYaw();
            this.leftLeg.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getLeftLegRotation().getRoll();
            this.leftLeg.setPos(1.9F, 11.0F, 0.0F);
            this.rightLeg.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getRightLegRotation().getPitch();
            this.rightLeg.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getRightLegRotation().getYaw();
            this.rightLeg.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getRightLegRotation().getRoll();
            this.rightLeg.setPos(-1.9F, 11.0F, 0.0F);
            copyRotation(this.head, this.hat);
        }
    }
}

