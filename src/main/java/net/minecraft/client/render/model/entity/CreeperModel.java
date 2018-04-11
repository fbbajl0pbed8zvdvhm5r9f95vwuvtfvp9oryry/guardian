package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CreeperModel extends Model {
    private final ModelPart head;
    private final ModelPart hat;
    private final ModelPart body;
    private final ModelPart rightBackLeg;
    private final ModelPart leftBackleg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public CreeperModel() {
        this(0.0F);
    }

    public CreeperModel(float f) {
        int i = 6;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f);
        this.head.setPos(0.0F, 6.0F, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, f + 0.5F);
        this.hat.setPos(0.0F, 6.0F, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, f);
        this.body.setPos(0.0F, 6.0F, 0.0F);
        this.rightBackLeg = new ModelPart(this, 0, 16);
        this.rightBackLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
        this.rightBackLeg.setPos(-2.0F, 18.0F, 4.0F);
        this.leftBackleg = new ModelPart(this, 0, 16);
        this.leftBackleg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
        this.leftBackleg.setPos(2.0F, 18.0F, 4.0F);
        this.rightFrontLeg = new ModelPart(this, 0, 16);
        this.rightFrontLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
        this.rightFrontLeg.setPos(-2.0F, 18.0F, -4.0F);
        this.leftFrontLeg = new ModelPart(this, 0, 16);
        this.leftFrontLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, f);
        this.leftFrontLeg.setPos(2.0F, 18.0F, -4.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.head.render(k);
        this.body.render(k);
        this.rightBackLeg.render(k);
        this.leftBackleg.render(k);
        this.rightFrontLeg.render(k);
        this.leftFrontLeg.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        this.rightBackLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
        this.leftBackleg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.rightFrontLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g;
        this.leftFrontLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g;
    }
}

