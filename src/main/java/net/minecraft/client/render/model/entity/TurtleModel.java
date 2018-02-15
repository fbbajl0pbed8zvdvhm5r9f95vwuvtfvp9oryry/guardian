package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TurtleModel extends QuadrupedModel {
    private final ModelPart egg;

    public TurtleModel(float f) {
        super(12, f);
        this.textureWidth = 128;
        this.textureHeight = 64;
        this.head = new ModelPart(this, 3, 0);
        this.head.addBox(-3.0F, -1.0F, -3.0F, 6, 5, 6, 0.0F);
        this.head.setPos(0.0F, 19.0F, -10.0F);
        this.body = new ModelPart(this);
        this.body.setTextureCoords(7, 37).addBox(-9.5F, 3.0F, -10.0F, 19, 20, 6, 0.0F);
        this.body.setTextureCoords(31, 1).addBox(-5.5F, 3.0F, -13.0F, 11, 18, 3, 0.0F);
        this.body.setPos(0.0F, 11.0F, -10.0F);
        this.egg = new ModelPart(this);
        this.egg.setTextureCoords(70, 33).addBox(-4.5F, 3.0F, -14.0F, 9, 18, 1, 0.0F);
        this.egg.setPos(0.0F, 11.0F, -10.0F);
        int i = 1;
        this.backRightLeg = new ModelPart(this, 1, 23);
        this.backRightLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 1, 10, 0.0F);
        this.backRightLeg.setPos(-3.5F, 22.0F, 11.0F);
        this.backLeftLeg = new ModelPart(this, 1, 12);
        this.backLeftLeg.addBox(-2.0F, 0.0F, 0.0F, 4, 1, 10, 0.0F);
        this.backLeftLeg.setPos(3.5F, 22.0F, 11.0F);
        this.frontRightLeg = new ModelPart(this, 27, 30);
        this.frontRightLeg.addBox(-13.0F, 0.0F, -2.0F, 13, 1, 5, 0.0F);
        this.frontRightLeg.setPos(-5.0F, 21.0F, -4.0F);
        this.frontLeftLeg = new ModelPart(this, 27, 24);
        this.frontLeftLeg.addBox(0.0F, 0.0F, -2.0F, 13, 1, 5, 0.0F);
        this.frontLeftLeg.setPos(5.0F, 21.0F, -4.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        TurtleEntity turtleEntity = (TurtleEntity)entity;
        if (this.isBaby) {
            float l = 6.0F;
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.16666667F, 0.16666667F, 0.16666667F);
            GlStateManager.translatef(0.0F, 120.0F * k, 0.0F);
            this.head.render(k);
            this.body.render(k);
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
            GlStateManager.popMatrix();
        } else {
            GlStateManager.pushMatrix();
            if (turtleEntity.hasEgg()) {
                GlStateManager.translatef(0.0F, -0.08F, 0.0F);
            }

            this.head.render(k);
            this.body.render(k);
            GlStateManager.pushMatrix();
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            GlStateManager.popMatrix();
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
            if (turtleEntity.hasEgg()) {
                this.egg.render(k);
            }

            GlStateManager.popMatrix();
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        TurtleEntity turtleEntity = (TurtleEntity)entity;
        this.backRightLeg.rotationX = MathHelper.cos(f * 0.6662F * 0.6F) * 0.5F * g;
        this.backLeftLeg.rotationX = MathHelper.cos(f * 0.6662F * 0.6F + (float) Math.PI) * 0.5F * g;
        this.frontRightLeg.rotationZ = MathHelper.cos(f * 0.6662F * 0.6F + (float) Math.PI) * 0.5F * g;
        this.frontLeftLeg.rotationZ = MathHelper.cos(f * 0.6662F * 0.6F) * 0.5F * g;
        this.frontRightLeg.rotationX = 0.0F;
        this.frontLeftLeg.rotationX = 0.0F;
        this.frontRightLeg.rotationY = 0.0F;
        this.frontLeftLeg.rotationY = 0.0F;
        this.backRightLeg.rotationY = 0.0F;
        this.backLeftLeg.rotationY = 0.0F;
        this.egg.rotationX = (float) (Math.PI / 2);
        if (!turtleEntity.isInWater() && turtleEntity.onGround) {
            float l = turtleEntity.isDiggingSand() ? 4.0F : 1.0F;
            float m = turtleEntity.isDiggingSand() ? 2.0F : 1.0F;
            float n = 5.0F;
            this.frontRightLeg.rotationY = MathHelper.cos(l * f * 5.0F + (float) Math.PI) * 8.0F * g * m;
            this.frontRightLeg.rotationZ = 0.0F;
            this.frontLeftLeg.rotationY = MathHelper.cos(l * f * 5.0F) * 8.0F * g * m;
            this.frontLeftLeg.rotationZ = 0.0F;
            this.backRightLeg.rotationY = MathHelper.cos(f * 5.0F + (float) Math.PI) * 3.0F * g;
            this.backRightLeg.rotationX = 0.0F;
            this.backLeftLeg.rotationY = MathHelper.cos(f * 5.0F) * 3.0F * g;
            this.backLeftLeg.rotationX = 0.0F;
        }
    }

    public int m_04779353() {
        return 1;
    }
}

