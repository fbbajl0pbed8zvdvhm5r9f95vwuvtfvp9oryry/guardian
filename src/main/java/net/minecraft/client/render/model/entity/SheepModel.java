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
    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
        super.prepare(var1, var2, var3, var4);
        this.head.y = 6.0F + ((SheepEntity)var1).getNeckAngle(var4) * 9.0F;
        this.headAngle = ((SheepEntity)var1).getHeadAngle(var4);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        this.head.rotationX = this.headAngle;
    }
}

