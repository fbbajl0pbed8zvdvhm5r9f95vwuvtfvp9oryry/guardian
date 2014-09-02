package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;

@Environment(EnvType.CLIENT)
public class ArmorStandArmorEntityModel extends BiPedModel {
    public ArmorStandArmorEntityModel() {
        this(0.0F);
    }

    public ArmorStandArmorEntityModel(float var1) {
        this(var1, 64, 32);
    }

    protected ArmorStandArmorEntityModel(float var1, int var2, int var3) {
        super(var1, 0.0F, var2, var3);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        if (var7 instanceof ArmorStandEntity) {
            ArmorStandEntity var8 = (ArmorStandEntity)var7;
            this.head.posX = (float) (Math.PI / 180.0) * var8.getHeadAngle().getPitch();
            this.head.posY = (float) (Math.PI / 180.0) * var8.getHeadAngle().getYaw();
            this.head.posZ = (float) (Math.PI / 180.0) * var8.getHeadAngle().getRoll();
            this.head.setPivot(0.0F, 1.0F, 0.0F);
            this.body.posX = (float) (Math.PI / 180.0) * var8.getBodyAngle().getPitch();
            this.body.posY = (float) (Math.PI / 180.0) * var8.getBodyAngle().getYaw();
            this.body.posZ = (float) (Math.PI / 180.0) * var8.getBodyAngle().getRoll();
            this.leftArm.posX = (float) (Math.PI / 180.0) * var8.getLeftArmAngle().getPitch();
            this.leftArm.posY = (float) (Math.PI / 180.0) * var8.getLeftArmAngle().getYaw();
            this.leftArm.posZ = (float) (Math.PI / 180.0) * var8.getLeftArmAngle().getRoll();
            this.rightArm.posX = (float) (Math.PI / 180.0) * var8.getRightArmAngle().getPitch();
            this.rightArm.posY = (float) (Math.PI / 180.0) * var8.getRightArmAngle().getYaw();
            this.rightArm.posZ = (float) (Math.PI / 180.0) * var8.getRightArmAngle().getRoll();
            this.leftLeg.posX = (float) (Math.PI / 180.0) * var8.getLeftLegAngle().getPitch();
            this.leftLeg.posY = (float) (Math.PI / 180.0) * var8.getLeftLegAngle().getYaw();
            this.leftLeg.posZ = (float) (Math.PI / 180.0) * var8.getLeftLegAngle().getRoll();
            this.leftLeg.setPivot(1.9F, 11.0F, 0.0F);
            this.rightLeg.posX = (float) (Math.PI / 180.0) * var8.getRightLegAngle().getPitch();
            this.rightLeg.posY = (float) (Math.PI / 180.0) * var8.getRightLegAngle().getYaw();
            this.rightLeg.posZ = (float) (Math.PI / 180.0) * var8.getRightLegAngle().getRoll();
            this.rightLeg.setPivot(-1.9F, 11.0F, 0.0F);
            copyModelPart(this.head, this.hat);
        }
    }
}

