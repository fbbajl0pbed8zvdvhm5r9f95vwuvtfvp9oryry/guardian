package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.QuadrupedModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_14883622 extends QuadrupedModel {
    private float f_83434921;
    private float f_25175535;
    private float f_42062911;

    public C_14883622(int i, float f) {
        super(i, f);
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.head = new ModelPart(this, 0, 6);
        this.head.addBox(-6.5F, -5.0F, -4.0F, 13, 10, 9);
        this.head.setPos(0.0F, 11.5F, -17.0F);
        this.head.setTextureCoords(45, 16).addBox(-3.5F, 0.0F, -6.0F, 7, 5, 2);
        this.head.setTextureCoords(52, 25).addBox(-8.5F, -8.0F, -1.0F, 5, 4, 1);
        this.head.setTextureCoords(52, 25).addBox(3.5F, -8.0F, -1.0F, 5, 4, 1);
        this.body = new ModelPart(this, 0, 25);
        this.body.addBox(-9.5F, -13.0F, -6.5F, 19, 26, 13);
        this.body.setPos(0.0F, 10.0F, 0.0F);
        int j = 9;
        int k = 6;
        this.backRightLeg = new ModelPart(this, 40, 0);
        this.backRightLeg.addBox(-3.0F, 0.0F, -3.0F, 6, 9, 6);
        this.backRightLeg.setPos(-5.5F, 15.0F, 9.0F);
        this.backLeftLeg = new ModelPart(this, 40, 0);
        this.backLeftLeg.addBox(-3.0F, 0.0F, -3.0F, 6, 9, 6);
        this.backLeftLeg.setPos(5.5F, 15.0F, 9.0F);
        this.frontRightLeg = new ModelPart(this, 40, 0);
        this.frontRightLeg.addBox(-3.0F, 0.0F, -3.0F, 6, 9, 6);
        this.frontRightLeg.setPos(-5.5F, 15.0F, -9.0F);
        this.frontLeftLeg = new ModelPart(this, 40, 0);
        this.frontLeftLeg.addBox(-3.0F, 0.0F, -3.0F, 6, 9, 6);
        this.frontLeftLeg.setPos(5.5F, 15.0F, -9.0F);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
        C_93955679 c_93955679 = (C_93955679)livingEntity;
        this.f_83434921 = c_93955679.m_83693279(h);
        this.f_25175535 = c_93955679.m_90319795(h);
        this.f_42062911 = c_93955679.isBaby() ? 0.0F : c_93955679.m_89749673(h);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        C_93955679 c_93955679 = (C_93955679)entity;
        boolean bl = c_93955679.m_80433982() > 0;
        boolean bl2 = c_93955679.m_60344896();
        int l = c_93955679.m_88371357();
        boolean bl3 = c_93955679.m_14149457();
        boolean bl4 = c_93955679.m_78087923();
        if (bl) {
            this.head.rotationY = 0.35F * MathHelper.sin(0.6F * h);
            this.head.rotationZ = 0.35F * MathHelper.sin(0.6F * h);
            this.frontRightLeg.rotationX = -0.75F * MathHelper.sin(0.3F * h);
            this.frontLeftLeg.rotationX = 0.75F * MathHelper.sin(0.3F * h);
        } else {
            this.head.rotationZ = 0.0F;
        }

        if (bl2) {
            if (l < 15) {
                this.head.rotationX = (float) (-Math.PI / 4) * l / 14.0F;
            } else if (l < 20) {
                float m = (l - 15) / 5;
                this.head.rotationX = (float) (-Math.PI / 4) + (float) (Math.PI / 4) * m;
            }
        }

        if (this.f_83434921 > 0.0F) {
            this.body.rotationX = this.m_56092541(this.body.rotationX, 1.7407963F, this.f_83434921);
            this.head.rotationX = this.m_56092541(this.head.rotationX, (float) (Math.PI / 2), this.f_83434921);
            this.frontRightLeg.rotationZ = -0.27079642F;
            this.frontLeftLeg.rotationZ = 0.27079642F;
            this.backRightLeg.rotationZ = 0.5707964F;
            this.backLeftLeg.rotationZ = -0.5707964F;
            if (bl3) {
                this.head.rotationX = (float) (Math.PI / 2) + 0.2F * MathHelper.sin(h * 0.6F);
                this.frontRightLeg.rotationX = -0.4F - 0.2F * MathHelper.sin(h * 0.6F);
                this.frontLeftLeg.rotationX = -0.4F - 0.2F * MathHelper.sin(h * 0.6F);
            }

            if (bl4) {
                this.head.rotationX = 2.1707964F;
                this.frontRightLeg.rotationX = -0.9F;
                this.frontLeftLeg.rotationX = -0.9F;
            }
        } else {
            this.backRightLeg.rotationZ = 0.0F;
            this.backLeftLeg.rotationZ = 0.0F;
            this.frontRightLeg.rotationZ = 0.0F;
            this.frontLeftLeg.rotationZ = 0.0F;
        }

        if (this.f_25175535 > 0.0F) {
            this.backRightLeg.rotationX = -0.6F * MathHelper.sin(h * 0.15F);
            this.backLeftLeg.rotationX = 0.6F * MathHelper.sin(h * 0.15F);
            this.frontRightLeg.rotationX = 0.3F * MathHelper.sin(h * 0.25F);
            this.frontLeftLeg.rotationX = -0.3F * MathHelper.sin(h * 0.25F);
            this.head.rotationX = this.m_56092541(this.head.rotationX, (float) (Math.PI / 2), this.f_25175535);
        }

        if (this.f_42062911 > 0.0F) {
            this.head.rotationX = this.m_56092541(this.head.rotationX, 2.0561945F, this.f_42062911);
            this.backRightLeg.rotationX = -0.5F * MathHelper.sin(h * 0.5F);
            this.backLeftLeg.rotationX = 0.5F * MathHelper.sin(h * 0.5F);
            this.frontRightLeg.rotationX = 0.5F * MathHelper.sin(h * 0.5F);
            this.frontLeftLeg.rotationX = -0.5F * MathHelper.sin(h * 0.5F);
        }
    }

    protected float m_56092541(float f, float g, float h) {
        float i = g - f;

        while (i < (float) -Math.PI) {
            i += (float) (Math.PI * 2);
        }

        while (i >= (float) Math.PI) {
            i -= (float) (Math.PI * 2);
        }

        return f + h * i;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 3.0F;
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, this.babyHeadHeightOffset * k, this.babyHeadOffset * k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            float m = 0.6F;
            GlStateManager.m_77345436(0.5555555F, 0.5555555F, 0.5555555F);
            GlStateManager.m_36201038(0.0F, 23.0F * k, 0.3F);
            this.head.render(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.33333334F, 0.33333334F, 0.33333334F);
            GlStateManager.m_36201038(0.0F, 49.0F * k, 0.0F);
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
}

