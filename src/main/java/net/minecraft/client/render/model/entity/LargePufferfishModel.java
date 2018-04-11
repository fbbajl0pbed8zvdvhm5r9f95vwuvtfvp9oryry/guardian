package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class LargePufferfishModel extends Model {
    private final ModelPart body;
    private final ModelPart leftBlueFin;
    private final ModelPart rightBlueFin;
    private final ModelPart topFrontFin;
    private final ModelPart topMidFin;
    private final ModelPart topRearFin;
    private final ModelPart leftSideFrontFin;
    private final ModelPart rightSideFrontFin;
    private final ModelPart bottomFrontFin;
    private final ModelPart bottomMidFin;
    private final ModelPart bottomRearFin;
    private final ModelPart leftSideRearFin;
    private final ModelPart rightSideRearFin;

    public LargePufferfishModel() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 22;
        this.body = new ModelPart(this, 0, 0);
        this.body.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);
        this.body.setPos(0.0F, 22.0F, 0.0F);
        this.leftBlueFin = new ModelPart(this, 24, 0);
        this.leftBlueFin.addBox(-2.0F, 0.0F, -1.0F, 2, 1, 2);
        this.leftBlueFin.setPos(-4.0F, 15.0F, -2.0F);
        this.rightBlueFin = new ModelPart(this, 24, 3);
        this.rightBlueFin.addBox(0.0F, 0.0F, -1.0F, 2, 1, 2);
        this.rightBlueFin.setPos(4.0F, 15.0F, -2.0F);
        this.topFrontFin = new ModelPart(this, 15, 17);
        this.topFrontFin.addBox(-4.0F, -1.0F, 0.0F, 8, 1, 0);
        this.topFrontFin.setPos(0.0F, 14.0F, -4.0F);
        this.topFrontFin.rotationX = (float) (Math.PI / 4);
        this.topMidFin = new ModelPart(this, 14, 16);
        this.topMidFin.addBox(-4.0F, -1.0F, 0.0F, 8, 1, 1);
        this.topMidFin.setPos(0.0F, 14.0F, 0.0F);
        this.topRearFin = new ModelPart(this, 23, 18);
        this.topRearFin.addBox(-4.0F, -1.0F, 0.0F, 8, 1, 0);
        this.topRearFin.setPos(0.0F, 14.0F, 4.0F);
        this.topRearFin.rotationX = (float) (-Math.PI / 4);
        this.leftSideFrontFin = new ModelPart(this, 5, 17);
        this.leftSideFrontFin.addBox(-1.0F, -8.0F, 0.0F, 1, 8, 0);
        this.leftSideFrontFin.setPos(-4.0F, 22.0F, -4.0F);
        this.leftSideFrontFin.rotationY = (float) (-Math.PI / 4);
        this.rightSideFrontFin = new ModelPart(this, 1, 17);
        this.rightSideFrontFin.addBox(0.0F, -8.0F, 0.0F, 1, 8, 0);
        this.rightSideFrontFin.setPos(4.0F, 22.0F, -4.0F);
        this.rightSideFrontFin.rotationY = (float) (Math.PI / 4);
        this.bottomFrontFin = new ModelPart(this, 15, 20);
        this.bottomFrontFin.addBox(-4.0F, 0.0F, 0.0F, 8, 1, 0);
        this.bottomFrontFin.setPos(0.0F, 22.0F, -4.0F);
        this.bottomFrontFin.rotationX = (float) (-Math.PI / 4);
        this.bottomRearFin = new ModelPart(this, 15, 20);
        this.bottomRearFin.addBox(-4.0F, 0.0F, 0.0F, 8, 1, 0);
        this.bottomRearFin.setPos(0.0F, 22.0F, 0.0F);
        this.bottomMidFin = new ModelPart(this, 15, 20);
        this.bottomMidFin.addBox(-4.0F, 0.0F, 0.0F, 8, 1, 0);
        this.bottomMidFin.setPos(0.0F, 22.0F, 4.0F);
        this.bottomMidFin.rotationX = (float) (Math.PI / 4);
        this.leftSideRearFin = new ModelPart(this, 9, 17);
        this.leftSideRearFin.addBox(-1.0F, -8.0F, 0.0F, 1, 8, 0);
        this.leftSideRearFin.setPos(-4.0F, 22.0F, 4.0F);
        this.leftSideRearFin.rotationY = (float) (Math.PI / 4);
        this.rightSideRearFin = new ModelPart(this, 9, 17);
        this.rightSideRearFin.addBox(0.0F, -8.0F, 0.0F, 1, 8, 0);
        this.rightSideRearFin.setPos(4.0F, 22.0F, 4.0F);
        this.rightSideRearFin.rotationY = (float) (-Math.PI / 4);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.body.render(k);
        this.leftBlueFin.render(k);
        this.rightBlueFin.render(k);
        this.topFrontFin.render(k);
        this.topMidFin.render(k);
        this.topRearFin.render(k);
        this.leftSideFrontFin.render(k);
        this.rightSideFrontFin.render(k);
        this.bottomFrontFin.render(k);
        this.bottomRearFin.render(k);
        this.bottomMidFin.render(k);
        this.leftSideRearFin.render(k);
        this.rightSideRearFin.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.leftBlueFin.rotationZ = -0.2F + 0.4F * MathHelper.sin(h * 0.2F);
        this.rightBlueFin.rotationZ = 0.2F - 0.4F * MathHelper.sin(h * 0.2F);
    }
}

