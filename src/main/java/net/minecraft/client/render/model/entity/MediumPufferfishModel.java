package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MediumPufferfishModel extends Model {
    private final ModelPart body;
    private final ModelPart leftBlueFin;
    private final ModelPart rightBlueFin;
    private final ModelPart topFrontFin;
    private final ModelPart topRearFin;
    private final ModelPart leftSideRearFin;
    private final ModelPart rightSideRearFin;
    private final ModelPart leftSideFrontFin;
    private final ModelPart rightSideFrontFin;
    private final ModelPart bottomFrontFin;
    private final ModelPart bottomRearFin;

    public MediumPufferfishModel() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 22;
        this.body = new ModelPart(this, 12, 22);
        this.body.addBox(-2.5F, -5.0F, -2.5F, 5, 5, 5);
        this.body.setPos(0.0F, 22.0F, 0.0F);
        this.leftBlueFin = new ModelPart(this, 24, 0);
        this.leftBlueFin.addBox(-2.0F, 0.0F, 0.0F, 2, 0, 2);
        this.leftBlueFin.setPos(-2.5F, 17.0F, -1.5F);
        this.rightBlueFin = new ModelPart(this, 24, 3);
        this.rightBlueFin.addBox(0.0F, 0.0F, 0.0F, 2, 0, 2);
        this.rightBlueFin.setPos(2.5F, 17.0F, -1.5F);
        this.topFrontFin = new ModelPart(this, 15, 16);
        this.topFrontFin.addBox(-2.5F, -1.0F, 0.0F, 5, 1, 1);
        this.topFrontFin.setPos(0.0F, 17.0F, -2.5F);
        this.topFrontFin.rotationX = (float) (Math.PI / 4);
        this.topRearFin = new ModelPart(this, 10, 16);
        this.topRearFin.addBox(-2.5F, -1.0F, -1.0F, 5, 1, 1);
        this.topRearFin.setPos(0.0F, 17.0F, 2.5F);
        this.topRearFin.rotationX = (float) (-Math.PI / 4);
        this.leftSideRearFin = new ModelPart(this, 8, 16);
        this.leftSideRearFin.addBox(-1.0F, -5.0F, 0.0F, 1, 5, 1);
        this.leftSideRearFin.setPos(-2.5F, 22.0F, -2.5F);
        this.leftSideRearFin.rotationY = (float) (-Math.PI / 4);
        this.rightSideRearFin = new ModelPart(this, 8, 16);
        this.rightSideRearFin.addBox(-1.0F, -5.0F, 0.0F, 1, 5, 1);
        this.rightSideRearFin.setPos(-2.5F, 22.0F, 2.5F);
        this.rightSideRearFin.rotationY = (float) (Math.PI / 4);
        this.leftSideFrontFin = new ModelPart(this, 4, 16);
        this.leftSideFrontFin.addBox(0.0F, -5.0F, 0.0F, 1, 5, 1);
        this.leftSideFrontFin.setPos(2.5F, 22.0F, 2.5F);
        this.leftSideFrontFin.rotationY = (float) (-Math.PI / 4);
        this.rightSideFrontFin = new ModelPart(this, 0, 16);
        this.rightSideFrontFin.addBox(0.0F, -5.0F, 0.0F, 1, 5, 1);
        this.rightSideFrontFin.setPos(2.5F, 22.0F, -2.5F);
        this.rightSideFrontFin.rotationY = (float) (Math.PI / 4);
        this.bottomFrontFin = new ModelPart(this, 8, 22);
        this.bottomFrontFin.addBox(0.0F, 0.0F, 0.0F, 1, 1, 1);
        this.bottomFrontFin.setPos(0.5F, 22.0F, 2.5F);
        this.bottomFrontFin.rotationX = (float) (Math.PI / 4);
        this.bottomRearFin = new ModelPart(this, 17, 21);
        this.bottomRearFin.addBox(-2.5F, 0.0F, 0.0F, 5, 1, 1);
        this.bottomRearFin.setPos(0.0F, 22.0F, -2.5F);
        this.bottomRearFin.rotationX = (float) (-Math.PI / 4);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.body.render(k);
        this.leftBlueFin.render(k);
        this.rightBlueFin.render(k);
        this.topFrontFin.render(k);
        this.topRearFin.render(k);
        this.leftSideRearFin.render(k);
        this.rightSideRearFin.render(k);
        this.leftSideFrontFin.render(k);
        this.rightSideFrontFin.render(k);
        this.bottomFrontFin.render(k);
        this.bottomRearFin.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.leftBlueFin.rotationZ = -0.2F + 0.4F * MathHelper.sin(h * 0.2F);
        this.rightBlueFin.rotationZ = 0.2F - 0.4F * MathHelper.sin(h * 0.2F);
    }
}

