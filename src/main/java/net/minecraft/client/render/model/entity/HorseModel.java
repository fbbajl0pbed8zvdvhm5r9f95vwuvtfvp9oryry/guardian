package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class HorseModel extends Model {
    protected ModelPart mainBody;
    protected ModelPart head;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart tail;
    private final ModelPart[] saddle;
    private final ModelPart[] riding;

    public HorseModel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.mainBody = new ModelPart(this, 0, 32);
        this.mainBody.addBox(-5.0F, -8.0F, -17.0F, 10, 10, 22, 0.05F);
        this.mainBody.setPos(0.0F, 11.0F, 5.0F);
        this.head = new ModelPart(this, 0, 35);
        this.head.addBox(-2.05F, -6.0F, -2.0F, 4, 12, 7);
        this.head.rotationX = (float) (Math.PI / 6);
        ModelPart modelPart = new ModelPart(this, 0, 13);
        modelPart.addBox(-3.0F, -11.0F, -2.0F, 6, 5, 7);
        ModelPart modelPart2 = new ModelPart(this, 56, 36);
        modelPart2.addBox(-1.0F, -11.0F, 5.01F, 2, 16, 2);
        ModelPart modelPart3 = new ModelPart(this, 0, 25);
        modelPart3.addBox(-2.0F, -11.0F, -7.0F, 4, 5, 5);
        this.head.addChild(modelPart);
        this.head.addChild(modelPart2);
        this.head.addChild(modelPart3);
        this.addEars(this.head);
        this.leftFrontLeg = new ModelPart(this, 48, 21);
        this.leftFrontLeg.flipped = true;
        this.leftFrontLeg.addBox(-3.0F, -1.01F, -1.0F, 4, 11, 4);
        this.leftFrontLeg.setPos(4.0F, 14.0F, 7.0F);
        this.rightFrontLeg = new ModelPart(this, 48, 21);
        this.rightFrontLeg.addBox(-1.0F, -1.01F, -1.0F, 4, 11, 4);
        this.rightFrontLeg.setPos(-4.0F, 14.0F, 7.0F);
        this.leftHindLeg = new ModelPart(this, 48, 21);
        this.leftHindLeg.flipped = true;
        this.leftHindLeg.addBox(-3.0F, -1.01F, -1.9F, 4, 11, 4);
        this.leftHindLeg.setPos(4.0F, 6.0F, -12.0F);
        this.rightHindLeg = new ModelPart(this, 48, 21);
        this.rightHindLeg.addBox(-1.0F, -1.01F, -1.9F, 4, 11, 4);
        this.rightHindLeg.setPos(-4.0F, 6.0F, -12.0F);
        this.tail = new ModelPart(this, 42, 36);
        this.tail.addBox(-1.5F, 0.0F, 0.0F, 3, 14, 4);
        this.tail.setPos(0.0F, -5.0F, 2.0F);
        this.tail.rotationX = (float) (Math.PI / 6);
        this.mainBody.addChild(this.tail);
        ModelPart modelPart4 = new ModelPart(this, 26, 0);
        modelPart4.addBox(-5.0F, -8.0F, -9.0F, 10, 9, 9, 0.5F);
        this.mainBody.addChild(modelPart4);
        ModelPart modelPart5 = new ModelPart(this, 29, 5);
        modelPart5.addBox(2.0F, -9.0F, -6.0F, 1, 2, 2);
        this.head.addChild(modelPart5);
        ModelPart modelPart6 = new ModelPart(this, 29, 5);
        modelPart6.addBox(-3.0F, -9.0F, -6.0F, 1, 2, 2);
        this.head.addChild(modelPart6);
        ModelPart modelPart7 = new ModelPart(this, 32, 2);
        modelPart7.addBox(3.1F, -6.0F, -8.0F, 0, 3, 16);
        modelPart7.rotationX = (float) (-Math.PI / 6);
        this.head.addChild(modelPart7);
        ModelPart modelPart8 = new ModelPart(this, 32, 2);
        modelPart8.addBox(-3.1F, -6.0F, -8.0F, 0, 3, 16);
        modelPart8.rotationX = (float) (-Math.PI / 6);
        this.head.addChild(modelPart8);
        ModelPart modelPart9 = new ModelPart(this, 1, 1);
        modelPart9.addBox(-3.0F, -11.0F, -1.9F, 6, 5, 6, 0.2F);
        this.head.addChild(modelPart9);
        ModelPart modelPart10 = new ModelPart(this, 19, 0);
        modelPart10.addBox(-2.0F, -11.0F, -4.0F, 4, 5, 2, 0.2F);
        this.head.addChild(modelPart10);
        this.saddle = new ModelPart[]{modelPart4, modelPart5, modelPart6, modelPart9, modelPart10};
        this.riding = new ModelPart[]{modelPart7, modelPart8};
    }

    protected void addEars(ModelPart modelPart) {
        ModelPart modelPart2 = new ModelPart(this, 19, 16);
        modelPart2.addBox(0.55F, -13.0F, 4.0F, 2, 3, 1, -0.001F);
        ModelPart modelPart3 = new ModelPart(this, 19, 16);
        modelPart3.addBox(-2.55F, -13.0F, 4.0F, 2, 3, 1, -0.001F);
        modelPart.addChild(modelPart2);
        modelPart.addChild(modelPart3);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        HorseBaseEntity horseBaseEntity = (HorseBaseEntity)entity;
        boolean bl = horseBaseEntity.isBaby();
        float l = horseBaseEntity.getSize();
        boolean bl2 = horseBaseEntity.isSaddled();
        boolean bl3 = horseBaseEntity.hasPassengers();

        for (ModelPart modelPart : this.saddle) {
            modelPart.visible = bl2;
        }

        for (ModelPart modelPart2 : this.riding) {
            modelPart2.visible = bl3 && bl2;
        }

        if (bl) {
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(l, 0.5F + l * 0.5F, l);
            GlStateManager.m_36201038(0.0F, 0.95F * (1.0F - l), 0.0F);
        }

        this.leftFrontLeg.render(k);
        this.rightFrontLeg.render(k);
        this.leftHindLeg.render(k);
        this.rightHindLeg.render(k);
        if (bl) {
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(l, l, l);
            GlStateManager.m_36201038(0.0F, 2.3F * (1.0F - l), 0.0F);
        }

        this.mainBody.render(k);
        if (bl) {
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            float m = l + 0.1F * l;
            GlStateManager.m_77345436(m, m, m);
            GlStateManager.m_36201038(0.0F, 2.25F * (1.0F - m), 0.1F * (1.4F - m));
        }

        this.head.render(k);
        if (bl) {
            GlStateManager.m_23590488();
        }
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        super.prepare(livingEntity, f, g, h);
        float i = this.tickRotation(livingEntity.lastBodyYaw, livingEntity.bodyYaw, h);
        float j = this.tickRotation(livingEntity.lastHeadYaw, livingEntity.headYaw, h);
        float k = livingEntity.lastPitch + (livingEntity.pitch - livingEntity.lastPitch) * h;
        float l = j - i;
        float m = k * (float) (Math.PI / 180.0);
        if (l > 20.0F) {
            l = 20.0F;
        }

        if (l < -20.0F) {
            l = -20.0F;
        }

        if (g > 0.2F) {
            m += MathHelper.cos(f * 0.4F) * 0.15F * g;
        }

        HorseBaseEntity horseBaseEntity = (HorseBaseEntity)livingEntity;
        float n = horseBaseEntity.getGrassAnimationProgress(h);
        float o = horseBaseEntity.getAngryAnimationProgress(h);
        float p = 1.0F - o;
        float q = horseBaseEntity.getEatingAnimationProgress(h);
        boolean bl = horseBaseEntity.type != 0;
        float r = livingEntity.ticks + h;
        this.head.y = 4.0F;
        this.head.z = -12.0F;
        this.mainBody.rotationX = 0.0F;
        this.head.rotationX = (float) (Math.PI / 6) + m;
        this.head.rotationY = l * (float) (Math.PI / 180.0);
        float s = horseBaseEntity.isInWater() ? 0.2F : 1.0F;
        float t = MathHelper.cos(s * f * 0.6662F + (float) Math.PI);
        float u = t * 0.8F * g;
        float v = (1.0F - Math.max(o, n)) * ((float) (Math.PI / 6) + m + q * MathHelper.sin(r) * 0.05F);
        this.head.rotationX = o * ((float) (Math.PI / 12) + m) + n * (2.1816616F + MathHelper.sin(r) * 0.05F) + v;
        this.head.rotationY = o * l * (float) (Math.PI / 180.0) + (1.0F - Math.max(o, n)) * this.head.rotationY;
        this.head.y = o * -4.0F + n * 11.0F + (1.0F - Math.max(o, n)) * this.head.y;
        this.head.z = o * -4.0F + n * -12.0F + (1.0F - Math.max(o, n)) * this.head.z;
        this.mainBody.rotationX = o * (float) (-Math.PI / 4) + p * this.mainBody.rotationX;
        float w = (float) (Math.PI / 12) * o;
        float x = MathHelper.cos(r * 0.6F + (float) Math.PI);
        this.leftHindLeg.y = 2.0F * o + 14.0F * p;
        this.leftHindLeg.z = -6.0F * o - 10.0F * p;
        this.rightHindLeg.y = this.leftHindLeg.y;
        this.rightHindLeg.z = this.leftHindLeg.z;
        float y = ((float) (-Math.PI / 3) + x) * o + u * p;
        float z = ((float) (-Math.PI / 3) - x) * o - u * p;
        this.leftFrontLeg.rotationX = w - t * 0.5F * g * p;
        this.rightFrontLeg.rotationX = w + t * 0.5F * g * p;
        this.leftHindLeg.rotationX = y;
        this.rightHindLeg.rotationX = z;
        this.tail.rotationX = (float) (Math.PI / 6) + g * 0.75F;
        this.tail.y = -5.0F + g;
        this.tail.z = 2.0F + g * 2.0F;
        if (bl) {
            this.tail.rotationY = MathHelper.cos(r * 0.7F);
        } else {
            this.tail.rotationY = 0.0F;
        }
    }

    private float tickRotation(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }
}

