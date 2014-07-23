package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class PlayerModel extends HumanoidModel {
    public ModelPart leftSleeve;
    public ModelPart rightSleeve;
    public ModelPart leftPants;
    public ModelPart rightPants;
    public ModelPart jacket;
    private ModelPart cape;
    private ModelPart ears;
    private boolean thinArms;

    public PlayerModel(float var1, boolean var2) {
        super(var1, 0.0F, 64, 64);
        this.thinArms = var2;
        this.ears = new ModelPart(this, 24, 0);
        this.ears.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, var1);
        this.cape = new ModelPart(this, 0, 0);
        this.cape.setTextureSize(64, 32);
        this.cape.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, var1);
        if (var2) {
            this.leftArm = new ModelPart(this, 32, 48);
            this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, var1);
            this.leftArm.setPos(5.0F, 2.5F, 0.0F);
            this.rightArm = new ModelPart(this, 40, 16);
            this.rightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, var1);
            this.rightArm.setPos(-5.0F, 2.5F, 0.0F);
            this.leftSleeve = new ModelPart(this, 48, 48);
            this.leftSleeve.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, var1 + 0.25F);
            this.leftSleeve.setPos(5.0F, 2.5F, 0.0F);
            this.rightSleeve = new ModelPart(this, 40, 32);
            this.rightSleeve.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, var1 + 0.25F);
            this.rightSleeve.setPos(-5.0F, 2.5F, 10.0F);
        } else {
            this.leftArm = new ModelPart(this, 32, 48);
            this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
            this.leftArm.setPos(5.0F, 2.0F, 0.0F);
            this.leftSleeve = new ModelPart(this, 48, 48);
            this.leftSleeve.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
            this.leftSleeve.setPos(5.0F, 2.0F, 0.0F);
            this.rightSleeve = new ModelPart(this, 40, 32);
            this.rightSleeve.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
            this.rightSleeve.setPos(-5.0F, 2.0F, 10.0F);
        }

        this.leftLeg = new ModelPart(this, 16, 48);
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
        this.leftPants = new ModelPart(this, 0, 48);
        this.leftPants.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.leftPants.setPos(1.9F, 12.0F, 0.0F);
        this.rightPants = new ModelPart(this, 0, 32);
        this.rightPants.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.rightPants.setPos(-1.9F, 12.0F, 0.0F);
        this.jacket = new ModelPart(this, 16, 32);
        this.jacket.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1 + 0.25F);
        this.jacket.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.render(var1, var2, var3, var4, var5, var6, var7);
        GlStateManager.pushMatrix();
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.leftPants.render(var7);
            this.rightPants.render(var7);
            this.leftSleeve.render(var7);
            this.rightSleeve.render(var7);
            this.jacket.render(var7);
        } else {
            if (var1.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.2F, 0.0F);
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
        copyRotation(this.head, this.ears);
        this.ears.x = 0.0F;
        this.ears.y = 0.0F;
        this.ears.render(var1);
    }

    public void renderCape(float var1) {
        this.cape.render(var1);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        copyRotation(this.leftLeg, this.leftPants);
        copyRotation(this.rightLeg, this.rightPants);
        copyRotation(this.leftArm, this.leftSleeve);
        copyRotation(this.rightArm, this.rightSleeve);
        copyRotation(this.body, this.jacket);
        if (var7.isSneaking()) {
            this.cape.y = 2.0F;
        } else {
            this.cape.y = 0.0F;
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
        this.cape.visible = var1;
        this.ears.visible = var1;
    }

    @Override
    public void translateRightArm(float var1) {
        if (this.thinArms) {
            this.rightArm.x++;
            this.rightArm.transform(var1);
            this.rightArm.x--;
        } else {
            this.rightArm.transform(var1);
        }
    }
}

