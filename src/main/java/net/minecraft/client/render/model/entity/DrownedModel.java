package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;

@Environment(EnvType.CLIENT)
public class DrownedModel extends ZombieModel {
    public DrownedModel(float f, float g, int i, int j) {
        super(f, g, i, j);
        this.rightArm = new ModelPart(this, 32, 48);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, f);
        this.rightArm.setPos(-5.0F, 2.0F + g, 0.0F);
        this.rightLeg = new ModelPart(this, 16, 48);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.rightLeg.setPos(-1.9F, 12.0F + g, 0.0F);
    }

    public DrownedModel(float f, boolean bl) {
        super(f, 0.0F, 64, bl ? 32 : 64);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        this.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        this.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        ItemStack itemStack = livingEntity.getItemInHand(InteractionHand.MAIN_HAND);
        if (itemStack.getItem() == Items.TRIDENT && ((DrownedEntity)livingEntity).isAggressive()) {
            if (livingEntity.getMainArm() == Arm.RIGHT) {
                this.rightArmPose = HumanoidModel.ArmPose.THROW_SPEAR;
            } else {
                this.leftArmPose = HumanoidModel.ArmPose.THROW_SPEAR;
            }
        }

        super.prepare(livingEntity, f, g, h);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        if (this.leftArmPose == HumanoidModel.ArmPose.THROW_SPEAR) {
            this.leftArm.rotationX = this.leftArm.rotationX * 0.5F - (float) Math.PI;
            this.leftArm.rotationY = 0.0F;
        }

        if (this.rightArmPose == HumanoidModel.ArmPose.THROW_SPEAR) {
            this.rightArm.rotationX = this.rightArm.rotationX * 0.5F - (float) Math.PI;
            this.rightArm.rotationY = 0.0F;
        }

        if (this.swimAmount > 0.0F) {
            this.rightArm.rotationX = this.lerpAngle(this.rightArm.rotationX, (float) (-Math.PI * 4.0 / 5.0), this.swimAmount)
                + this.swimAmount * 0.35F * MathHelper.sin(0.1F * h);
            this.leftArm.rotationX = this.lerpAngle(this.leftArm.rotationX, (float) (-Math.PI * 4.0 / 5.0), this.swimAmount)
                - this.swimAmount * 0.35F * MathHelper.sin(0.1F * h);
            this.rightArm.rotationZ = this.lerpAngle(this.rightArm.rotationZ, -0.15F, this.swimAmount);
            this.leftArm.rotationZ = this.lerpAngle(this.leftArm.rotationZ, 0.15F, this.swimAmount);
            this.leftLeg.rotationX = this.leftLeg.rotationX - this.swimAmount * 0.55F * MathHelper.sin(0.1F * h);
            this.rightLeg.rotationX = this.rightLeg.rotationX + this.swimAmount * 0.55F * MathHelper.sin(0.1F * h);
            this.head.rotationX = 0.0F;
        }
    }
}

