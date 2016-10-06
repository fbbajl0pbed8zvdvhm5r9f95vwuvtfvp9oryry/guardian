package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class IllagerModel extends Model {
    public ModelPart head;
    public ModelPart body;
    public ModelPart arms;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public ModelPart nose;
    public ModelPart rightArm;
    public ModelPart leftArm;

    public IllagerModel(float f, float g, int i, int j) {
        this.head = new ModelPart(this).setTextureSize(i, j);
        this.head.setPos(0.0F, 0.0F + g, 0.0F);
        this.head.setTextureCoords(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f);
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
        this.arms.setTextureCoords(44, 22).addBox(4.0F, -2.0F, -2.0F, 4, 8, 4, f);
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

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.head.render(k);
        this.body.render(k);
        this.rightLeg.render(k);
        this.leftLeg.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.arms.y = 3.0F;
        this.arms.z = -1.0F;
        this.arms.rotationX = -0.75F;
        this.rightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g * 0.5F;
        this.leftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g * 0.5F;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
    }

    public ModelPart getArmModel(Arm arm) {
        return arm == Arm.LEFT ? this.leftArm : this.rightArm;
    }
}

