package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SalmonModel extends Model {
    private final ModelPart frontBody;
    private final ModelPart rearBody;
    private final ModelPart head;
    private final ModelPart topFrontFin;
    private final ModelPart topRearFin;
    private final ModelPart rearFin;
    private final ModelPart leftSideFin;
    private final ModelPart rightSideFin;

    public SalmonModel() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 20;
        this.frontBody = new ModelPart(this, 0, 0);
        this.frontBody.addBox(-1.5F, -2.5F, 0.0F, 3, 5, 8);
        this.frontBody.setPos(0.0F, 20.0F, 0.0F);
        this.rearBody = new ModelPart(this, 0, 13);
        this.rearBody.addBox(-1.5F, -2.5F, 0.0F, 3, 5, 8);
        this.rearBody.setPos(0.0F, 20.0F, 8.0F);
        this.head = new ModelPart(this, 22, 0);
        this.head.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
        this.head.setPos(0.0F, 20.0F, 0.0F);
        this.rearFin = new ModelPart(this, 20, 10);
        this.rearFin.addBox(0.0F, -2.5F, 0.0F, 0, 5, 6);
        this.rearFin.setPos(0.0F, 0.0F, 8.0F);
        this.rearBody.addChild(this.rearFin);
        this.topFrontFin = new ModelPart(this, 2, 1);
        this.topFrontFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 3);
        this.topFrontFin.setPos(0.0F, -4.5F, 5.0F);
        this.frontBody.addChild(this.topFrontFin);
        this.topRearFin = new ModelPart(this, 0, 2);
        this.topRearFin.addBox(0.0F, 0.0F, 0.0F, 0, 2, 4);
        this.topRearFin.setPos(0.0F, -4.5F, -1.0F);
        this.rearBody.addChild(this.topRearFin);
        this.leftSideFin = new ModelPart(this, -4, 0);
        this.leftSideFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftSideFin.setPos(-1.5F, 21.5F, 0.0F);
        this.leftSideFin.rotationZ = (float) (-Math.PI / 4);
        this.rightSideFin = new ModelPart(this, 0, 0);
        this.rightSideFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightSideFin.setPos(1.5F, 21.5F, 0.0F);
        this.rightSideFin.rotationZ = (float) (Math.PI / 4);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.frontBody.render(k);
        this.rearBody.render(k);
        this.head.render(k);
        this.leftSideFin.render(k);
        this.rightSideFin.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = 1.0F;
        float m = 1.0F;
        if (!entity.isInWater()) {
            l = 1.3F;
            m = 1.7F;
        }

        this.rearBody.rotationY = -l * 0.25F * MathHelper.sin(m * 0.6F * h);
    }
}

