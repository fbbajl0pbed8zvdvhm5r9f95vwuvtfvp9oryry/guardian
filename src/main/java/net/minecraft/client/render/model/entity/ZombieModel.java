package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ZombieModel extends HumanoidModel {
    public ZombieModel() {
        this(0.0F, false);
    }

    protected ZombieModel(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    public ZombieModel(float f, boolean bl) {
        super(f, 0.0F, 64, bl ? 32 : 64);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        boolean bl = entity instanceof ZombieEntity && ((ZombieEntity)entity).isAggressive();
        float l = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI);
        float m = MathHelper.sin((1.0F - (1.0F - this.attackAnimationProgress) * (1.0F - this.attackAnimationProgress)) * (float) Math.PI);
        this.rightArm.rotationZ = 0.0F;
        this.leftArm.rotationZ = 0.0F;
        this.rightArm.rotationY = -(0.1F - l * 0.6F);
        this.leftArm.rotationY = 0.1F - l * 0.6F;
        float n = (float) -Math.PI / (bl ? 1.5F : 2.25F);
        this.rightArm.rotationX = n;
        this.leftArm.rotationX = n;
        this.rightArm.rotationX += l * 1.2F - m * 0.4F;
        this.leftArm.rotationX += l * 1.2F - m * 0.4F;
        this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(h * 0.067F) * 0.05F;
        this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(h * 0.067F) * 0.05F;
    }
}

