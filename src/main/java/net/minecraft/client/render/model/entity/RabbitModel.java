package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class RabbitModel extends Model {
    ModelPart backLeftLeg;
    ModelPart backRightLeg;
    ModelPart leftHaunch;
    ModelPart rightHaunch;
    ModelPart body;
    ModelPart frontLeftLeg;
    ModelPart frontRightLeg;
    ModelPart head;
    ModelPart rightEar;
    ModelPart leftEar;
    ModelPart tail;
    ModelPart nose;
    private float jumpRotation = 0.0F;
    private float f_49623721 = 0.0F;

    public RabbitModel() {
        this.setTexturePos("head.main", 0, 0);
        this.setTexturePos("head.nose", 0, 24);
        this.setTexturePos("head.ear1", 0, 10);
        this.setTexturePos("head.ear2", 6, 10);
        this.backLeftLeg = new ModelPart(this, 26, 24);
        this.backLeftLeg.addBox(-1.0F, 5.5F, -3.7F, 2, 1, 7);
        this.backLeftLeg.setPos(3.0F, 17.5F, 3.7F);
        this.backLeftLeg.flipped = true;
        this.setRotation(this.backLeftLeg, 0.0F, 0.0F, 0.0F);
        this.backRightLeg = new ModelPart(this, 8, 24);
        this.backRightLeg.addBox(-1.0F, 5.5F, -3.7F, 2, 1, 7);
        this.backRightLeg.setPos(-3.0F, 17.5F, 3.7F);
        this.backRightLeg.flipped = true;
        this.setRotation(this.backRightLeg, 0.0F, 0.0F, 0.0F);
        this.leftHaunch = new ModelPart(this, 30, 15);
        this.leftHaunch.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 5);
        this.leftHaunch.setPos(3.0F, 17.5F, 3.7F);
        this.leftHaunch.flipped = true;
        this.setRotation(this.leftHaunch, (float) (-Math.PI / 9), 0.0F, 0.0F);
        this.rightHaunch = new ModelPart(this, 16, 15);
        this.rightHaunch.addBox(-1.0F, 0.0F, 0.0F, 2, 4, 5);
        this.rightHaunch.setPos(-3.0F, 17.5F, 3.7F);
        this.rightHaunch.flipped = true;
        this.setRotation(this.rightHaunch, (float) (-Math.PI / 9), 0.0F, 0.0F);
        this.body = new ModelPart(this, 0, 0);
        this.body.addBox(-3.0F, -2.0F, -10.0F, 6, 5, 10);
        this.body.setPos(0.0F, 19.0F, 8.0F);
        this.body.flipped = true;
        this.setRotation(this.body, (float) (-Math.PI / 9), 0.0F, 0.0F);
        this.frontLeftLeg = new ModelPart(this, 8, 15);
        this.frontLeftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2);
        this.frontLeftLeg.setPos(3.0F, 17.0F, -1.0F);
        this.frontLeftLeg.flipped = true;
        this.setRotation(this.frontLeftLeg, (float) (-Math.PI / 18), 0.0F, 0.0F);
        this.frontRightLeg = new ModelPart(this, 0, 15);
        this.frontRightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 7, 2);
        this.frontRightLeg.setPos(-3.0F, 17.0F, -1.0F);
        this.frontRightLeg.flipped = true;
        this.setRotation(this.frontRightLeg, (float) (-Math.PI / 18), 0.0F, 0.0F);
        this.head = new ModelPart(this, 32, 0);
        this.head.addBox(-2.5F, -4.0F, -5.0F, 5, 4, 5);
        this.head.setPos(0.0F, 16.0F, -1.0F);
        this.head.flipped = true;
        this.setRotation(this.head, 0.0F, 0.0F, 0.0F);
        this.rightEar = new ModelPart(this, 52, 0);
        this.rightEar.addBox(-2.5F, -9.0F, -1.0F, 2, 5, 1);
        this.rightEar.setPos(0.0F, 16.0F, -1.0F);
        this.rightEar.flipped = true;
        this.setRotation(this.rightEar, 0.0F, (float) (-Math.PI / 12), 0.0F);
        this.leftEar = new ModelPart(this, 58, 0);
        this.leftEar.addBox(0.5F, -9.0F, -1.0F, 2, 5, 1);
        this.leftEar.setPos(0.0F, 16.0F, -1.0F);
        this.leftEar.flipped = true;
        this.setRotation(this.leftEar, 0.0F, (float) (Math.PI / 12), 0.0F);
        this.tail = new ModelPart(this, 52, 6);
        this.tail.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 2);
        this.tail.setPos(0.0F, 20.0F, 7.0F);
        this.tail.flipped = true;
        this.setRotation(this.tail, -0.3490659F, 0.0F, 0.0F);
        this.nose = new ModelPart(this, 32, 9);
        this.nose.addBox(-0.5F, -2.5F, -5.5F, 1, 1, 1);
        this.nose.setPos(0.0F, 16.0F, -1.0F);
        this.nose.flipped = true;
        this.setRotation(this.nose, 0.0F, 0.0F, 0.0F);
    }

    private void setRotation(ModelPart var1, float var2, float var3, float var4) {
        var1.rotationX = var2;
        var1.rotationY = var3;
        var1.rotationZ = var4;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 5.0F * var7, 2.0F * var7);
            this.head.render(var7);
            this.leftEar.render(var7);
            this.rightEar.render(var7);
            this.nose.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.backLeftLeg.render(var7);
            this.backRightLeg.render(var7);
            this.leftHaunch.render(var7);
            this.rightHaunch.render(var7);
            this.body.render(var7);
            this.frontLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.tail.render(var7);
            GlStateManager.popMatrix();
        } else {
            this.backLeftLeg.render(var7);
            this.backRightLeg.render(var7);
            this.leftHaunch.render(var7);
            this.rightHaunch.render(var7);
            this.body.render(var7);
            this.frontLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.head.render(var7);
            this.rightEar.render(var7);
            this.leftEar.render(var7);
            this.tail.render(var7);
            this.nose.render(var7);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = var3 - var7.ticks;
        RabbitEntity var9 = (RabbitEntity)var7;
        this.nose.rotationX = this.head.rotationX = this.rightEar.rotationX = this.leftEar.rotationX = var5 * (float) (Math.PI / 180.0);
        this.nose.rotationY = this.head.rotationY = var4 * (float) (Math.PI / 180.0);
        this.rightEar.rotationY = this.nose.rotationY - (float) (Math.PI / 12);
        this.leftEar.rotationY = this.nose.rotationY + (float) (Math.PI / 12);
        this.jumpRotation = MathHelper.sin(var9.getJumpCompletion(var8) * (float) Math.PI);
        this.leftHaunch.rotationX = this.rightHaunch.rotationX = (this.jumpRotation * 50.0F - 21.0F) * (float) (Math.PI / 180.0);
        this.backLeftLeg.rotationX = this.backRightLeg.rotationX = this.jumpRotation * 50.0F * (float) (Math.PI / 180.0);
        this.frontLeftLeg.rotationX = this.frontRightLeg.rotationX = (this.jumpRotation * -40.0F - 11.0F) * (float) (Math.PI / 180.0);
    }

    @Override
    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
    }
}

