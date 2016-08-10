package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.AbstractSkeletonEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;

@Environment(EnvType.CLIENT)
public class SkeletonModel extends HumanoidModel {
    public SkeletonModel() {
        this(0.0F, false);
    }

    public SkeletonModel(float f, boolean bl) {
        super(f, 0.0F, 64, 32);
        if (!bl) {
            this.rightArm = new ModelPart(this, 40, 16);
            this.rightArm.addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2, f);
            this.rightArm.setPos(-5.0F, 2.0F, 0.0F);
            this.leftArm = new ModelPart(this, 40, 16);
            this.leftArm.flipped = true;
            this.leftArm.addBox(-1.0F, -2.0F, -1.0F, 2, 12, 2, f);
            this.leftArm.setPos(5.0F, 2.0F, 0.0F);
            this.rightLeg = new ModelPart(this, 0, 16);
            this.rightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2, f);
            this.rightLeg.setPos(-2.0F, 12.0F, 0.0F);
            this.leftLeg = new ModelPart(this, 0, 16);
            this.leftLeg.flipped = true;
            this.leftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 12, 2, f);
            this.leftLeg.setPos(2.0F, 12.0F, 0.0F);
        }
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        this.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        this.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        ItemStack itemStack = livingEntity.getItemInHand(InteractionHand.MAIN_HAND);
        if (itemStack.getItem() == Items.BOW && ((AbstractSkeletonEntity)livingEntity).isAggressive()) {
            if (livingEntity.getMainArm() == Arm.RIGHT) {
                this.rightArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            } else {
                this.leftArmPose = HumanoidModel.ArmPose.BOW_AND_ARROW;
            }
        }

        super.prepare(livingEntity, f, g, h);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        ItemStack itemStack = ((LivingEntity)entity).getItemInMainHand();
        AbstractSkeletonEntity abstractSkeletonEntity = (AbstractSkeletonEntity)entity;
        if (abstractSkeletonEntity.isAggressive() && (itemStack.isEmpty() || itemStack.getItem() != Items.BOW)) {
            float l = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI);
            float m = MathHelper.sin((1.0F - (1.0F - this.attackAnimationProgress) * (1.0F - this.attackAnimationProgress)) * (float) Math.PI);
            this.rightArm.rotationZ = 0.0F;
            this.leftArm.rotationZ = 0.0F;
            this.rightArm.rotationY = -(0.1F - l * 0.6F);
            this.leftArm.rotationY = 0.1F - l * 0.6F;
            this.rightArm.rotationX = (float) (-Math.PI / 2);
            this.leftArm.rotationX = (float) (-Math.PI / 2);
            this.rightArm.rotationX -= l * 1.2F - m * 0.4F;
            this.leftArm.rotationX -= l * 1.2F - m * 0.4F;
            this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
            this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
            this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(h * 0.067F) * 0.05F;
            this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(h * 0.067F) * 0.05F;
        }
    }

    @Override
    public void translateArm(float f, Arm arm) {
        float g = arm == Arm.RIGHT ? 1.0F : -1.0F;
        ModelPart modelPart = this.getArmModel(arm);
        modelPart.x += g;
        modelPart.transform(f);
        modelPart.x -= g;
    }
}

