package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.ChestedHorseEntity;

@Environment(EnvType.CLIENT)
public class LlamaModel extends QuadrupedModel {
    private final ModelPart chest1;
    private final ModelPart chest2;

    public LlamaModel(float f) {
        super(15, f);
        this.textureWidth = 128;
        this.textureHeight = 64;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-2.0F, -14.0F, -10.0F, 4, 4, 9, f);
        this.head.setPos(0.0F, 7.0F, -6.0F);
        this.head.setTextureCoords(0, 14).addBox(-4.0F, -16.0F, -6.0F, 8, 18, 6, f);
        this.head.setTextureCoords(17, 0).addBox(-4.0F, -19.0F, -4.0F, 3, 3, 2, f);
        this.head.setTextureCoords(17, 0).addBox(1.0F, -19.0F, -4.0F, 3, 3, 2, f);
        this.body = new ModelPart(this, 29, 0);
        this.body.addBox(-6.0F, -10.0F, -7.0F, 12, 18, 10, f);
        this.body.setPos(0.0F, 5.0F, 2.0F);
        this.chest1 = new ModelPart(this, 45, 28);
        this.chest1.addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3, f);
        this.chest1.setPos(-8.5F, 3.0F, 3.0F);
        this.chest1.rotationY = (float) (Math.PI / 2);
        this.chest2 = new ModelPart(this, 45, 41);
        this.chest2.addBox(-3.0F, 0.0F, 0.0F, 8, 8, 3, f);
        this.chest2.setPos(5.5F, 3.0F, 3.0F);
        this.chest2.rotationY = (float) (Math.PI / 2);
        int i = 4;
        int j = 14;
        this.backRightLeg = new ModelPart(this, 29, 29);
        this.backRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 14, 4, f);
        this.backRightLeg.setPos(-2.5F, 10.0F, 6.0F);
        this.backLeftLeg = new ModelPart(this, 29, 29);
        this.backLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 14, 4, f);
        this.backLeftLeg.setPos(2.5F, 10.0F, 6.0F);
        this.frontRightLeg = new ModelPart(this, 29, 29);
        this.frontRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 14, 4, f);
        this.frontRightLeg.setPos(-2.5F, 10.0F, -4.0F);
        this.frontLeftLeg = new ModelPart(this, 29, 29);
        this.frontLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 14, 4, f);
        this.frontLeftLeg.setPos(2.5F, 10.0F, -4.0F);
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
        ChestedHorseEntity chestedHorseEntity = (ChestedHorseEntity)entity;
        boolean bl = !chestedHorseEntity.isBaby() && chestedHorseEntity.hasChest();
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, this.babyHeadHeightOffset * k, this.babyHeadOffset * k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            float m = 0.7F;
            GlStateManager.m_77345436(0.71428573F, 0.64935064F, 0.7936508F);
            GlStateManager.m_36201038(0.0F, 21.0F * k, 0.22F);
            this.head.render(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            float n = 1.1F;
            GlStateManager.m_77345436(0.625F, 0.45454544F, 0.45454544F);
            GlStateManager.m_36201038(0.0F, 33.0F * k, 0.0F);
            this.body.render(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.45454544F, 0.41322312F, 0.45454544F);
            GlStateManager.m_36201038(0.0F, 33.0F * k, 0.0F);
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

        if (bl) {
            this.chest1.render(k);
            this.chest2.render(k);
        }
    }
}

