package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CreeperModel extends Model {
    public ModelPart head;
    public ModelPart hat;
    public ModelPart body;
    public ModelPart rightBackLeg;
    public ModelPart leftBackleg;
    public ModelPart rightFrontLeg;
    public ModelPart leftFrontLeg;

    public CreeperModel() {
        this(0.0F);
    }

    public CreeperModel(float var1) {
        byte var2 = 4;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1);
        this.head.setPos(0.0F, var2, 0.0F);
        this.hat = new ModelPart(this, 32, 0);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 + 0.5F);
        this.hat.setPos(0.0F, var2, 0.0F);
        this.body = new ModelPart(this, 16, 16);
        this.body.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.body.setPos(0.0F, var2, 0.0F);
        this.rightBackLeg = new ModelPart(this, 0, 16);
        this.rightBackLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.rightBackLeg.setPos(-2.0F, 12 + var2, 4.0F);
        this.leftBackleg = new ModelPart(this, 0, 16);
        this.leftBackleg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.leftBackleg.setPos(2.0F, 12 + var2, 4.0F);
        this.rightFrontLeg = new ModelPart(this, 0, 16);
        this.rightFrontLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.rightFrontLeg.setPos(-2.0F, 12 + var2, -4.0F);
        this.leftFrontLeg = new ModelPart(this, 0, 16);
        this.leftFrontLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.leftFrontLeg.setPos(2.0F, 12 + var2, -4.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.head.render(var7);
        this.body.render(var7);
        this.rightBackLeg.render(var7);
        this.leftBackleg.render(var7);
        this.rightFrontLeg.render(var7);
        this.leftFrontLeg.render(var7);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.rightBackLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.leftBackleg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.rightFrontLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.leftFrontLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
    }
}

