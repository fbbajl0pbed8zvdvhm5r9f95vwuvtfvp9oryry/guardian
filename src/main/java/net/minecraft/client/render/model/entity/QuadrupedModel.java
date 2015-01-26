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

    public QuadrupedModel(int i, float f) {
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -4.0F, -8.0F, 8, 8, 8, f);
        this.head.setPos(0.0F, 18 - i, -6.0F);
        this.body = new ModelPart(this, 28, 8);
        this.body.addBox(-5.0F, -10.0F, -7.0F, 10, 16, 8, f);
        this.body.setPos(0.0F, 17 - i, 2.0F);
        this.backRightLeg = new ModelPart(this, 0, 16);
        this.backRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        this.backRightLeg.setPos(-3.0F, 24 - i, 7.0F);
        this.backLeftLeg = new ModelPart(this, 0, 16);
        this.backLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        this.backLeftLeg.setPos(3.0F, 24 - i, 7.0F);
        this.frontRightLeg = new ModelPart(this, 0, 16);
        this.frontRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        this.frontRightLeg.setPos(-3.0F, 24 - i, -5.0F);
        this.frontLeftLeg = new ModelPart(this, 0, 16);
        this.frontLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, i, 4, f);
        this.frontLeftLeg.setPos(3.0F, 24 - i, -5.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, this.babyHeadHeightOffset * k, this.babyHeadOffset * k);
            this.head.render(k);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / l, 1.0F / l, 1.0F / l);
            GlStateManager.translatef(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
            GlStateManager.popMatrix();
        } else {
            this.head.render(k);
            this.body.render(k);
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = 180.0F / (float)Math.PI;
        this.head.rotationX = j / (180.0F / (float)Math.PI);
        this.head.rotationY = i / (180.0F / (float)Math.PI);
        this.body.rotationX = (float) (Math.PI / 2);
        this.backRightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.backLeftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.frontRightLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.frontLeftLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
    }
}

