package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WolfModel extends Model {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart backRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart frontLeftLeg;
    private final ModelPart tail;
    private final ModelPart neck;

    public WolfModel() {
        float f = 0.0F;
        float g = 13.5F;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-2.0F, -3.0F, -2.0F, 6, 6, 4, 0.0F);
        this.head.setPos(-1.0F, 13.5F, -7.0F);
        this.body = new ModelPart(this, 18, 14);
        this.body.addBox(-3.0F, -2.0F, -3.0F, 6, 9, 6, 0.0F);
        this.body.setPos(0.0F, 14.0F, 2.0F);
        this.neck = new ModelPart(this, 21, 0);
        this.neck.addBox(-3.0F, -3.0F, -3.0F, 8, 6, 7, 0.0F);
        this.neck.setPos(-1.0F, 14.0F, 2.0F);
        this.backRightLeg = new ModelPart(this, 0, 18);
        this.backRightLeg.addBox(0.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.backRightLeg.setPos(-2.5F, 16.0F, 7.0F);
        this.backLeftLeg = new ModelPart(this, 0, 18);
        this.backLeftLeg.addBox(0.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.backLeftLeg.setPos(0.5F, 16.0F, 7.0F);
        this.frontRightLeg = new ModelPart(this, 0, 18);
        this.frontRightLeg.addBox(0.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.frontRightLeg.setPos(-2.5F, 16.0F, -4.0F);
        this.frontLeftLeg = new ModelPart(this, 0, 18);
        this.frontLeftLeg.addBox(0.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.frontLeftLeg.setPos(0.5F, 16.0F, -4.0F);
        this.tail = new ModelPart(this, 9, 18);
        this.tail.addBox(0.0F, 0.0F, -1.0F, 2, 8, 2, 0.0F);
        this.tail.setPos(-1.0F, 12.0F, 8.0F);
        this.head.setTextureCoords(16, 14).addBox(-2.0F, -5.0F, 0.0F, 2, 2, 1, 0.0F);
        this.head.setTextureCoords(16, 14).addBox(2.0F, -5.0F, 0.0F, 2, 2, 1, 0.0F);
        this.head.setTextureCoords(0, 10).addBox(-0.5F, 0.0F, -5.0F, 3, 3, 4, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        super.render(entity, f, g, h, i, j, k);
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, 5.0F * k, 2.0F * k);
            this.head.renderForceTransform(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            GlStateManager.m_36201038(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
            this.tail.renderForceTransform(k);
            this.neck.render(k);
            GlStateManager.m_23590488();
        } else {
            this.head.renderForceTransform(k);
            this.body.render(k);
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
            this.tail.renderForceTransform(k);
            this.neck.render(k);
        }
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        WolfEntity wolfEntity = (WolfEntity)livingEntity;
        if (wolfEntity.isAngry()) {
            this.tail.rotationY = 0.0F;
        } else {
            this.tail.rotationY = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        }

        if (wolfEntity.isSitting()) {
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
            this.backRightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
            this.backLeftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
            this.frontRightLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
            this.frontLeftLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        }

        this.head.rotationZ = wolfEntity.getHeadRollAngle(h) + wolfEntity.getShakeAngle(h, 0.0F);
        this.neck.rotationZ = wolfEntity.getShakeAngle(h, -0.08F);
        this.body.rotationZ = wolfEntity.getShakeAngle(h, -0.16F);
        this.tail.rotationZ = wolfEntity.getShakeAngle(h, -0.2F);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.tail.rotationX = h;
    }
}

