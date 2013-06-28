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
        this(0.0F);
    }

    public SkeletonEntityModel(float var1) {
        super(var1, 0.0F, 64, 32);
        this.field_1476 = new ModelPart(this, 40, 16);
        this.field_1476.addCuboid(-1.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.field_1476.setPivot(-5.0F, 2.0F, 0.0F);
        this.field_1477 = new ModelPart(this, 40, 16);
        this.field_1477.mirror = true;
        this.field_1477.addCuboid(-1.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.field_1477.setPivot(5.0F, 2.0F, 0.0F);
        this.field_1478 = new ModelPart(this, 0, 16);
        this.field_1478.addCuboid(-1.0F, 0.0F, -1.0F, 2, 12, 2, var1);
        this.field_1478.setPivot(-2.0F, 12.0F, 0.0F);
        this.field_1479 = new ModelPart(this, 0, 16);
        this.field_1479.mirror = true;
        this.field_1479.addCuboid(-1.0F, 0.0F, -1.0F, 2, 12, 2, var1);
        this.field_1479.setPivot(2.0F, 12.0F, 0.0F);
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

