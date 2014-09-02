package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class PlayerEntityModel extends BiPedModel {
    public ModelPart leftSleeve;
    public ModelPart rightSleeve;
    public ModelPart leftPants;
    public ModelPart rightPants;
    public ModelPart jacket;
    private ModelPart cloak;
    private ModelPart ear;
    private boolean thinArms;

    public PlayerEntityModel(float var1, boolean var2) {
        super(var1, 0.0F, 64, 64);
        this.thinArms = var2;
        this.ear = new ModelPart(this, 24, 0);
        this.ear.addCuboid(-3.0F, -6.0F, -1.0F, 6, 6, 1, var1);
        this.cloak = new ModelPart(this, 0, 0);
        this.cloak.setTextureSize(64, 32);
        this.cloak.addCuboid(-5.0F, 0.0F, -1.0F, 10, 16, 1, var1);
        if (var2) {
            this.leftArm = new ModelPart(this, 32, 48);
            this.leftArm.addCuboid(-1.0F, -2.0F, -2.0F, 3, 12, 4, var1);
            this.leftArm.setPivot(5.0F, 2.5F, 0.0F);
            this.rightArm = new ModelPart(this, 40, 16);
            this.rightArm.addCuboid(-2.0F, -2.0F, -2.0F, 3, 12, 4, var1);
            this.rightArm.setPivot(-5.0F, 2.5F, 0.0F);
            this.leftSleeve = new ModelPart(this, 48, 48);
            this.leftSleeve.addCuboid(-1.0F, -2.0F, -2.0F, 3, 12, 4, var1 + 0.25F);
            this.leftSleeve.setPivot(5.0F, 2.5F, 0.0F);
            this.rightSleeve = new ModelPart(this, 40, 32);
            this.rightSleeve.addCuboid(-2.0F, -2.0F, -2.0F, 3, 12, 4, var1 + 0.25F);
            this.rightSleeve.setPivot(-5.0F, 2.5F, 10.0F);
        } else {
            this.leftArm = new ModelPart(this, 32, 48);
            this.leftArm.addCuboid(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
            this.leftArm.setPivot(5.0F, 2.0F, 0.0F);
            this.leftSleeve = new ModelPart(this, 48, 48);
            this.leftSleeve.addCuboid(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
            this.leftSleeve.setPivot(5.0F, 2.0F, 0.0F);
            this.rightSleeve = new ModelPart(this, 40, 32);
            this.rightSleeve.addCuboid(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
            this.rightSleeve.setPivot(-5.0F, 2.0F, 10.0F);
        }

        this.leftLeg = new ModelPart(this, 16, 48);
        this.leftLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.leftLeg.setPivot(1.9F, 12.0F, 0.0F);
        this.leftPants = new ModelPart(this, 0, 48);
        this.leftPants.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.leftPants.setPivot(1.9F, 12.0F, 0.0F);
        this.rightPants = new ModelPart(this, 0, 32);
        this.rightPants.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.rightPants.setPivot(-1.9F, 12.0F, 0.0F);
        this.jacket = new ModelPart(this, 16, 32);
        this.jacket.addCuboid(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1 + 0.25F);
        this.jacket.setPivot(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.render(var1, var2, var3, var4, var5, var6, var7);
        GlStateManager.pushMatrix();
        if (this.child) {
            float var8 = 2.0F;
            GlStateManager.scale(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
            this.leftPants.render(var7);
            this.rightPants.render(var7);
            this.leftSleeve.render(var7);
            this.rightSleeve.render(var7);
            this.jacket.render(var7);
        } else {
            if (var1.isSneaking()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }

            this.leftPants.render(var7);
            this.rightPants.render(var7);
            this.leftSleeve.render(var7);
            this.rightSleeve.render(var7);
            this.jacket.render(var7);
        }

        GlStateManager.popMatrix();
    }

    public void renderEars(float var1) {
        copyModelPart(this.head, this.ear);
        this.ear.pivotX = 0.0F;
        this.ear.pivotY = 0.0F;
        this.ear.render(var1);
    }

    public void renderCape(float var1) {
        this.cloak.render(var1);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        copyModelPart(this.leftLeg, this.leftPants);
        copyModelPart(this.rightLeg, this.rightPants);
        copyModelPart(this.leftArm, this.leftSleeve);
        copyModelPart(this.rightArm, this.rightSleeve);
        copyModelPart(this.body, this.jacket);
        if (var7.isSneaking()) {
            this.cloak.pivotY = 2.0F;
        } else {
            this.cloak.pivotY = 0.0F;
        }
    }

    public void renderRightArm() {
        this.rightArm.render(0.0625F);
        this.rightSleeve.render(0.0625F);
    }

    public void renderLeftArm() {
        this.leftArm.render(0.0625F);
        this.leftSleeve.render(0.0625F);
    }

    @Override
    public void setVisible(boolean var1) {
        super.setVisible(var1);
        this.leftSleeve.visible = var1;
        this.rightSleeve.visible = var1;
        this.leftPants.visible = var1;
        this.rightPants.visible = var1;
        this.jacket.visible = var1;
        this.cloak.visible = var1;
        this.ear.visible = var1;
    }

    @Override
    public void setArmAngle(float var1) {
        if (this.thinArms) {
            this.rightArm.pivotX++;
            this.rightArm.preRender(var1);
            this.rightArm.pivotX--;
        } else {
            this.rightArm.preRender(var1);
        }
    }
}

