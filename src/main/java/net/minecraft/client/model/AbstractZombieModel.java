package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;

@Environment(EnvType.CLIENT)
public abstract class AbstractZombieModel<T extends Monster> extends HumanoidModel<T> {
    protected AbstractZombieModel(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    public void setupAnim(T monster, float f, float g, float h, float i, float j) {
        super.setupAnim((LivingEntity)monster, f, g, h, i, j);
        boolean bl = this.isAggressive(monster);
        float k = Mth.sin(this.attackTime * 3.1415927F);
        float l = Mth.sin((1.0F - (1.0F - this.attackTime) * (1.0F - this.attackTime)) * 3.1415927F);
        this.rightArm.zRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightArm.yRot = -(0.1F - k * 0.6F);
        this.leftArm.yRot = 0.1F - k * 0.6F;
        float m = -3.1415927F / (bl ? 1.5F : 2.25F);
        this.rightArm.xRot = m;
        this.leftArm.xRot = m;
        ModelPart var10000 = this.rightArm;
        var10000.xRot += k * 1.2F - l * 0.4F;
        var10000 = this.leftArm;
        var10000.xRot += k * 1.2F - l * 0.4F;
        var10000 = this.rightArm;
        var10000.zRot += Mth.cos(h * 0.09F) * 0.05F + 0.05F;
        var10000 = this.leftArm;
        var10000.zRot -= Mth.cos(h * 0.09F) * 0.05F + 0.05F;
        var10000 = this.rightArm;
        var10000.xRot += Mth.sin(h * 0.067F) * 0.05F;
        var10000 = this.leftArm;
        var10000.xRot -= Mth.sin(h * 0.067F) * 0.05F;
    }

    public abstract boolean isAggressive(T var1);
}

