package net.minecraft.client.model;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class OcelotModel<T extends Entity> extends EntityModel<T> {
    protected final ModelPart backLegL;
    protected final ModelPart backLegR;
    protected final ModelPart frontLegL;
    protected final ModelPart frontLegR;
    protected final ModelPart tail1;
    protected final ModelPart tail2;
    protected final ModelPart head = new ModelPart(this);
    protected final ModelPart body;
    protected int state = 1;

    public OcelotModel(float f) {
        this.head.addBox("main", -2.5F, -2.0F, -3.0F, 5, 4, 5, f, 0, 0);
        this.head.addBox("nose", -1.5F, 0.0F, -4.0F, 3, 2, 2, f, 0, 24);
        this.head.addBox("ear1", -2.0F, -3.0F, 0.0F, 1, 1, 2, f, 0, 10);
        this.head.addBox("ear2", 1.0F, -3.0F, 0.0F, 1, 1, 2, f, 6, 10);
        this.head.setPos(0.0F, 15.0F, -9.0F);
        this.body = new ModelPart(this, 20, 0);
        this.body.addBox(-2.0F, 3.0F, -8.0F, 4.0F, 16.0F, 6.0F, f);
        this.body.setPos(0.0F, 12.0F, -10.0F);
        this.tail1 = new ModelPart(this, 0, 15);
        this.tail1.addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, f);
        this.tail1.xRot = 0.9F;
        this.tail1.setPos(0.0F, 15.0F, 8.0F);
        this.tail2 = new ModelPart(this, 4, 15);
        this.tail2.addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, f);
        this.tail2.setPos(0.0F, 20.0F, 14.0F);
        this.backLegL = new ModelPart(this, 8, 13);
        this.backLegL.addBox(-1.0F, 0.0F, 1.0F, 2.0F, 6.0F, 2.0F, f);
        this.backLegL.setPos(1.1F, 18.0F, 5.0F);
        this.backLegR = new ModelPart(this, 8, 13);
        this.backLegR.addBox(-1.0F, 0.0F, 1.0F, 2.0F, 6.0F, 2.0F, f);
        this.backLegR.setPos(-1.1F, 18.0F, 5.0F);
        this.frontLegL = new ModelPart(this, 40, 0);
        this.frontLegL.addBox(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F, f);
        this.frontLegL.setPos(1.2F, 14.1F, -5.0F);
        this.frontLegR = new ModelPart(this, 40, 0);
        this.frontLegR.addBox(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F, f);
        this.frontLegR.setPos(-1.2F, 14.1F, -5.0F);
    }

    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnim(entity, f, g, h, i, j, k);
        if (this.young) {
            float l = 2.0F;
            RenderSystem.pushMatrix();
            RenderSystem.scalef(0.75F, 0.75F, 0.75F);
            RenderSystem.translatef(0.0F, 10.0F * k, 4.0F * k);
            this.head.render(k);
            RenderSystem.popMatrix();
            RenderSystem.pushMatrix();
            RenderSystem.scalef(0.5F, 0.5F, 0.5F);
            RenderSystem.translatef(0.0F, 24.0F * k, 0.0F);
            this.body.render(k);
            this.backLegL.render(k);
            this.backLegR.render(k);
            this.frontLegL.render(k);
            this.frontLegR.render(k);
            this.tail1.render(k);
            this.tail2.render(k);
            RenderSystem.popMatrix();
        } else {
            this.head.render(k);
            this.body.render(k);
            this.tail1.render(k);
            this.tail2.render(k);
            this.backLegL.render(k);
            this.backLegR.render(k);
            this.frontLegL.render(k);
            this.frontLegR.render(k);
        }

    }

    public void setupAnim(T entity, float f, float g, float h, float i, float j, float k) {
        this.head.xRot = j * 0.017453292F;
        this.head.yRot = i * 0.017453292F;
        if (this.state != 3) {
            this.body.xRot = 1.5707964F;
            if (this.state == 2) {
                this.backLegL.xRot = Mth.cos(f * 0.6662F) * g;
                this.backLegR.xRot = Mth.cos(f * 0.6662F + 0.3F) * g;
                this.frontLegL.xRot = Mth.cos(f * 0.6662F + 3.1415927F + 0.3F) * g;
                this.frontLegR.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * g;
                this.tail2.xRot = 1.7278761F + 0.31415927F * Mth.cos(f) * g;
            } else {
                this.backLegL.xRot = Mth.cos(f * 0.6662F) * g;
                this.backLegR.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * g;
                this.frontLegL.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * g;
                this.frontLegR.xRot = Mth.cos(f * 0.6662F) * g;
                if (this.state == 1) {
                    this.tail2.xRot = 1.7278761F + 0.7853982F * Mth.cos(f) * g;
                } else {
                    this.tail2.xRot = 1.7278761F + 0.47123894F * Mth.cos(f) * g;
                }
            }
        }

    }

    public void prepareMobModel(T entity, float f, float g, float h) {
        this.body.y = 12.0F;
        this.body.z = -10.0F;
        this.head.y = 15.0F;
        this.head.z = -9.0F;
        this.tail1.y = 15.0F;
        this.tail1.z = 8.0F;
        this.tail2.y = 20.0F;
        this.tail2.z = 14.0F;
        this.frontLegL.y = 14.1F;
        this.frontLegL.z = -5.0F;
        this.frontLegR.y = 14.1F;
        this.frontLegR.z = -5.0F;
        this.backLegL.y = 18.0F;
        this.backLegL.z = 5.0F;
        this.backLegR.y = 18.0F;
        this.backLegR.z = 5.0F;
        this.tail1.xRot = 0.9F;
        ModelPart var10000;
        if (entity.isCrouching()) {
            ++this.body.y;
            var10000 = this.head;
            var10000.y += 2.0F;
            ++this.tail1.y;
            var10000 = this.tail2;
            var10000.y += -4.0F;
            var10000 = this.tail2;
            var10000.z += 2.0F;
            this.tail1.xRot = 1.5707964F;
            this.tail2.xRot = 1.5707964F;
            this.state = 0;
        } else if (entity.isSprinting()) {
            this.tail2.y = this.tail1.y;
            var10000 = this.tail2;
            var10000.z += 2.0F;
            this.tail1.xRot = 1.5707964F;
            this.tail2.xRot = 1.5707964F;
            this.state = 2;
        } else {
            this.state = 1;
        }

    }
}

