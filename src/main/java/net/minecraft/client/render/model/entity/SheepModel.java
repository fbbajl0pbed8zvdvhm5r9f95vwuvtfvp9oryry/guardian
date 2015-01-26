package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;

@Environment(EnvType.CLIENT)
public class SheepModel extends QuadrupedModel {
    private float headAngle;

    public SheepModel() {
        super(12, 0.0F);
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-3.0F, -4.0F, -6.0F, 6, 6, 8, 0.0F);
        this.head.setPos(0.0F, 6.0F, -8.0F);
        this.body = new ModelPart(this, 28, 8);
        this.body.addBox(-4.0F, -10.0F, -7.0F, 8, 16, 6, 0.0F);
        this.body.setPos(0.0F, 5.0F, 2.0F);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
        this.head.y = 6.0F + ((SheepEntity)livingEntity).getNeckAngle(h) * 9.0F;
        this.headAngle = ((SheepEntity)livingEntity).getHeadAngle(h);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.head.rotationX = this.headAngle;
    }
}

