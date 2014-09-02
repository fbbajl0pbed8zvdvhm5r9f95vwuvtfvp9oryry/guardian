package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.SkeletonEntity;

@Environment(EnvType.CLIENT)
public class SkeletonEntityModel extends AbstractZombieModel {
    public SkeletonEntityModel() {
        this(0.0F, false);
    }

    public SkeletonEntityModel(float var1, boolean var2) {
        super(var1, 0.0F, 64, 32);
        if (!var2) {
            this.rightArm = new ModelPart(this, 40, 16);
            this.rightArm.addCuboid(-1.0F, -2.0F, -1.0F, 2, 12, 2, var1);
            this.rightArm.setPivot(-5.0F, 2.0F, 0.0F);
            this.leftArm = new ModelPart(this, 40, 16);
            this.leftArm.mirror = true;
            this.leftArm.addCuboid(-1.0F, -2.0F, -1.0F, 2, 12, 2, var1);
            this.leftArm.setPivot(5.0F, 2.0F, 0.0F);
            this.rightLeg = new ModelPart(this, 0, 16);
            this.rightLeg.addCuboid(-1.0F, 0.0F, -1.0F, 2, 12, 2, var1);
            this.rightLeg.setPivot(-2.0F, 12.0F, 0.0F);
            this.leftLeg = new ModelPart(this, 0, 16);
            this.leftLeg.mirror = true;
            this.leftLeg.addCuboid(-1.0F, 0.0F, -1.0F, 2, 12, 2, var1);
            this.leftLeg.setPivot(2.0F, 12.0F, 0.0F);
        }
    }

    @Override
    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
        this.aiming = ((SkeletonEntity)var1).getType() == 1;
        super.animateModel(var1, var2, var3, var4);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
    }
}

