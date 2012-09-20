package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfModel extends Model {
    public ModelPart head;
    public ModelPart body;
    public ModelPart backRightLeg;
    public ModelPart backLeftLeg;
    public ModelPart frontRightLeg;
    public ModelPart frontLeftLeg;
    ModelPart tail;
    ModelPart neck;

    public WolfModel() {
        float var1 = 0.0F;
        float var2 = 13.5F;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-3.0F, -3.0F, -2.0F, 6, 6, 4, var1);
        this.head.setPos(-1.0F, var2, -7.0F);
        this.body = new ModelPart(this, 18, 14);
        this.body.addBox(-4.0F, -2.0F, -3.0F, 6, 9, 6, var1);
        this.body.setPos(0.0F, 14.0F, 2.0F);
        this.neck = new ModelPart(this, 21, 0);
        this.neck.addBox(-4.0F, -3.0F, -3.0F, 8, 6, 7, var1);
        this.neck.setPos(-1.0F, 14.0F, 2.0F);
        this.backRightLeg = new ModelPart(this, 0, 18);
        this.backRightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.backRightLeg.setPos(-2.5F, 16.0F, 7.0F);
        this.backLeftLeg = new ModelPart(this, 0, 18);
        this.backLeftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.backLeftLeg.setPos(0.5F, 16.0F, 7.0F);
        this.frontRightLeg = new ModelPart(this, 0, 18);
        this.frontRightLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.frontRightLeg.setPos(-2.5F, 16.0F, -4.0F);
        this.frontLeftLeg = new ModelPart(this, 0, 18);
        this.frontLeftLeg.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.frontLeftLeg.setPos(0.5F, 16.0F, -4.0F);
        this.tail = new ModelPart(this, 9, 18);
        this.tail.addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.tail.setPos(-1.0F, 12.0F, 8.0F);
        this.head.setTextureCoords(16, 14).addBox(-3.0F, -5.0F, 0.0F, 2, 2, 1, var1);
        this.head.setTextureCoords(16, 14).addBox(1.0F, -5.0F, 0.0F, 2, 2, 1, var1);
        this.head.setTextureCoords(0, 10).addBox(-1.5F, 0.0F, -5.0F, 3, 3, 4, var1);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.render(var1, var2, var3, var4, var5, var6, var7);
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        if (this.isBaby) {
            float var8 = 2.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 5.0F * var7, 2.0F * var7);
            this.head.renderForceTransform(var7);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GL11.glTranslatef(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.backRightLeg.render(var7);
            this.backLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
            this.tail.renderForceTransform(var7);
            this.neck.render(var7);
            GL11.glPopMatrix();
        } else {
            this.head.renderForceTransform(var7);
            this.body.render(var7);
            this.backRightLeg.render(var7);
            this.backLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
            this.tail.renderForceTransform(var7);
            this.neck.render(var7);
        }
    }

    @Override
    public void prepare(MobEntity var1, float var2, float var3, float var4) {
        WolfEntity var5 = (WolfEntity)var1;
        if (var5.isAngry()) {
            this.tail.rotationY = 0.0F;
        } else {
            this.tail.rotationY = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
        }

        if (var5.isSitting()) {
            this.neck.setPos(-1.0F, 16.0F, -3.0F);
            this.neck.rotationX = (float) (Math.PI * 2.0 / 5.0);
            this.neck.rotationY = 0.0F;
            this.body.setPos(0.0F, 18.0F, 0.0F);
            this.body.rotationX = (float) (Math.PI / 4);
            this.tail.setPos(-1.0F, 21.0F, 6.0F);
            this.backRightLeg.setPos(-2.5F, 22.0F, 2.0F);
            this.backRightLeg.rotationX = (float) (Math.PI * 3.0 / 2.0);
            this.backLeftLeg.setPos(0.5F, 22.0F, 2.0F);
            this.backLeftLeg.rotationX = (float) (Math.PI * 3.0 / 2.0);
            this.frontRightLeg.rotationX = 5.811947F;
            this.frontRightLeg.setPos(-2.49F, 17.0F, -4.0F);
            this.frontLeftLeg.rotationX = 5.811947F;
            this.frontLeftLeg.setPos(0.51F, 17.0F, -4.0F);
        } else {
            this.body.setPos(0.0F, 14.0F, 2.0F);
            this.body.rotationX = (float) (Math.PI / 2);
            this.neck.setPos(-1.0F, 14.0F, -3.0F);
            this.neck.rotationX = this.body.rotationX;
            this.tail.setPos(-1.0F, 12.0F, 8.0F);
            this.backRightLeg.setPos(-2.5F, 16.0F, 7.0F);
            this.backLeftLeg.setPos(0.5F, 16.0F, 7.0F);
            this.frontRightLeg.setPos(-2.5F, 16.0F, -4.0F);
            this.frontLeftLeg.setPos(0.5F, 16.0F, -4.0F);
            this.backRightLeg.rotationX = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
            this.backLeftLeg.rotationX = MathHelper.cos(var2 * 0.6662F + (float) Math.PI) * 1.4F * var3;
            this.frontRightLeg.rotationX = MathHelper.cos(var2 * 0.6662F + (float) Math.PI) * 1.4F * var3;
            this.frontLeftLeg.rotationX = MathHelper.cos(var2 * 0.6662F) * 1.4F * var3;
        }

        this.head.rotationZ = var5.getHeadRollAngle(var4) + var5.getShakeAngle(var4, 0.0F);
        this.neck.rotationZ = var5.getShakeAngle(var4, -0.08F);
        this.body.rotationZ = var5.getShakeAngle(var4, -0.16F);
        this.tail.rotationZ = var5.getShakeAngle(var4, -0.2F);
        if (var5.isWet()) {
            float var6 = var5.getBrightness(var4) * var5.getShakeProgress(var4);
            GL11.glColor3f(var6, var6, var6);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.tail.rotationX = var3;
    }
}

