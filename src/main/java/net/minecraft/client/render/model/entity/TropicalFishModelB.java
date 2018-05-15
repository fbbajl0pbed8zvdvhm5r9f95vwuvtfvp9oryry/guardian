package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TropicalFishModelB extends Model {
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart topFin;
    private final ModelPart bottomFin;

    public TropicalFishModelB() {
        this(0.0F);
    }

    public TropicalFishModelB(float f) {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 19;
        this.body = new ModelPart(this, 0, 20);
        this.body.addBox(-1.0F, -3.0F, -3.0F, 2, 6, 6, f);
        this.body.setPos(0.0F, 19.0F, 0.0F);
        this.tail = new ModelPart(this, 21, 16);
        this.tail.addBox(0.0F, -3.0F, 0.0F, 0, 6, 5, f);
        this.tail.setPos(0.0F, 19.0F, 3.0F);
        this.leftFin = new ModelPart(this, 2, 16);
        this.leftFin.addBox(-2.0F, 0.0F, 0.0F, 2, 2, 0, f);
        this.leftFin.setPos(-1.0F, 20.0F, 0.0F);
        this.leftFin.rotationY = (float) (Math.PI / 4);
        this.rightFin = new ModelPart(this, 2, 12);
        this.rightFin.addBox(0.0F, 0.0F, 0.0F, 2, 2, 0, f);
        this.rightFin.setPos(1.0F, 20.0F, 0.0F);
        this.rightFin.rotationY = (float) (-Math.PI / 4);
        this.topFin = new ModelPart(this, 20, 11);
        this.topFin.addBox(0.0F, -4.0F, 0.0F, 0, 4, 6, f);
        this.topFin.setPos(0.0F, 16.0F, -3.0F);
        this.bottomFin = new ModelPart(this, 20, 21);
        this.bottomFin.addBox(0.0F, 0.0F, 0.0F, 0, 4, 6, f);
        this.bottomFin.setPos(0.0F, 22.0F, -3.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.body.render(k);
        this.tail.render(k);
        this.leftFin.render(k);
        this.rightFin.render(k);
        this.topFin.render(k);
        this.bottomFin.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = 1.0F;
        if (!entity.isInWater()) {
            l = 1.5F;
        }

        this.tail.rotationY = -l * 0.45F * MathHelper.sin(0.6F * h);
    }
}

