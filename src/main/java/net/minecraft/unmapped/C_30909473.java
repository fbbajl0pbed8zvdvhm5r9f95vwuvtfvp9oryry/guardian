package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class C_30909473<T extends MonsterEntity> extends HumanoidModel<T> {
    protected C_30909473(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    public void m_52026070(T monsterEntity, float f, float g, float h, float i, float j, float k) {
        super.setup(monsterEntity, f, g, h, i, j, k);
        boolean bl = this.m_59794192(monsterEntity);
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

    public abstract boolean m_59794192(T monsterEntity);
}

