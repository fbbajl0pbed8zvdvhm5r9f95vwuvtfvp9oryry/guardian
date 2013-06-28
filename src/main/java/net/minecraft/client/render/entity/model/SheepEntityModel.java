package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.SheepEntity;

@Environment(EnvType.CLIENT)
public class SheepEntityModel extends QuadruPedEntityModel {
    private float field_1517;

    public SheepEntityModel() {
        super(12, 0.0F);
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-3.0F, -4.0F, -6.0F, 6, 6, 8, 0.0F);
        this.head.setPivot(0.0F, 6.0F, -8.0F);
        this.torso = new ModelPart(this, 28, 8);
        this.torso.addCuboid(-4.0F, -10.0F, -7.0F, 8, 16, 6, 0.0F);
        this.torso.setPivot(0.0F, 5.0F, 2.0F);
    }

    @Override
    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
        super.animateModel(var1, var2, var3, var4);
        this.head.pivotY = 6.0F + ((SheepEntity)var1).method_2864(var4) * 9.0F;
        this.field_1517 = ((SheepEntity)var1).method_2865(var4);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.head.posX = this.field_1517;
    }
}

