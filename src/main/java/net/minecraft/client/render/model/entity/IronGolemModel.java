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
    private final ModelPart head;
    private final ModelPart body;
    public ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public IronGolemModel() {
        this(0.0F);
    }

    public IronGolemModel(float f) {
        this(f, -7.0F);
    }

    public IronGolemModel(float f, float g) {
        int i = 128;
        int j = 128;
        this.head = new ModelPart(this).setTextureSize(128, 128);
        this.head.setPos(0.0F, 0.0F + g, -2.0F);
        this.head.setTextureCoords(0, 0).addBox(-4.0F, -12.0F, -5.5F, 8, 10, 8, f);
        this.head.setTextureCoords(24, 0).addBox(-1.0F, -5.0F, -7.5F, 2, 4, 2, f);
        this.body = new ModelPart(this).setTextureSize(128, 128);
        this.body.setPos(0.0F, 0.0F + g, 0.0F);
        this.body.setTextureCoords(0, 40).addBox(-9.0F, -2.0F, -6.0F, 18, 12, 11, f);
        this.body.setTextureCoords(0, 70).addBox(-4.5F, 10.0F, -3.0F, 9, 5, 6, f + 0.5F);
        this.rightArm = new ModelPart(this).setTextureSize(128, 128);
        this.rightArm.setPos(0.0F, -7.0F, 0.0F);
        this.rightArm.setTextureCoords(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4, 30, 6, f);
        this.leftArm = new ModelPart(this).setTextureSize(128, 128);
        this.leftArm.setPos(0.0F, -7.0F, 0.0F);
        this.leftArm.setTextureCoords(60, 58).addBox(9.0F, -2.5F, -3.0F, 4, 30, 6, f);
        this.rightLeg = new ModelPart(this, 0, 22).setTextureSize(128, 128);
        this.rightLeg.setPos(-4.0F, 18.0F + g, 0.0F);
        this.rightLeg.setTextureCoords(37, 0).addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5, f);
        this.leftLeg = new ModelPart(this, 0, 22).setTextureSize(128, 128);
        this.leftLeg.flipped = true;
        this.leftLeg.setTextureCoords(60, 0).setPos(5.0F, 18.0F + g, 0.0F);
        this.leftLeg.addBox(-3.5F, -3.0F, -3.0F, 6, 16, 5, f);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.head.render(k);
        this.body.render(k);
        this.rightLeg.render(k);
        this.leftLeg.render(k);
        this.rightArm.render(k);
        this.leftArm.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.rightLeg.rotationX = -1.5F * this.getRotation(f, 13.0F) * g;
        this.leftLeg.rotationX = 1.5F * this.getRotation(f, 13.0F) * g;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        IronGolemEntity ironGolemEntity = (IronGolemEntity)livingEntity;
        int i = ironGolemEntity.getAttackTicksLeft();
        if (i > 0) {
            this.rightArm.rotationX = -2.0F + 1.5F * this.getRotation(i - h, 10.0F);
            this.leftArm.rotationX = -2.0F + 1.5F * this.getRotation(i - h, 10.0F);
        } else {
            int j = ironGolemEntity.getLookingAtVillagerTicks();
            if (j > 0) {
                this.rightArm.rotationX = -0.8F + 0.025F * this.getRotation(j, 70.0F);
                this.leftArm.rotationX = 0.0F;
            } else {
                this.rightArm.rotationX = (-0.2F + 1.5F * this.getRotation(f, 13.0F)) * g;
                this.leftArm.rotationX = (-0.2F - 1.5F * this.getRotation(f, 13.0F)) * g;
            }
        }
    }

    private float getRotation(float f, float g) {
        return (Math.abs(f % g - g * 0.5F) - g * 0.25F) / (g * 0.25F);
    }

    public ModelPart getRightArm() {
        return this.rightArm;
    }
}

