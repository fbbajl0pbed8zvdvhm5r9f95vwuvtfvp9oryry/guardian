package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class OcelotModel extends Model {
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontrightLeg;
    private final ModelPart upperTail;
    private final ModelPart lowerTail;
    private final ModelPart head;
    private final ModelPart body;
    private int state = 1;

    public OcelotModel() {
        this.setTexturePos("head.main", 0, 0);
        this.setTexturePos("head.nose", 0, 24);
        this.setTexturePos("head.ear1", 0, 10);
        this.setTexturePos("head.ear2", 6, 10);
        this.head = new ModelPart(this, "head");
        this.head.addBox("main", -2.5F, -2.0F, -3.0F, 5, 4, 5);
        this.head.addBox("nose", -1.5F, 0.0F, -4.0F, 3, 2, 2);
        this.head.addBox("ear1", -2.0F, -3.0F, 0.0F, 1, 1, 2);
        this.head.addBox("ear2", 1.0F, -3.0F, 0.0F, 1, 1, 2);
        this.head.setPos(0.0F, 15.0F, -9.0F);
        this.body = new ModelPart(this, 20, 0);
        this.body.addBox(-2.0F, 3.0F, -8.0F, 4, 16, 6, 0.0F);
        this.body.setPos(0.0F, 12.0F, -10.0F);
        this.upperTail = new ModelPart(this, 0, 15);
        this.upperTail.addBox(-0.5F, 0.0F, 0.0F, 1, 8, 1);
        this.upperTail.rotationX = 0.9F;
        this.upperTail.setPos(0.0F, 15.0F, 8.0F);
        this.lowerTail = new ModelPart(this, 4, 15);
        this.lowerTail.addBox(-0.5F, 0.0F, 0.0F, 1, 8, 1);
        this.lowerTail.setPos(0.0F, 20.0F, 14.0F);
        this.backLeftLeg = new ModelPart(this, 8, 13);
        this.backLeftLeg.addBox(-1.0F, 0.0F, 1.0F, 2, 6, 2);
        this.backLeftLeg.setPos(1.1F, 18.0F, 5.0F);
        this.backRightLeg = new ModelPart(this, 8, 13);
        this.backRightLeg.addBox(-1.0F, 0.0F, 1.0F, 2, 6, 2);
        this.backRightLeg.setPos(-1.1F, 18.0F, 5.0F);
        this.frontLeftLeg = new ModelPart(this, 40, 0);
        this.frontLeftLeg.addBox(-1.0F, 0.0F, 0.0F, 2, 10, 2);
        this.frontLeftLeg.setPos(1.2F, 13.8F, -5.0F);
        this.frontrightLeg = new ModelPart(this, 40, 0);
        this.frontrightLeg.addBox(-1.0F, 0.0F, 0.0F, 2, 10, 2);
        this.frontrightLeg.setPos(-1.2F, 13.8F, -5.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.75F, 0.75F, 0.75F);
            GlStateManager.m_36201038(0.0F, 10.0F * k, 4.0F * k);
            this.head.render(k);
            GlStateManager.m_23590488();
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            GlStateManager.m_36201038(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.backLeftLeg.render(k);
            this.backRightLeg.render(k);
            this.frontLeftLeg.render(k);
            this.frontrightLeg.render(k);
            this.upperTail.render(k);
            this.lowerTail.render(k);
            GlStateManager.m_23590488();
        } else {
            this.head.render(k);
            this.body.render(k);
            this.upperTail.render(k);
            this.lowerTail.render(k);
            this.backLeftLeg.render(k);
            this.backRightLeg.render(k);
            this.frontLeftLeg.render(k);
            this.frontrightLeg.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        if (this.state != 3) {
            this.body.rotationX = (float) (Math.PI / 2);
            if (this.state == 2) {
                this.backLeftLeg.rotationX = MathHelper.cos(f * 0.6662F) * g;
                this.backRightLeg.rotationX = MathHelper.cos(f * 0.6662F + 0.3F) * g;
                this.frontLeftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI + 0.3F) * g;
                this.frontrightLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * g;
                this.lowerTail.rotationX = 1.7278761F + (float) (Math.PI / 10) * MathHelper.cos(f) * g;
            } else {
                this.backLeftLeg.rotationX = MathHelper.cos(f * 0.6662F) * g;
                this.backRightLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * g;
                this.frontLeftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * g;
                this.frontrightLeg.rotationX = MathHelper.cos(f * 0.6662F) * g;
                if (this.state == 1) {
                    this.lowerTail.rotationX = 1.7278761F + (float) (Math.PI / 4) * MathHelper.cos(f) * g;
                } else {
                    this.lowerTail.rotationX = 1.7278761F + 0.47123894F * MathHelper.cos(f) * g;
                }
            }
        }
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        OcelotEntity ocelotEntity = (OcelotEntity)livingEntity;
        this.body.y = 12.0F;
        this.body.z = -10.0F;
        this.head.y = 15.0F;
        this.head.z = -9.0F;
        this.upperTail.y = 15.0F;
        this.upperTail.z = 8.0F;
        this.lowerTail.y = 20.0F;
        this.lowerTail.z = 14.0F;
        this.frontLeftLeg.y = 13.8F;
        this.frontLeftLeg.z = -5.0F;
        this.frontrightLeg.y = 13.8F;
        this.frontrightLeg.z = -5.0F;
        this.backLeftLeg.y = 18.0F;
        this.backLeftLeg.z = 5.0F;
        this.backRightLeg.y = 18.0F;
        this.backRightLeg.z = 5.0F;
        this.upperTail.rotationX = 0.9F;
        if (ocelotEntity.isSneaking()) {
            this.body.y++;
            this.head.y += 2.0F;
            this.upperTail.y++;
            this.lowerTail.y += -4.0F;
            this.lowerTail.z += 2.0F;
            this.upperTail.rotationX = (float) (Math.PI / 2);
            this.lowerTail.rotationX = (float) (Math.PI / 2);
            this.state = 0;
        } else if (ocelotEntity.isSprinting()) {
            this.lowerTail.y = this.upperTail.y;
            this.lowerTail.z += 2.0F;
            this.upperTail.rotationX = (float) (Math.PI / 2);
            this.lowerTail.rotationX = (float) (Math.PI / 2);
            this.state = 2;
        } else if (ocelotEntity.isSitting()) {
            this.body.rotationX = (float) (Math.PI / 4);
            this.body.y += -4.0F;
            this.body.z += 5.0F;
            this.head.y += -3.3F;
            this.head.z++;
            this.upperTail.y += 8.0F;
            this.upperTail.z += -2.0F;
            this.lowerTail.y += 2.0F;
            this.lowerTail.z += -0.8F;
            this.upperTail.rotationX = 1.7278761F;
            this.lowerTail.rotationX = 2.670354F;
            this.frontLeftLeg.rotationX = (float) (-Math.PI / 20);
            this.frontLeftLeg.y = 15.8F;
            this.frontLeftLeg.z = -7.0F;
            this.frontrightLeg.rotationX = (float) (-Math.PI / 20);
            this.frontrightLeg.y = 15.8F;
            this.frontrightLeg.z = -7.0F;
            this.backLeftLeg.rotationX = (float) (-Math.PI / 2);
            this.backLeftLeg.y = 21.0F;
            this.backLeftLeg.z = 1.0F;
            this.backRightLeg.rotationX = (float) (-Math.PI / 2);
            this.backRightLeg.y = 21.0F;
            this.backRightLeg.z = 1.0F;
            this.state = 3;
        } else {
            this.state = 1;
        }
    }
}

