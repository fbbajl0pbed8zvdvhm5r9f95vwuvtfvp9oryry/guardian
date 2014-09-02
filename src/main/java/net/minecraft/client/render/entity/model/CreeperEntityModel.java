package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CreeperEntityModel extends EntityModel {
    public ModelPart head;
    public ModelPart helmet;
    public ModelPart torso;
    public ModelPart rightBackLeg;
    public ModelPart leftBackLeg;
    public ModelPart rightFrontLeg;
    public ModelPart leftFrontLeg;

    public CreeperEntityModel() {
        this(0.0F);
    }

    public CreeperEntityModel(float var1) {
        byte var2 = 6;
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1);
        this.head.setPivot(0.0F, var2, 0.0F);
        this.helmet = new ModelPart(this, 32, 0);
        this.helmet.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 + 0.5F);
        this.helmet.setPivot(0.0F, var2, 0.0F);
        this.torso = new ModelPart(this, 16, 16);
        this.torso.addCuboid(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.torso.setPivot(0.0F, var2, 0.0F);
        this.rightBackLeg = new ModelPart(this, 0, 16);
        this.rightBackLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.rightBackLeg.setPivot(-2.0F, 12 + var2, 4.0F);
        this.leftBackLeg = new ModelPart(this, 0, 16);
        this.leftBackLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.leftBackLeg.setPivot(2.0F, 12 + var2, 4.0F);
        this.rightFrontLeg = new ModelPart(this, 0, 16);
        this.rightFrontLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.rightFrontLeg.setPivot(-2.0F, 12 + var2, -4.0F);
        this.leftFrontLeg = new ModelPart(this, 0, 16);
        this.leftFrontLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 6, 4, var1);
        this.leftFrontLeg.setPivot(2.0F, 12 + var2, -4.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.head.render(var7);
        this.torso.render(var7);
        this.rightBackLeg.render(var7);
        this.leftBackLeg.render(var7);
        this.rightFrontLeg.render(var7);
        this.leftFrontLeg.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.posY = var4 / (180.0F / (float)Math.PI);
        this.head.posX = var5 / (180.0F / (float)Math.PI);
        this.rightBackLeg.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.leftBackLeg.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.rightFrontLeg.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.leftFrontLeg.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
    }
}

