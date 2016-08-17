package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;

@Environment(EnvType.CLIENT)
public class HumanoidModel extends Model {
    public ModelPart head;
    public ModelPart hat;
    public ModelPart body;
    public ModelPart rightArm;
    public ModelPart leftArm;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public HumanoidModel.ArmPose leftArmPose = HumanoidModel.ArmPose.EMPTY;
    public HumanoidModel.ArmPose rightArmPose = HumanoidModel.ArmPose.EMPTY;
    public boolean sneaking;

    public HumanoidModel() {
        this(0.0F);
    }

    public HumanoidModel(float f) {
        this(f, 0.0F, 64, 32);
    }

    public HumanoidModel(float f, float g, int i, int j) {
        this.textureWidth = i;
        this.textureHeight = j;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f);
        this.head.setPos(0.0F, 0.0F + g, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f + 0.5F);
        this.hat.setPos(0.0F, 0.0F + g, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, f);
        this.body.setPos(0.0F, 0.0F + g, 0.0F);
        this.rightArm = new ModelPart(this, 40, 16);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, f);
        this.rightArm.setPos(-5.0F, 2.0F + g, 0.0F);
        this.leftArm = new ModelPart(this, 40, 16);
        this.leftArm.flipped = true;
        this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, f);
        this.leftArm.setPos(5.0F, 2.0F + g, 0.0F);
        this.rightLeg = new ModelPart(this, 0, 16);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.rightLeg.setPos(-1.9F, 12.0F + g, 0.0F);
        this.leftLeg = new ModelPart(this, 0, 16);
        this.leftLeg.flipped = true;
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.leftLeg.setPos(1.9F, 12.0F + g, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        GlStateManager.pushMatrix();
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.scalef(0.75F, 0.75F, 0.75F);
            GlStateManager.translatef(0.0F, 16.0F * k, 0.0F);
            this.head.render(k);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            GlStateManager.translatef(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.rightArm.render(k);
            this.leftArm.render(k);
            this.rightLeg.render(k);
            this.leftLeg.render(k);
            this.hat.render(k);
        } else {
            if (entity.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.2F, 0.0F);
            }

            this.head.render(k);
            this.body.render(k);
            this.rightArm.render(k);
            this.leftArm.render(k);
            this.rightLeg.render(k);
            this.leftLeg.render(k);
            this.hat.render(k);
        }

        GlStateManager.popMatrix();
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        boolean bl = entity instanceof LivingEntity && ((LivingEntity)entity).getFlyingTicks() > 4;
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        if (bl) {
            this.head.rotationX = (float) (-Math.PI / 4);
        } else {
            this.head.rotationX = j * (float) (Math.PI / 180.0);
        }

        this.body.rotationY = 0.0F;
        this.rightArm.z = 0.0F;
        this.rightArm.x = -5.0F;
        this.leftArm.z = 0.0F;
        this.leftArm.x = 5.0F;
        float l = 1.0F;
        if (bl) {
            l = (float)(entity.velocityX * entity.velocityX + entity.velocityY * entity.velocityY + entity.velocityZ * entity.velocityZ);
            l /= 0.2F;
            l *= l * l;
        }

        if (l < 1.0F) {
            l = 1.0F;
        }

        this.rightArm.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 2.0F * g * 0.5F / l;
        this.leftArm.rotationX = MathHelper.cos(f * 0.6662F) * 2.0F * g * 0.5F / l;
        this.rightArm.rotationZ = 0.0F;
        this.leftArm.rotationZ = 0.0F;
        this.rightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g / l;
        this.leftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g / l;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
        this.rightLeg.rotationZ = 0.0F;
        this.leftLeg.rotationZ = 0.0F;
        if (this.riding) {
            this.rightArm.rotationX += (float) (-Math.PI / 5);
            this.leftArm.rotationX += (float) (-Math.PI / 5);
            this.rightLeg.rotationX = -1.4137167F;
            this.rightLeg.rotationY = (float) (Math.PI / 10);
            this.rightLeg.rotationZ = 0.07853982F;
            this.leftLeg.rotationX = -1.4137167F;
            this.leftLeg.rotationY = (float) (-Math.PI / 10);
            this.leftLeg.rotationZ = -0.07853982F;
        }

        this.rightArm.rotationY = 0.0F;
        this.rightArm.rotationZ = 0.0F;
        switch (this.leftArmPose) {
            case EMPTY:
                this.leftArm.rotationY = 0.0F;
                break;
            case BLOCK:
                this.leftArm.rotationX = this.leftArm.rotationX * 0.5F - 0.9424779F;
                this.leftArm.rotationY = (float) (Math.PI / 6);
                break;
            case ITEM:
                this.leftArm.rotationX = this.leftArm.rotationX * 0.5F - (float) (Math.PI / 10);
                this.leftArm.rotationY = 0.0F;
        }

        switch (this.rightArmPose) {
            case EMPTY:
                this.rightArm.rotationY = 0.0F;
                break;
            case BLOCK:
                this.rightArm.rotationX = this.rightArm.rotationX * 0.5F - 0.9424779F;
                this.rightArm.rotationY = (float) (-Math.PI / 6);
                break;
            case ITEM:
                this.rightArm.rotationX = this.rightArm.rotationX * 0.5F - (float) (Math.PI / 10);
                this.rightArm.rotationY = 0.0F;
        }

        if (this.attackAnimationProgress > 0.0F) {
            Arm arm = this.getMainArm(entity);
            ModelPart modelPart = this.getArmModel(arm);
            float m = this.attackAnimationProgress;
            this.body.rotationY = MathHelper.sin(MathHelper.sqrt(m) * (float) (Math.PI * 2)) * 0.2F;
            if (arm == Arm.LEFT) {
                this.body.rotationY *= -1.0F;
            }

            this.rightArm.z = MathHelper.sin(this.body.rotationY) * 5.0F;
            this.rightArm.x = -MathHelper.cos(this.body.rotationY) * 5.0F;
            this.leftArm.z = -MathHelper.sin(this.body.rotationY) * 5.0F;
            this.leftArm.x = MathHelper.cos(this.body.rotationY) * 5.0F;
            this.rightArm.rotationY = this.rightArm.rotationY + this.body.rotationY;
            this.leftArm.rotationY = this.leftArm.rotationY + this.body.rotationY;
            this.leftArm.rotationX = this.leftArm.rotationX + this.body.rotationY;
            m = 1.0F - this.attackAnimationProgress;
            m *= m;
            m *= m;
            m = 1.0F - m;
            float n = MathHelper.sin(m * (float) Math.PI);
            float o = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI) * -(this.head.rotationX - 0.7F) * 0.75F;
            modelPart.rotationX = (float)(modelPart.rotationX - (n * 1.2 + o));
            modelPart.rotationY = modelPart.rotationY + this.body.rotationY * 2.0F;
            modelPart.rotationZ = modelPart.rotationZ + MathHelper.sin(this.attackAnimationProgress * (float) Math.PI) * -0.4F;
        }

        if (this.sneaking) {
            this.body.rotationX = 0.5F;
            this.rightArm.rotationX += 0.4F;
            this.leftArm.rotationX += 0.4F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 9.0F;
            this.leftLeg.y = 9.0F;
            this.head.y = 1.0F;
        } else {
            this.body.rotationX = 0.0F;
            this.rightLeg.z = 0.1F;
            this.leftLeg.z = 0.1F;
            this.rightLeg.y = 12.0F;
            this.leftLeg.y = 12.0F;
            this.head.y = 0.0F;
        }

        this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
        this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(h * 0.067F) * 0.05F;
        this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(h * 0.067F) * 0.05F;
        if (this.rightArmPose == HumanoidModel.ArmPose.BOW_AND_ARROW) {
            this.rightArm.rotationY = -0.1F + this.head.rotationY;
            this.leftArm.rotationY = 0.1F + this.head.rotationY + 0.4F;
            this.rightArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
            this.leftArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
        } else if (this.leftArmPose == HumanoidModel.ArmPose.BOW_AND_ARROW) {
            this.rightArm.rotationY = -0.1F + this.head.rotationY - 0.4F;
            this.leftArm.rotationY = 0.1F + this.head.rotationY;
            this.rightArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
            this.leftArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
        }

        copyRotation(this.head, this.hat);
    }

    @Override
    public void copyPropertiesFrom(Model model) {
        super.copyPropertiesFrom(model);
        if (model instanceof HumanoidModel) {
            HumanoidModel humanoidModel = (HumanoidModel)model;
            this.leftArmPose = humanoidModel.leftArmPose;
            this.rightArmPose = humanoidModel.rightArmPose;
            this.sneaking = humanoidModel.sneaking;
        }
    }

    public void setVisible(boolean bl) {
        this.head.visible = bl;
        this.hat.visible = bl;
        this.body.visible = bl;
        this.rightArm.visible = bl;
        this.leftArm.visible = bl;
        this.rightLeg.visible = bl;
        this.leftLeg.visible = bl;
    }

    public void translateArm(float f, Arm arm) {
        this.getArmModel(arm).transform(f);
    }

    protected ModelPart getArmModel(Arm arm) {
        return arm == Arm.LEFT ? this.leftArm : this.rightArm;
    }

    protected Arm getMainArm(Entity entity) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            Arm arm = livingEntity.getMainArm();
            return livingEntity.swingingArm == InteractionHand.MAIN_HAND ? arm : arm.opposite();
        } else {
            return Arm.RIGHT;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum ArmPose {
        EMPTY,
        ITEM,
        BLOCK,
        BOW_AND_ARROW;
    }
}

