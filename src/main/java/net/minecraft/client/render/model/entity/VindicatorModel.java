package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class VindicatorModel extends IllagerModel {
    public VindicatorModel(float f) {
        this(f, 0.0F, 64, 64);
    }

    public VindicatorModel(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        super.render(entity, f, g, h, i, j, k);
        VindicatorEntity vindicatorEntity = (VindicatorEntity)entity;
        if (vindicatorEntity.isAggressive()) {
            this.rightArm.render(k);
            this.leftArm.render(k);
        } else {
            this.arms.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        float l = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI);
        float m = MathHelper.sin((1.0F - (1.0F - this.attackAnimationProgress) * (1.0F - this.attackAnimationProgress)) * (float) Math.PI);
        this.rightArm.rotationZ = 0.0F;
        this.leftArm.rotationZ = 0.0F;
        this.rightArm.rotationY = (float) (Math.PI / 20);
        this.leftArm.rotationY = (float) (-Math.PI / 20);
        if (((LivingEntity)entity).getMainArm() == Arm.RIGHT) {
            this.rightArm.rotationX = -1.8849558F + MathHelper.cos(h * 0.09F) * 0.15F;
            this.leftArm.rotationX = -0.0F + MathHelper.cos(h * 0.19F) * 0.5F;
            this.rightArm.rotationX += l * 2.2F - m * 0.4F;
            this.leftArm.rotationX += l * 1.2F - m * 0.4F;
        } else {
            this.rightArm.rotationX = -0.0F + MathHelper.cos(h * 0.19F) * 0.5F;
            this.leftArm.rotationX = -1.8849558F + MathHelper.cos(h * 0.09F) * 0.15F;
            this.rightArm.rotationX += l * 1.2F - m * 0.4F;
            this.leftArm.rotationX += l * 2.2F - m * 0.4F;
        }

        this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(h * 0.067F) * 0.05F;
        this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(h * 0.067F) * 0.05F;
    }
}

