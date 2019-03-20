package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.unmapped.C_90332747;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ZombieVillagerModel<T extends ZombieEntity> extends HumanoidModel<T> implements C_90332747 {
    private ModelPart f_32712399;

    public ZombieVillagerModel() {
        this(0.0F, false);
    }

    public ZombieVillagerModel(float f, boolean bl) {
        super(f, 0.0F, 64, bl ? 32 : 64);
        if (bl) {
            this.head = new ModelPart(this, 0, 0);
            this.head.addBox(-4.0F, -10.0F, -4.0F, 8, 8, 8, f);
            this.body = new ModelPart(this, 16, 16);
            this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, f + 0.1F);
            this.rightLeg = new ModelPart(this, 0, 16);
            this.rightLeg.setPos(-2.0F, 12.0F, 0.0F);
            this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f + 0.1F);
            this.leftLeg = new ModelPart(this, 0, 16);
            this.leftLeg.flipped = true;
            this.leftLeg.setPos(2.0F, 12.0F, 0.0F);
            this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f + 0.1F);
        } else {
            this.head = new ModelPart(this, 0, 0);
            this.head.setTextureCoords(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f);
            this.head.setTextureCoords(24, 0).addBox(-1.0F, -3.0F, -6.0F, 2, 4, 2, f);
            this.hat = new ModelPart(this, 32, 0);
            this.hat.addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f + 0.5F);
            this.f_32712399 = new ModelPart(this);
            this.f_32712399.setTextureCoords(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16, 16, 1, f);
            this.f_32712399.rotationX = (float) (-Math.PI / 2);
            this.hat.addChild(this.f_32712399);
            this.body = new ModelPart(this, 16, 20);
            this.body.addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6, f);
            this.body.setTextureCoords(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8, 18, 6, f + 0.05F);
            this.rightArm = new ModelPart(this, 44, 22);
            this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, f);
            this.rightArm.setPos(-5.0F, 2.0F, 0.0F);
            this.leftArm = new ModelPart(this, 44, 22);
            this.leftArm.flipped = true;
            this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, f);
            this.leftArm.setPos(5.0F, 2.0F, 0.0F);
            this.rightLeg = new ModelPart(this, 0, 22);
            this.rightLeg.setPos(-2.0F, 12.0F, 0.0F);
            this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
            this.leftLeg = new ModelPart(this, 0, 22);
            this.leftLeg.flipped = true;
            this.leftLeg.setPos(2.0F, 12.0F, 0.0F);
            this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        }
    }

    public void setup(T zombieEntity, float f, float g, float h, float i, float j, float k) {
        super.setup(zombieEntity, f, g, h, i, j, k);
        float l = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI);
        float m = MathHelper.sin((1.0F - (1.0F - this.attackAnimationProgress) * (1.0F - this.attackAnimationProgress)) * (float) Math.PI);
        this.rightArm.rotationZ = 0.0F;
        this.leftArm.rotationZ = 0.0F;
        this.rightArm.rotationY = -(0.1F - l * 0.6F);
        this.leftArm.rotationY = 0.1F - l * 0.6F;
        float n = (float) -Math.PI / (zombieEntity.m_65250980() ? 1.5F : 2.25F);
        this.rightArm.rotationX = n;
        this.leftArm.rotationX = n;
        this.rightArm.rotationX += l * 1.2F - m * 0.4F;
        this.leftArm.rotationX += l * 1.2F - m * 0.4F;
        this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(h * 0.067F) * 0.05F;
        this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(h * 0.067F) * 0.05F;
    }

    @Override
    public void m_11393557(boolean bl) {
        this.head.visible = bl;
        this.hat.visible = bl;
        this.f_32712399.visible = bl;
    }
}

