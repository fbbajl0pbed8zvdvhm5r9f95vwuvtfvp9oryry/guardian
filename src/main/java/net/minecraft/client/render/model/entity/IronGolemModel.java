package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;

@Environment(EnvType.CLIENT)
public class IronGolemModel extends Model {
    public ModelPart head;
    public ModelPart body;
    public ModelPart rightArm;
    public ModelPart leftArm;
    public ModelPart rightLeg;
    public ModelPart leftLeg;

    public IronGolemModel() {
        this(0.0F);
    }

    public IronGolemModel(float var1) {
        this(var1, -7.0F);
    }

    public IronGolemModel(float var1, float var2) {
        short var3 = 128;
        short var4 = 128;
        this.head = new ModelPart(this).setTextureSize(var3, var4);
        this.head.setPos(0.0F, 0.0F + var2, -2.0F);
        this.head.setTextureCoords(0, 0).addBox(-4.0F, -12.0F, -5.5F, 8, 10, 8, var1);
        this.head.setTextureCoords(24, 0).addBox(-1.0F, -5.0F, -7.5F, 2, 4, 2, var1);
        this.body = new ModelPart(this).setTextureSize(var3, var4);
        this.body.setPos(0.0F, 0.0F + var2, 0.0F);
        this.body.setTextureCoords(0, 40).addBox(-9.0F, -2.0F, -6.0F, 18, 12, 11, var1);
        this.body.setTextureCoords(0, 70).addBox(-4.5F, 10.0F, -3.0F, 9, 5, 6, var1 + 0.5F);
        this.rightArm = new ModelPart(this).setTextureSize(var3, var4);
        this.rightArm.setPos(0.0F, -7.0F, 0.0F);
        this.rightArm.setTextureCoords(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4, 30, 6, var1);
        this.leftArm = new ModelPart(this).setTextureSize(var3, var4);
        this.leftArm.setPos(0.0F, -7.0F, 0.0F);
        this.leftArm.setTextureCoords(60, 58).addBox(9.0F, -2.5F, -3.0F, 4, 30, 6, var1);
        this.rightLeg = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.rightLeg.setPos(-4.0F, 18.0F + var2, 0.0F);
        this.rightLeg.setTextureCoords(37, 0).addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5, var1);
        this.leftLeg = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.leftLeg.flipped = true;
        this.leftLeg.setTextureCoords(60, 0).setPos(5.0F, 18.0F + var2, 0.0F);
        this.leftLeg.addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5, var1);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.head.render(var7);
        this.body.render(var7);
        this.rightLeg.render(var7);
        this.leftLeg.render(var7);
        this.rightArm.render(var7);
        this.leftArm.render(var7);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.rightLeg.rotationX = -1.5F * this.getRotation(var1, 13.0F) * var2;
        this.leftLeg.rotationX = 1.5F * this.getRotation(var1, 13.0F) * var2;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
    }

    @Override
    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
        IronGolemEntity var5 = (IronGolemEntity)var1;
        int var6 = var5.getAttackTicksLeft();
        if (var6 > 0) {
            this.rightArm.rotationX = -2.0F + 1.5F * this.getRotation(var6 - var4, 10.0F);
            this.leftArm.rotationX = -2.0F + 1.5F * this.getRotation(var6 - var4, 10.0F);
        } else {
            int var7 = var5.getLookingAtVillagerTicks();
            if (var7 > 0) {
                this.rightArm.rotationX = -0.8F + 0.025F * this.getRotation(var7, 70.0F);
                this.leftArm.rotationX = 0.0F;
            } else {
                this.rightArm.rotationX = (-0.2F + 1.5F * this.getRotation(var2, 13.0F)) * var3;
                this.leftArm.rotationX = (-0.2F - 1.5F * this.getRotation(var2, 13.0F)) * var3;
            }
        }
    }

    private float getRotation(float var1, float var2) {
        return (Math.abs(var1 % var2 - var2 * 0.5F) - var2 * 0.25F) / (var2 * 0.25F);
    }
}

