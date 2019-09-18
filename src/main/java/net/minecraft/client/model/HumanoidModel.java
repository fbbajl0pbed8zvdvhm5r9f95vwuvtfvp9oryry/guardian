package net.minecraft.client.model;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.ArmedModel;
import net.minecraft.client.renderer.entity.HeadedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CrossbowItem;

@Environment(EnvType.CLIENT)
public class HumanoidModel<T extends LivingEntity> extends EntityModel<T> implements ArmedModel, HeadedModel {
    public ModelPart head;
    public ModelPart hat;
    public ModelPart body;
    public ModelPart rightArm;
    public ModelPart leftArm;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public ArmPose leftArmPose;
    public ArmPose rightArmPose;
    public boolean crouching;
    public float swimAmount;
    private float itemUseTicks;

    public HumanoidModel() {
        this(0.0F);
    }

    public HumanoidModel(float f) {
        this(f, 0.0F, 64, 32);
    }

    public HumanoidModel(float f, float g, int i, int j) {
        this.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        this.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        this.texWidth = i;
        this.texHeight = j;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, f);
        this.head.setPos(0.0F, 0.0F + g, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, f + 0.5F);
        this.hat.setPos(0.0F, 0.0F + g, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, f);
        this.body.setPos(0.0F, 0.0F + g, 0.0F);
        this.rightArm = new ModelPart(this, 40, 16);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, f);
        this.rightArm.setPos(-5.0F, 2.0F + g, 0.0F);
        this.leftArm = new ModelPart(this, 40, 16);
        this.leftArm.mirror = true;
        this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, f);
        this.leftArm.setPos(5.0F, 2.0F + g, 0.0F);
        this.rightLeg = new ModelPart(this, 0, 16);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, f);
        this.rightLeg.setPos(-1.9F, 12.0F + g, 0.0F);
        this.leftLeg = new ModelPart(this, 0, 16);
        this.leftLeg.mirror = true;
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, f);
        this.leftLeg.setPos(1.9F, 12.0F + g, 0.0F);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k) {
        this.setupAnim(livingEntity, f, g, h, i, j, k);
        RenderSystem.pushMatrix();
        if (this.young) {
            float l = 2.0F;
            RenderSystem.scalef(0.75F, 0.75F, 0.75F);
            RenderSystem.translatef(0.0F, 16.0F * k, 0.0F);
            this.head.render(k);
            RenderSystem.popMatrix();
            RenderSystem.pushMatrix();
            RenderSystem.scalef(0.5F, 0.5F, 0.5F);
            RenderSystem.translatef(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.rightArm.render(k);
            this.leftArm.render(k);
            this.rightLeg.render(k);
            this.leftLeg.render(k);
            this.hat.render(k);
        } else {
            if (livingEntity.isCrouching()) {
                RenderSystem.translatef(0.0F, 0.2F, 0.0F);
            }

            this.head.render(k);
            this.body.render(k);
            this.rightArm.render(k);
            this.leftArm.render(k);
            this.rightLeg.render(k);
            this.leftLeg.render(k);
            this.hat.render(k);
        }

        RenderSystem.popMatrix();
    }

    public void prepareMobModel(T livingEntity, float f, float g, float h) {
        this.swimAmount = livingEntity.getSwimAmount(h);
        this.itemUseTicks = (float)livingEntity.getTicksUsingItem();
        super.prepareMobModel(livingEntity, f, g, h);
    }

    public void setupAnim(T livingEntity, float f, float g, float h, float i, float j, float k) {
        boolean bl = livingEntity.getFallFlyingTicks() > 4;
        boolean bl2 = livingEntity.isVisuallySwimming();
        this.head.yRot = i * 0.017453292F;
        if (bl) {
            this.head.xRot = -0.7853982F;
        } else if (this.swimAmount > 0.0F) {
            if (bl2) {
                this.head.xRot = this.rotlerpRad(this.head.xRot, -0.7853982F, this.swimAmount);
            } else {
                this.head.xRot = this.rotlerpRad(this.head.xRot, j * 0.017453292F, this.swimAmount);
            }
        } else {
            this.head.xRot = j * 0.017453292F;
        }

        this.body.yRot = 0.0F;
        this.rightArm.z = 0.0F;
        this.rightArm.x = -5.0F;
        this.leftArm.z = 0.0F;
        this.leftArm.x = 5.0F;
        float l = 1.0F;
        if (bl) {
            l = (float)livingEntity.getDeltaMovement().lengthSqr();
            l /= 0.2F;
            l *= l * l;
        }

        if (l < 1.0F) {
            l = 1.0F;
        }

        this.rightArm.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * 2.0F * g * 0.5F / l;
        this.leftArm.xRot = Mth.cos(f * 0.6662F) * 2.0F * g * 0.5F / l;
        this.rightArm.zRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightLeg.xRot = Mth.cos(f * 0.6662F) * 1.4F * g / l;
        this.leftLeg.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * 1.4F * g / l;
        this.rightLeg.yRot = 0.0F;
        this.leftLeg.yRot = 0.0F;
        this.rightLeg.zRot = 0.0F;
        this.leftLeg.zRot = 0.0F;
        ModelPart var10000;
        if (this.riding) {
            var10000 = this.rightArm;
            var10000.xRot += -0.62831855F;
            var10000 = this.leftArm;
            var10000.xRot += -0.62831855F;
            this.rightLeg.xRot = -1.4137167F;
            this.rightLeg.yRot = 0.31415927F;
            this.rightLeg.zRot = 0.07853982F;
            this.leftLeg.xRot = -1.4137167F;
            this.leftLeg.yRot = -0.31415927F;
            this.leftLeg.zRot = -0.07853982F;
        }

        this.rightArm.yRot = 0.0F;
        this.rightArm.zRot = 0.0F;
        switch (this.leftArmPose) {
            case EMPTY:
                this.leftArm.yRot = 0.0F;
                break;
            case BLOCK:
                this.leftArm.xRot = this.leftArm.xRot * 0.5F - 0.9424779F;
                this.leftArm.yRot = 0.5235988F;
                break;
            case ITEM:
                this.leftArm.xRot = this.leftArm.xRot * 0.5F - 0.31415927F;
                this.leftArm.yRot = 0.0F;
        }

        switch (this.rightArmPose) {
            case EMPTY:
                this.rightArm.yRot = 0.0F;
                break;
            case BLOCK:
                this.rightArm.xRot = this.rightArm.xRot * 0.5F - 0.9424779F;
                this.rightArm.yRot = -0.5235988F;
                break;
            case ITEM:
                this.rightArm.xRot = this.rightArm.xRot * 0.5F - 0.31415927F;
                this.rightArm.yRot = 0.0F;
                break;
            case THROW_SPEAR:
                this.rightArm.xRot = this.rightArm.xRot * 0.5F - 3.1415927F;
                this.rightArm.yRot = 0.0F;
        }

        if (this.leftArmPose == HumanoidModel.ArmPose.THROW_SPEAR && this.rightArmPose != HumanoidModel.ArmPose.BLOCK && this.rightArmPose != HumanoidModel.ArmPose.THROW_SPEAR && this.rightArmPose != HumanoidModel.ArmPose.BOW_AND_ARROW) {
            this.leftArm.xRot = this.leftArm.xRot * 0.5F - 3.1415927F;
            this.leftArm.yRot = 0.0F;
        }

        float t;
        float v;
        float x;
        if (this.attackTime > 0.0F) {
            HumanoidArm humanoidArm = this.getAttackArm(livingEntity);
            ModelPart modelPart = this.getArm(humanoidArm);
            t = this.attackTime;
            this.body.yRot = Mth.sin(Mth.sqrt(t) * 6.2831855F) * 0.2F;
            if (humanoidArm == HumanoidArm.LEFT) {
                var10000 = this.body;
                var10000.yRot *= -1.0F;
            }

            this.rightArm.z = Mth.sin(this.body.yRot) * 5.0F;
            this.rightArm.x = -Mth.cos(this.body.yRot) * 5.0F;
            this.leftArm.z = -Mth.sin(this.body.yRot) * 5.0F;
            this.leftArm.x = Mth.cos(this.body.yRot) * 5.0F;
            var10000 = this.rightArm;
            var10000.yRot += this.body.yRot;
            var10000 = this.leftArm;
            var10000.yRot += this.body.yRot;
            var10000 = this.leftArm;
            var10000.xRot += this.body.yRot;
            t = 1.0F - this.attackTime;
            t *= t;
            t *= t;
            t = 1.0F - t;
            v = Mth.sin(t * 3.1415927F);
            x = Mth.sin(this.attackTime * 3.1415927F) * -(this.head.xRot - 0.7F) * 0.75F;
            modelPart.xRot = (float)((double)modelPart.xRot - ((double)v * 1.2 + (double)x));
            modelPart.yRot += this.body.yRot * 2.0F;
            modelPart.zRot += Mth.sin(this.attackTime * 3.1415927F) * -0.4F;
        }

        if (this.crouching) {
            this.body.xRot = 0.5F;
            var10000 = this.rightArm;
            var10000.xRot += 0.4F;
            var10000 = this.leftArm;
            var10000.xRot += 0.4F;
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 9.0F;
            this.leftLeg.y = 9.0F;
            this.head.y = 1.0F;
        } else {
            this.body.xRot = 0.0F;
            this.rightLeg.z = 0.1F;
            this.leftLeg.z = 0.1F;
            this.rightLeg.y = 12.0F;
            this.leftLeg.y = 12.0F;
            this.head.y = 0.0F;
        }

        var10000 = this.rightArm;
        var10000.zRot += Mth.cos(h * 0.09F) * 0.05F + 0.05F;
        var10000 = this.leftArm;
        var10000.zRot -= Mth.cos(h * 0.09F) * 0.05F + 0.05F;
        var10000 = this.rightArm;
        var10000.xRot += Mth.sin(h * 0.067F) * 0.05F;
        var10000 = this.leftArm;
        var10000.xRot -= Mth.sin(h * 0.067F) * 0.05F;
        if (this.rightArmPose == HumanoidModel.ArmPose.BOW_AND_ARROW) {
            this.rightArm.yRot = -0.1F + this.head.yRot;
            this.leftArm.yRot = 0.1F + this.head.yRot + 0.4F;
            this.rightArm.xRot = -1.5707964F + this.head.xRot;
            this.leftArm.xRot = -1.5707964F + this.head.xRot;
        } else if (this.leftArmPose == HumanoidModel.ArmPose.BOW_AND_ARROW && this.rightArmPose != HumanoidModel.ArmPose.THROW_SPEAR && this.rightArmPose != HumanoidModel.ArmPose.BLOCK) {
            this.rightArm.yRot = -0.1F + this.head.yRot - 0.4F;
            this.leftArm.yRot = 0.1F + this.head.yRot;
            this.rightArm.xRot = -1.5707964F + this.head.xRot;
            this.leftArm.xRot = -1.5707964F + this.head.xRot;
        }

        float p = (float)CrossbowItem.getChargeDuration(livingEntity.getUseItem());
        float s;
        if (this.rightArmPose == HumanoidModel.ArmPose.CROSSBOW_CHARGE) {
            this.rightArm.yRot = -0.8F;
            this.rightArm.xRot = -0.97079635F;
            this.leftArm.xRot = -0.97079635F;
            s = Mth.clamp(this.itemUseTicks, 0.0F, p);
            this.leftArm.yRot = Mth.lerp(s / p, 0.4F, 0.85F);
            this.leftArm.xRot = Mth.lerp(s / p, this.leftArm.xRot, -1.5707964F);
        } else if (this.leftArmPose == HumanoidModel.ArmPose.CROSSBOW_CHARGE) {
            this.leftArm.yRot = 0.8F;
            this.rightArm.xRot = -0.97079635F;
            this.leftArm.xRot = -0.97079635F;
            s = Mth.clamp(this.itemUseTicks, 0.0F, p);
            this.rightArm.yRot = Mth.lerp(s / p, -0.4F, -0.85F);
            this.rightArm.xRot = Mth.lerp(s / p, this.rightArm.xRot, -1.5707964F);
        }

        if (this.rightArmPose == HumanoidModel.ArmPose.CROSSBOW_HOLD && this.attackTime <= 0.0F) {
            this.rightArm.yRot = -0.3F + this.head.yRot;
            this.leftArm.yRot = 0.6F + this.head.yRot;
            this.rightArm.xRot = -1.5707964F + this.head.xRot + 0.1F;
            this.leftArm.xRot = -1.5F + this.head.xRot;
        } else if (this.leftArmPose == HumanoidModel.ArmPose.CROSSBOW_HOLD) {
            this.rightArm.yRot = -0.6F + this.head.yRot;
            this.leftArm.yRot = 0.3F + this.head.yRot;
            this.rightArm.xRot = -1.5F + this.head.xRot;
            this.leftArm.xRot = -1.5707964F + this.head.xRot + 0.1F;
        }

        if (this.swimAmount > 0.0F) {
            s = f % 26.0F;
            t = this.attackTime > 0.0F ? 0.0F : this.swimAmount;
            if (s < 14.0F) {
                this.leftArm.xRot = this.rotlerpRad(this.leftArm.xRot, 0.0F, this.swimAmount);
                this.rightArm.xRot = Mth.lerp(t, this.rightArm.xRot, 0.0F);
                this.leftArm.yRot = this.rotlerpRad(this.leftArm.yRot, 3.1415927F, this.swimAmount);
                this.rightArm.yRot = Mth.lerp(t, this.rightArm.yRot, 3.1415927F);
                this.leftArm.zRot = this.rotlerpRad(this.leftArm.zRot, 3.1415927F + 1.8707964F * this.quadraticArmUpdate(s) / this.quadraticArmUpdate(14.0F), this.swimAmount);
                this.rightArm.zRot = Mth.lerp(t, this.rightArm.zRot, 3.1415927F - 1.8707964F * this.quadraticArmUpdate(s) / this.quadraticArmUpdate(14.0F));
            } else if (s >= 14.0F && s < 22.0F) {
                v = (s - 14.0F) / 8.0F;
                this.leftArm.xRot = this.rotlerpRad(this.leftArm.xRot, 1.5707964F * v, this.swimAmount);
                this.rightArm.xRot = Mth.lerp(t, this.rightArm.xRot, 1.5707964F * v);
                this.leftArm.yRot = this.rotlerpRad(this.leftArm.yRot, 3.1415927F, this.swimAmount);
                this.rightArm.yRot = Mth.lerp(t, this.rightArm.yRot, 3.1415927F);
                this.leftArm.zRot = this.rotlerpRad(this.leftArm.zRot, 5.012389F - 1.8707964F * v, this.swimAmount);
                this.rightArm.zRot = Mth.lerp(t, this.rightArm.zRot, 1.2707963F + 1.8707964F * v);
            } else if (s >= 22.0F && s < 26.0F) {
                v = (s - 22.0F) / 4.0F;
                this.leftArm.xRot = this.rotlerpRad(this.leftArm.xRot, 1.5707964F - 1.5707964F * v, this.swimAmount);
                this.rightArm.xRot = Mth.lerp(t, this.rightArm.xRot, 1.5707964F - 1.5707964F * v);
                this.leftArm.yRot = this.rotlerpRad(this.leftArm.yRot, 3.1415927F, this.swimAmount);
                this.rightArm.yRot = Mth.lerp(t, this.rightArm.yRot, 3.1415927F);
                this.leftArm.zRot = this.rotlerpRad(this.leftArm.zRot, 3.1415927F, this.swimAmount);
                this.rightArm.zRot = Mth.lerp(t, this.rightArm.zRot, 3.1415927F);
            }

            v = 0.3F;
            x = 0.33333334F;
            this.leftLeg.xRot = Mth.lerp(this.swimAmount, this.leftLeg.xRot, 0.3F * Mth.cos(f * 0.33333334F + 3.1415927F));
            this.rightLeg.xRot = Mth.lerp(this.swimAmount, this.rightLeg.xRot, 0.3F * Mth.cos(f * 0.33333334F));
        }

        this.hat.copyFrom(this.head);
    }

    protected float rotlerpRad(float f, float g, float h) {
        float i = (g - f) % 6.2831855F;
        if (i < -3.1415927F) {
            i += 6.2831855F;
        }

        if (i >= 3.1415927F) {
            i -= 6.2831855F;
        }

        return f + h * i;
    }

    private float quadraticArmUpdate(float f) {
        return -65.0F * f + f * f;
    }

    public void copyPropertiesTo(HumanoidModel<T> humanoidModel) {
        super.copyPropertiesTo(humanoidModel);
        humanoidModel.leftArmPose = this.leftArmPose;
        humanoidModel.rightArmPose = this.rightArmPose;
        humanoidModel.crouching = this.crouching;
    }

    public void setAllVisible(boolean bl) {
        this.head.visible = bl;
        this.hat.visible = bl;
        this.body.visible = bl;
        this.rightArm.visible = bl;
        this.leftArm.visible = bl;
        this.rightLeg.visible = bl;
        this.leftLeg.visible = bl;
    }

    public void translateToHand(float f, HumanoidArm humanoidArm) {
        this.getArm(humanoidArm).translateTo(f);
    }

    protected ModelPart getArm(HumanoidArm humanoidArm) {
        return humanoidArm == HumanoidArm.LEFT ? this.leftArm : this.rightArm;
    }

    public ModelPart getHead() {
        return this.head;
    }

    protected HumanoidArm getAttackArm(T livingEntity) {
        HumanoidArm humanoidArm = livingEntity.getMainArm();
        return livingEntity.swingingArm == InteractionHand.MAIN_HAND ? humanoidArm : humanoidArm.getOpposite();
    }

    @Environment(EnvType.CLIENT)
    public static enum ArmPose {
        EMPTY,
        ITEM,
        BLOCK,
        BOW_AND_ARROW,
        THROW_SPEAR,
        CROSSBOW_CHARGE,
        CROSSBOW_HOLD;
    }
}

