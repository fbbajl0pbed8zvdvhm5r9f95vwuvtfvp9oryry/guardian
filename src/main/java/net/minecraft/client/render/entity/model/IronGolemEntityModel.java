package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.IronGolemEntity;

@Environment(EnvType.CLIENT)
public class IronGolemEntityModel extends EntityModel {
    public ModelPart field_1551;
    public ModelPart field_1552;
    public ModelPart field_1553;
    public ModelPart field_1554;
    public ModelPart field_1555;
    public ModelPart field_1556;

    public IronGolemEntityModel() {
        this(0.0F);
    }

    public IronGolemEntityModel(float var1) {
        this(var1, -7.0F);
    }

    public IronGolemEntityModel(float var1, float var2) {
        short var3 = 128;
        short var4 = 128;
        this.field_1551 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1551.setPivot(0.0F, 0.0F + var2, -2.0F);
        this.field_1551.setTextureOffset(0, 0).addCuboid(-4.0F, -12.0F, -5.5F, 8, 10, 8, var1);
        this.field_1551.setTextureOffset(24, 0).addCuboid(-1.0F, -5.0F, -7.5F, 2, 4, 2, var1);
        this.field_1552 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1552.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.field_1552.setTextureOffset(0, 40).addCuboid(-9.0F, -2.0F, -6.0F, 18, 12, 11, var1);
        this.field_1552.setTextureOffset(0, 70).addCuboid(-4.5F, 10.0F, -3.0F, 9, 5, 6, var1 + 0.5F);
        this.field_1553 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1553.setPivot(0.0F, -7.0F, 0.0F);
        this.field_1553.setTextureOffset(60, 21).addCuboid(-13.0F, -2.5F, -3.0F, 4, 30, 6, var1);
        this.field_1554 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1554.setPivot(0.0F, -7.0F, 0.0F);
        this.field_1554.setTextureOffset(60, 58).addCuboid(9.0F, -2.5F, -3.0F, 4, 30, 6, var1);
        this.field_1555 = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.field_1555.setPivot(-4.0F, 18.0F + var2, 0.0F);
        this.field_1555.setTextureOffset(37, 0).addCuboid(-3.5F, -3.0F, -3.0F, 6, 16, 5, var1);
        this.field_1556 = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.field_1556.mirror = true;
        this.field_1556.setTextureOffset(60, 0).setPivot(5.0F, 18.0F + var2, 0.0F);
        this.field_1556.addCuboid(-3.5F, -3.0F, -3.0F, 6, 16, 5, var1);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_1551.render(var7);
        this.field_1552.render(var7);
        this.field_1555.render(var7);
        this.field_1556.render(var7);
        this.field_1553.render(var7);
        this.field_1554.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.field_1551.posY = var4 / (180.0F / (float)Math.PI);
        this.field_1551.posX = var5 / (180.0F / (float)Math.PI);
        this.field_1555.posX = -1.5F * this.method_1182(var1, 13.0F) * var2;
        this.field_1556.posX = 1.5F * this.method_1182(var1, 13.0F) * var2;
        this.field_1555.posY = 0.0F;
        this.field_1556.posY = 0.0F;
    }

    @Override
    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
        IronGolemEntity var5 = (IronGolemEntity)var1;
        int var6 = var5.getAttackTicksLeft();
        if (var6 > 0) {
            this.field_1553.posX = -2.0F + 1.5F * this.method_1182(var6 - var4, 10.0F);
            this.field_1554.posX = -2.0F + 1.5F * this.method_1182(var6 - var4, 10.0F);
        } else {
            int var7 = var5.getLookingAtVillagerTicks();
            if (var7 > 0) {
                this.field_1553.posX = -0.8F + 0.025F * this.method_1182(var7, 70.0F);
                this.field_1554.posX = 0.0F;
            } else {
                this.field_1553.posX = (-0.2F + 1.5F * this.method_1182(var2, 13.0F)) * var3;
                this.field_1554.posX = (-0.2F - 1.5F * this.method_1182(var2, 13.0F)) * var3;
            }
        }
    }

    private float method_1182(float var1, float var2) {
        return (Math.abs(var1 % var2 - var2 * 0.5F) - var2 * 0.25F) / (var2 * 0.25F);
    }
}

