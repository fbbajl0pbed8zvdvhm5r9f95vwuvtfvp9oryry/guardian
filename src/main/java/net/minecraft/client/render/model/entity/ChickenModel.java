package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChickenModel extends Model {
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart beak;
    private final ModelPart waddle;

    public ChickenModel() {
        int i = 16;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
        this.head.setPos(0.0F, 15.0F, -4.0F);
        this.beak = new ModelPart(this, 14, 0);
        this.beak.addBox(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
        this.beak.setPos(0.0F, 15.0F, -4.0F);
        this.waddle = new ModelPart(this, 14, 4);
        this.waddle.addBox(-1.0F, -2.0F, -3.0F, 2, 2, 2, 0.0F);
        this.waddle.setPos(0.0F, 15.0F, -4.0F);
        this.body = new ModelPart(this, 0, 9);
        this.body.addBox(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
        this.body.setPos(0.0F, 16.0F, 0.0F);
        this.rightLeg = new ModelPart(this, 26, 0);
        this.rightLeg.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3);
        this.rightLeg.setPos(-2.0F, 19.0F, 1.0F);
        this.leftLeg = new ModelPart(this, 26, 0);
        this.leftLeg.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3);
        this.leftLeg.setPos(1.0F, 19.0F, 1.0F);
        this.rightWing = new ModelPart(this, 24, 13);
        this.rightWing.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6);
        this.rightWing.setPos(-4.0F, 13.0F, 0.0F);
        this.leftWing = new ModelPart(this, 24, 13);
        this.leftWing.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6);
        this.leftWing.setPos(4.0F, 13.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.m_55305366();
            GlStateManager.m_36201038(0.0F, 5.0F * k, 2.0F * k);
            this.head.render(k);
            this.beak.render(k);
            this.waddle.render(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            GlStateManager.m_36201038(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.rightLeg.render(k);
            this.leftLeg.render(k);
            this.rightWing.render(k);
            this.leftWing.render(k);
            GlStateManager.m_23590488();
        } else {
            this.head.render(k);
            this.beak.render(k);
            this.waddle.render(k);
            this.body.render(k);
            this.rightLeg.render(k);
            this.leftLeg.render(k);
            this.rightWing.render(k);
            this.leftWing.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.beak.rotationX = this.head.rotationX;
        this.beak.rotationY = this.head.rotationY;
        this.waddle.rotationX = this.head.rotationX;
        this.waddle.rotationY = this.head.rotationY;
        this.body.rotationX = (float) (Math.PI / 2);
        this.rightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.leftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.rightWing.rotationZ = h;
        this.leftWing.rotationZ = -h;
    }
}

