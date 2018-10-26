package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;

@Environment(EnvType.CLIENT)
public class PolarBearModel extends QuadrupedModel {
    public PolarBearModel() {
        super(12, 0.0F);
        this.textureWidth = 128;
        this.textureHeight = 64;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-3.5F, -3.0F, -3.0F, 7, 7, 7, 0.0F);
        this.head.setPos(0.0F, 10.0F, -16.0F);
        this.head.setTextureCoords(0, 44).addBox(-2.5F, 1.0F, -6.0F, 5, 3, 3, 0.0F);
        this.head.setTextureCoords(26, 0).addBox(-4.5F, -4.0F, -1.0F, 2, 2, 1, 0.0F);
        ModelPart modelPart = this.head.setTextureCoords(26, 0);
        modelPart.flipped = true;
        modelPart.addBox(2.5F, -4.0F, -1.0F, 2, 2, 1, 0.0F);
        this.body = new ModelPart(this);
        this.body.setTextureCoords(0, 19).addBox(-5.0F, -13.0F, -7.0F, 14, 14, 11, 0.0F);
        this.body.setTextureCoords(39, 0).addBox(-4.0F, -25.0F, -7.0F, 12, 12, 10, 0.0F);
        this.body.setPos(-2.0F, 9.0F, 12.0F);
        int i = 10;
        this.backRightLeg = new ModelPart(this, 50, 22);
        this.backRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 10, 8, 0.0F);
        this.backRightLeg.setPos(-3.5F, 14.0F, 6.0F);
        this.backLeftLeg = new ModelPart(this, 50, 22);
        this.backLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 10, 8, 0.0F);
        this.backLeftLeg.setPos(3.5F, 14.0F, 6.0F);
        this.frontRightLeg = new ModelPart(this, 50, 40);
        this.frontRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 10, 6, 0.0F);
        this.frontRightLeg.setPos(-2.5F, 14.0F, -7.0F);
        this.frontLeftLeg = new ModelPart(this, 50, 40);
        this.frontLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 10, 6, 0.0F);
        this.frontLeftLeg.setPos(2.5F, 14.0F, -7.0F);
        this.backRightLeg.x--;
        this.backLeftLeg.x++;
        this.backRightLeg.z += 0.0F;
        this.backLeftLeg.z += 0.0F;
        this.frontRightLeg.x--;
        this.frontLeftLeg.x++;
        this.frontRightLeg.z--;
        this.frontLeftLeg.z--;
        this.babyHeadOffset += 2.0F;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 2.0F;
            this.babyHeadHeightOffset = 16.0F;
            this.babyHeadOffset = 4.0F;
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.6666667F, 0.6666667F, 0.6666667F);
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
        super.setupAnimation(f, g, h, i, j, k, entity);
        float l = h - entity.ticks;
        float m = ((PolarBearEntity)entity).getWarningAnimationProgress(l);
        m *= m;
        float n = 1.0F - m;
        this.body.rotationX = (float) (Math.PI / 2) - m * (float) Math.PI * 0.35F;
        this.body.y = 9.0F * n + 11.0F * m;
        this.frontRightLeg.y = 14.0F * n - 6.0F * m;
        this.frontRightLeg.z = -8.0F * n - 4.0F * m;
        this.frontRightLeg.rotationX -= m * (float) Math.PI * 0.45F;
        this.frontLeftLeg.y = this.frontRightLeg.y;
        this.frontLeftLeg.z = this.frontRightLeg.z;
        this.frontLeftLeg.rotationX -= m * (float) Math.PI * 0.45F;
        this.head.y = 10.0F * n - 12.0F * m;
        this.head.z = -16.0F * n - 3.0F * m;
        this.head.rotationX += m * (float) Math.PI * 0.15F;
    }
}

