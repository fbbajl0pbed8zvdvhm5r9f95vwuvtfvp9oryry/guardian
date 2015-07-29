package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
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

    public ArmorStandModel(float f) {
        super(f, 64, 64);
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-1.0F, -7.0F, -1.0F, 2, 7, 2, f);
        this.head.setPos(0.0F, 0.0F, 0.0F);
        this.body = new ModelPart(this, 0, 26);
        this.body.addBox(-6.0F, 0.0F, -1.5F, 12, 3, 3, f);
        this.body.setPos(0.0F, 0.0F, 0.0F);
        this.rightArm = new ModelPart(this, 24, 0);
        this.rightArm.addBox(-2.0F, -2.0F, -1.0F, 2, 12, 2, f);
        this.rightArm.setPos(-5.0F, 2.0F, 0.0F);
        this.leftArm = new ModelPart(this, 32, 16);
        this.leftArm.flipped = true;
        this.leftArm.addBox(0.0F, -2.0F, -1.0F, 2, 12, 2, f);
        this.leftArm.setPos(5.0F, 2.0F, 0.0F);
        this.rightLeg = new ModelPart(this, 8, 0);
        this.rightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2, f);
        this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);
        this.leftLeg = new ModelPart(this, 40, 16);
        this.leftLeg.flipped = true;
        this.leftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 11, 2, f);
        this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
        this.rightBodyStick = new ModelPart(this, 16, 0);
        this.rightBodyStick.addBox(-3.0F, 3.0F, -1.0F, 2, 7, 2, f);
        this.rightBodyStick.setPos(0.0F, 0.0F, 0.0F);
        this.rightBodyStick.visible = true;
        this.leftBodyStick = new ModelPart(this, 48, 16);
        this.leftBodyStick.addBox(1.0F, 3.0F, -1.0F, 2, 7, 2, f);
        this.leftBodyStick.setPos(0.0F, 0.0F, 0.0F);
        this.shoulderStick = new ModelPart(this, 0, 48);
        this.shoulderStick.addBox(-4.0F, 10.0F, -1.0F, 8, 2, 2, f);
        this.shoulderStick.setPos(0.0F, 0.0F, 0.0F);
        this.basePlate = new ModelPart(this, 0, 32);
        this.basePlate.addBox(-6.0F, 11.0F, -6.0F, 12, 1, 12, f);
        this.basePlate.setPos(0.0F, 12.0F, 0.0F);
        this.hat.visible = false;
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        if (entity instanceof ArmorStandEntity) {
            ArmorStandEntity armorStandEntity = (ArmorStandEntity)entity;
            this.leftArm.visible = armorStandEntity.isShowArms();
            this.rightArm.visible = armorStandEntity.isShowArms();
            this.basePlate.visible = !armorStandEntity.isBasePlateVisible();
            this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
            this.rightLeg.setPos(-1.9F, 12.0F, 0.0F);
            this.rightBodyStick.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getPitch();
            this.rightBodyStick.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getYaw();
            this.rightBodyStick.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getRoll();
            this.leftBodyStick.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getPitch();
            this.leftBodyStick.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getYaw();
            this.leftBodyStick.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getRoll();
            this.shoulderStick.rotationX = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getPitch();
            this.shoulderStick.rotationY = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getYaw();
            this.shoulderStick.rotationZ = (float) (Math.PI / 180.0) * armorStandEntity.getBodyRotation().getRoll();
            float l = (armorStandEntity.getLeftLegRotation().getPitch() + armorStandEntity.getRightLegRotation().getPitch()) / 2.0F;
            float m = (armorStandEntity.getLeftLegRotation().getYaw() + armorStandEntity.getRightLegRotation().getYaw()) / 2.0F;
            float n = (armorStandEntity.getLeftLegRotation().getRoll() + armorStandEntity.getRightLegRotation().getRoll()) / 2.0F;
            this.basePlate.rotationX = 0.0F;
            this.basePlate.rotationY = (float) (Math.PI / 180.0) * -entity.yaw;
            this.basePlate.rotationZ = 0.0F;
        }
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        super.render(entity, f, g, h, i, j, k);
        GlStateManager.pushMatrix();
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.scalef(1.0F / l, 1.0F / l, 1.0F / l);
            GlStateManager.translatef(0.0F, 24.0F * k, 0.0F);
            this.rightBodyStick.render(k);
            this.leftBodyStick.render(k);
            this.shoulderStick.render(k);
            this.basePlate.render(k);
        } else {
            if (entity.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.2F, 0.0F);
            }

            this.rightBodyStick.render(k);
            this.leftBodyStick.render(k);
            this.shoulderStick.render(k);
            this.basePlate.render(k);
        }

        GlStateManager.popMatrix();
    }

    @Override
    public void translateArm(float f, Arm arm) {
        ModelPart modelPart = this.getArmModel(arm);
        boolean bl = modelPart.visible;
        modelPart.visible = true;
        super.translateArm(f, arm);
        modelPart.visible = bl;
    }
}

