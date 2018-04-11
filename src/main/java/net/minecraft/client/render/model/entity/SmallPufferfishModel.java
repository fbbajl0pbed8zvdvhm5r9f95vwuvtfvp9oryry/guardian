package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SmallPufferfishModel extends Model {
    private final ModelPart body;
    private final ModelPart leftEye;
    private final ModelPart rightEye;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart rearFin;

    public SmallPufferfishModel() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 23;
        this.body = new ModelPart(this, 0, 27);
        this.body.addBox(-1.5F, -2.0F, -1.5F, 3, 2, 3);
        this.body.setPos(0.0F, 23.0F, 0.0F);
        this.leftEye = new ModelPart(this, 24, 6);
        this.leftEye.addBox(-1.5F, 0.0F, -1.5F, 1, 1, 1);
        this.leftEye.setPos(0.0F, 20.0F, 0.0F);
        this.rightEye = new ModelPart(this, 28, 6);
        this.rightEye.addBox(0.5F, 0.0F, -1.5F, 1, 1, 1);
        this.rightEye.setPos(0.0F, 20.0F, 0.0F);
        this.rearFin = new ModelPart(this, -3, 0);
        this.rearFin.addBox(-1.5F, 0.0F, 0.0F, 3, 0, 3);
        this.rearFin.setPos(0.0F, 22.0F, 1.5F);
        this.leftFin = new ModelPart(this, 25, 0);
        this.leftFin.addBox(-1.0F, 0.0F, 0.0F, 1, 0, 2);
        this.leftFin.setPos(-1.5F, 22.0F, -1.5F);
        this.rightFin = new ModelPart(this, 25, 0);
        this.rightFin.addBox(0.0F, 0.0F, 0.0F, 1, 0, 2);
        this.rightFin.setPos(1.5F, 22.0F, -1.5F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.body.render(k);
        this.leftEye.render(k);
        this.rightEye.render(k);
        this.rearFin.render(k);
        this.leftFin.render(k);
        this.rightFin.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.leftFin.rotationZ = -0.2F + 0.4F * MathHelper.sin(h * 0.2F);
        this.rightFin.rotationZ = 0.2F - 0.4F * MathHelper.sin(h * 0.2F);
    }
}

