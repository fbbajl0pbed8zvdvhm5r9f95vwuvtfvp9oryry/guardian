package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;
import net.minecraft.unmapped.C_24501543;
import net.minecraft.unmapped.C_72915612;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class IllagerModel<T extends IllagerEntity> extends Model<T> implements C_24501543, C_72915612 {
    protected final ModelPart head;
    private final ModelPart hat;
    protected final ModelPart body;
    protected final ModelPart arms;
    protected final ModelPart rightLeg;
    protected final ModelPart leftLeg;
    private final ModelPart nose;
    protected final ModelPart rightArm;
    protected final ModelPart leftArm;
    private float f_14665581;

    public IllagerModel(float f, float g, int i, int j) {
        this.head = new ModelPart(this).setTextureSize(i, j);
        this.head.setPos(0.0F, 0.0F + g, 0.0F);
        this.head.setTextureCoords(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f);
        this.hat = new ModelPart(this, 32, 0).setTextureSize(i, j);
        this.hat.addBox(-4.0F, -10.0F, -4.0F, 8, 12, 8, f + 0.45F);
        this.head.addChild(this.hat);
        this.hat.visible = false;
        this.nose = new ModelPart(this).setTextureSize(i, j);
        this.nose.setPos(0.0F, g - 2.0F, 0.0F);
        this.nose.setTextureCoords(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2, 4, 2, f);
        this.head.addChild(this.nose);
        this.body = new ModelPart(this).setTextureSize(i, j);
        this.body.setPos(0.0F, 0.0F + g, 0.0F);
        this.body.setTextureCoords(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6, f);
        this.body.setTextureCoords(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8, 18, 6, f + 0.5F);
        this.arms = new ModelPart(this).setTextureSize(i, j);
        this.arms.setPos(0.0F, 0.0F + g + 2.0F, 0.0F);
        this.arms.setTextureCoords(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4, 8, 4, f);
        ModelPart modelPart = new ModelPart(this, 44, 22).setTextureSize(i, j);
        modelPart.flipped = true;
        modelPart.addBox(4.0F, -2.0F, -2.0F, 4, 8, 4, f);
        this.arms.addChild(modelPart);
        this.arms.setTextureCoords(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8, 4, 4, f);
        this.rightLeg = new ModelPart(this, 0, 22).setTextureSize(i, j);
        this.rightLeg.setPos(-2.0F, 12.0F + g, 0.0F);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.leftLeg = new ModelPart(this, 0, 22).setTextureSize(i, j);
        this.leftLeg.flipped = true;
        this.leftLeg.setPos(2.0F, 12.0F + g, 0.0F);
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.rightArm = new ModelPart(this, 40, 46).setTextureSize(i, j);
        this.rightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, f);
        this.rightArm.setPos(-5.0F, 2.0F + g, 0.0F);
        this.leftArm = new ModelPart(this, 40, 46).setTextureSize(i, j);
        this.leftArm.flipped = true;
        this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, f);
        this.leftArm.setPos(5.0F, 2.0F + g, 0.0F);
    }

    public void render(T illagerEntity, float f, float g, float h, float i, float j, float k) {
        this.setup(illagerEntity, f, g, h, i, j, k);
        this.head.render(k);
        this.body.render(k);
        this.rightLeg.render(k);
        this.leftLeg.render(k);
        if (illagerEntity.getArmPosition() == IllagerEntity.ArmPosition.CROSSED) {
            this.arms.render(k);
        } else {
            this.rightArm.render(k);
            this.leftArm.render(k);
        }
    }

    public void setup(T illagerEntity, float f, float g, float h, float i, float j, float k) {
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.arms.y = 3.0F;
        this.arms.z = -1.0F;
        this.arms.rotationX = -0.75F;
        if (this.riding) {
            this.rightArm.rotationX = (float) (-Math.PI / 5);
            this.rightArm.rotationY = 0.0F;
            this.rightArm.rotationZ = 0.0F;
            this.leftArm.rotationX = (float) (-Math.PI / 5);
            this.leftArm.rotationY = 0.0F;
            this.leftArm.rotationZ = 0.0F;
            this.rightLeg.rotationX = -1.4137167F;
            this.rightLeg.rotationY = (float) (Math.PI / 10);
            this.rightLeg.rotationZ = 0.07853982F;
            this.leftLeg.rotationX = -1.4137167F;
            this.leftLeg.rotationY = (float) (-Math.PI / 10);
            this.leftLeg.rotationZ = -0.07853982F;
        } else {
            this.rightArm.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 2.0F * g * 0.5F;
            this.rightArm.rotationY = 0.0F;
            this.rightArm.rotationZ = 0.0F;
            this.leftArm.rotationX = MathHelper.cos(f * 0.6662F) * 2.0F * g * 0.5F;
            this.leftArm.rotationY = 0.0F;
            this.leftArm.rotationZ = 0.0F;
            this.rightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g * 0.5F;
            this.rightLeg.rotationY = 0.0F;
            this.rightLeg.rotationZ = 0.0F;
            this.leftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g * 0.5F;
            this.leftLeg.rotationY = 0.0F;
            this.leftLeg.rotationZ = 0.0F;
        }

        IllagerEntity.ArmPosition armPosition = illagerEntity.getArmPosition();
        if (armPosition == IllagerEntity.ArmPosition.ATTACKING) {
            float l = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI);
            float m = MathHelper.sin((1.0F - (1.0F - this.attackAnimationProgress) * (1.0F - this.attackAnimationProgress)) * (float) Math.PI);
            this.rightArm.rotationZ = 0.0F;
            this.leftArm.rotationZ = 0.0F;
            this.rightArm.rotationY = (float) (Math.PI / 20);
            this.leftArm.rotationY = (float) (-Math.PI / 20);
            if (illagerEntity.getMainArm() == Arm.RIGHT) {
                this.rightArm.rotationX = -1.8849558F + MathHelper.cos(h * 0.09F) * 0.15F;
                this.leftArm.rotationX = -0.0F + MathHelper.cos(h * 0.19F) * 0.5F;
                this.rightArm.rotationX += l * 2.2F - m * 0.4F;
                this.leftArm.rotationX += l * 1.2F - m * 0.4F;
            } else {
                this.rightArm.rotationX = -0.0F + MathHelper.cos(h * 0.19F) * 0.5F;
                this.leftArm.rotationX = -1.8849558F + MathHelper.cos(h * 0.09F) * 0.15F;
                this.rightArm.rotationX += l * 1.2F - m * 0.4F;
                this.leftArm.rotationX += l * 2.2F - m * 0.4F;
            }

            this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
            this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(h * 0.09F) * 0.05F + 0.05F);
            this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(h * 0.067F) * 0.05F;
            this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(h * 0.067F) * 0.05F;
        } else if (armPosition == IllagerEntity.ArmPosition.SPELLCASTING) {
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
        } else if (armPosition == IllagerEntity.ArmPosition.BOW_AND_ARROW) {
            this.rightArm.rotationY = -0.1F + this.head.rotationY;
            this.rightArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX;
            this.leftArm.rotationX = -0.9424779F + this.head.rotationX;
            this.leftArm.rotationY = this.head.rotationY - 0.4F;
            this.leftArm.rotationZ = (float) (Math.PI / 2);
        } else if (armPosition == IllagerEntity.ArmPosition.CROSSBOW_HOLD) {
            this.rightArm.rotationY = -0.3F + this.head.rotationY;
            this.leftArm.rotationY = 0.6F + this.head.rotationY;
            this.rightArm.rotationX = (float) (-Math.PI / 2) + this.head.rotationX + 0.1F;
            this.leftArm.rotationX = -1.5F + this.head.rotationX;
        } else if (armPosition == IllagerEntity.ArmPosition.CROSSBOW_CHARGE) {
            this.rightArm.rotationY = -0.8F;
            this.rightArm.rotationX = -0.97079635F;
            this.leftArm.rotationX = -0.97079635F;
            float n = MathHelper.clamp(this.f_14665581, 0.0F, 25.0F);
            this.leftArm.rotationY = MathHelper.m_59757993(n / 25.0F, 0.4F, 0.85F);
            this.leftArm.rotationX = MathHelper.m_59757993(n / 25.0F, this.leftArm.rotationX, (float) (-Math.PI / 2));
        } else if (armPosition == IllagerEntity.ArmPosition.CELEBRATING) {
            this.rightArm.z = 0.0F;
            this.rightArm.x = -5.0F;
            this.rightArm.rotationX = MathHelper.cos(h * 0.6662F) * 0.05F;
            this.rightArm.rotationZ = 2.670354F;
            this.rightArm.rotationY = 0.0F;
            this.leftArm.z = 0.0F;
            this.leftArm.x = 5.0F;
            this.leftArm.rotationX = MathHelper.cos(h * 0.6662F) * 0.05F;
            this.leftArm.rotationZ = (float) (-Math.PI * 3.0 / 4.0);
            this.leftArm.rotationY = 0.0F;
        }
    }

    public void prepare(T illagerEntity, float f, float g, float h) {
        this.f_14665581 = illagerEntity.getTicksUsingItem();
        super.prepare(illagerEntity, f, g, h);
    }

    private ModelPart getArmModel(Arm arm) {
        return arm == Arm.LEFT ? this.leftArm : this.rightArm;
    }

    public ModelPart getHat() {
        return this.hat;
    }

    @Override
    public ModelPart m_31005909() {
        return this.head;
    }

    @Override
    public void translateArm(float f, Arm arm) {
        this.getArmModel(arm).transform(0.0625F);
    }
}

