package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class QuadrupedModel extends Model {
    public ModelPart head;
    public ModelPart body;
    public ModelPart backRightLeg;
    public ModelPart backLeftLeg;
    public ModelPart frontRightLeg;
    public ModelPart frontLeftLeg;
    protected float babyHeadHeightOffset = 8.0F;
    protected float babyHeadOffset = 4.0F;

    public QuadrupedModel(int var1, float var2) {
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 8, var2);
        this.head.setPos(0.0F, 18 - var1, -6.0F);
        this.body = new ModelPart(this, 28, 8);
        this.body.addBox(-5.0F, -10.0F, -7.0F, 10, 16, 8, var2);
        this.body.setPos(0.0F, 17 - var1, 2.0F);
        this.backRightLeg = new ModelPart(this, 0, 16);
        this.backRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.backRightLeg.setPos(-3.0F, 24 - var1, 7.0F);
        this.backLeftLeg = new ModelPart(this, 0, 16);
        this.backLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.backLeftLeg.setPos(3.0F, 24 - var1, 7.0F);
        this.frontRightLeg = new ModelPart(this, 0, 16);
        this.frontRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.frontRightLeg.setPos(-3.0F, 24 - var1, -5.0F);
        this.frontLeftLeg = new ModelPart(this, 0, 16);
        this.frontLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.frontLeftLeg.setPos(3.0F, 24 - var1, -5.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, this.babyHeadHeightOffset * var7, this.babyHeadOffset * var7);
            this.head.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.backRightLeg.render(var7);
            this.backLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
            GlStateManager.popMatrix();
        } else {
            this.head.render(var7);
            this.body.render(var7);
            this.backRightLeg.render(var7);
            this.backLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = 180.0F / (float)Math.PI;
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.body.rotationX = (float) (Math.PI / 2);
        this.backRightLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.backLeftLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.frontRightLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.frontLeftLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
    }
}

