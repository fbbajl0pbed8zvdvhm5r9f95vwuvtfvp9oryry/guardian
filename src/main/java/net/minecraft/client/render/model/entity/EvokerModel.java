package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EvokerModel extends IllagerModel {
    public EvokerModel(float f) {
        super(f, 0.0F, 64, 64);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        super.render(entity, f, g, h, i, j, k);
        EvokerEntity evokerEntity = (EvokerEntity)entity;
        if (evokerEntity.isCastingSpell()) {
            this.rightArm.render(k);
            this.leftArm.render(k);
        } else {
            this.arms.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.rightArm.z = 0.0F;
        this.rightArm.x = -5.0F;
        this.leftArm.z = 0.0F;
        this.leftArm.x = 5.0F;
        this.rightArm.rotationX = MathHelper.cos(h * 0.6662F) * 0.25F;
        this.leftArm.rotationX = MathHelper.cos(h * 0.6662F) * 0.25F;
        this.rightArm.rotationZ = (float) (Math.PI * 3.0 / 4.0);
        this.leftArm.rotationZ = (float) (-Math.PI * 3.0 / 4.0);
        this.rightArm.rotationY = 0.0F;
        this.leftArm.rotationY = 0.0F;
    }
}

