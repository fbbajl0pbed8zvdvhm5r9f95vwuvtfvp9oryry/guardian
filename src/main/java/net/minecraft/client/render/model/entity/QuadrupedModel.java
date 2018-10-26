package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class QuadrupedModel extends Model {
    protected ModelPart head;
    protected ModelPart body;
    protected ModelPart backRightLeg;
    protected ModelPart backLeftLeg;
    protected ModelPart frontRightLeg;
    protected ModelPart frontLeftLeg;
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
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, this.babyHeadHeightOffset * k, this.babyHeadOffset * k);
            this.head.render(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            GlStateManager.m_36201038(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.backRightLeg.render(k);
            this.backLeftLeg.render(k);
            this.frontRightLeg.render(k);
            this.frontLeftLeg.render(k);
            GlStateManager.m_23590488();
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
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.body.rotationX = (float) (Math.PI / 2);
        this.backRightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.backLeftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.frontRightLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.frontLeftLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
    }
}

