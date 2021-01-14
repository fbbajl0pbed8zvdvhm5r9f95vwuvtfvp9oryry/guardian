package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.decoration.ArmorStand;

@Environment(EnvType.CLIENT)
public class ArmorStandArmorModel extends HumanoidModel<ArmorStand> {
    public ArmorStandArmorModel(float f) {
        this(f, 64, 32);
    }

    protected ArmorStandArmorModel(float f, int i, int j) {
        super(f, 0.0F, i, j);
    }

    /**
     * Sets this entity's model rotation angles
     */
    public void setupAnim(ArmorStand entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = (float) (Math.PI / 180.0) * entity.getHeadPose().getX();
        this.head.yRot = (float) (Math.PI / 180.0) * entity.getHeadPose().getY();
        this.head.zRot = (float) (Math.PI / 180.0) * entity.getHeadPose().getZ();
        this.head.setPos(0.0F, 1.0F, 0.0F);
        this.body.xRot = (float) (Math.PI / 180.0) * entity.getBodyPose().getX();
        this.body.yRot = (float) (Math.PI / 180.0) * entity.getBodyPose().getY();
        this.body.zRot = (float) (Math.PI / 180.0) * entity.getBodyPose().getZ();
        this.leftArm.xRot = (float) (Math.PI / 180.0) * entity.getLeftArmPose().getX();
        this.leftArm.yRot = (float) (Math.PI / 180.0) * entity.getLeftArmPose().getY();
        this.leftArm.zRot = (float) (Math.PI / 180.0) * entity.getLeftArmPose().getZ();
        this.rightArm.xRot = (float) (Math.PI / 180.0) * entity.getRightArmPose().getX();
        this.rightArm.yRot = (float) (Math.PI / 180.0) * entity.getRightArmPose().getY();
        this.rightArm.zRot = (float) (Math.PI / 180.0) * entity.getRightArmPose().getZ();
        this.leftLeg.xRot = (float) (Math.PI / 180.0) * entity.getLeftLegPose().getX();
        this.leftLeg.yRot = (float) (Math.PI / 180.0) * entity.getLeftLegPose().getY();
        this.leftLeg.zRot = (float) (Math.PI / 180.0) * entity.getLeftLegPose().getZ();
        this.leftLeg.setPos(1.9F, 11.0F, 0.0F);
        this.rightLeg.xRot = (float) (Math.PI / 180.0) * entity.getRightLegPose().getX();
        this.rightLeg.yRot = (float) (Math.PI / 180.0) * entity.getRightLegPose().getY();
        this.rightLeg.zRot = (float) (Math.PI / 180.0) * entity.getRightLegPose().getZ();
        this.rightLeg.setPos(-1.9F, 11.0F, 0.0F);
        this.hat.copyFrom(this.head);
    }
}

