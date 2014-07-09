package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChickenModel extends Model {
    public ModelPart head;
    public ModelPart body;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public ModelPart rightWing;
    public ModelPart leftWing;
    public ModelPart beak;
    public ModelPart waddle;

    public ChickenModel() {
        byte var1 = 16;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
        this.head.setPos(0.0F, -1 + var1, -4.0F);
        this.beak = new ModelPart(this, 14, 0);
        this.beak.addBox(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
        this.beak.setPos(0.0F, -1 + var1, -4.0F);
        this.waddle = new ModelPart(this, 14, 4);
        this.waddle.addBox(-1.0F, -2.0F, -3.0F, 2, 2, 2, 0.0F);
        this.waddle.setPos(0.0F, -1 + var1, -4.0F);
        this.body = new ModelPart(this, 0, 9);
        this.body.addBox(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
        this.body.setPos(0.0F, var1, 0.0F);
        this.rightLeg = new ModelPart(this, 26, 0);
        this.rightLeg.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3);
        this.rightLeg.setPos(-2.0F, 3 + var1, 1.0F);
        this.leftLeg = new ModelPart(this, 26, 0);
        this.leftLeg.addBox(-1.0F, 0.0F, -3.0F, 3, 5, 3);
        this.leftLeg.setPos(1.0F, 3 + var1, 1.0F);
        this.rightWing = new ModelPart(this, 24, 13);
        this.rightWing.addBox(0.0F, 0.0F, -3.0F, 1, 4, 6);
        this.rightWing.setPos(-4.0F, -3 + var1, 0.0F);
        this.leftWing = new ModelPart(this, 24, 13);
        this.leftWing.addBox(-1.0F, 0.0F, -3.0F, 1, 4, 6);
        this.leftWing.setPos(4.0F, -3 + var1, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, 5.0F * var7, 2.0F * var7);
            this.head.render(var7);
            this.beak.render(var7);
            this.waddle.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.rightWing.render(var7);
            this.leftWing.render(var7);
            GlStateManager.popMatrix();
        } else {
            this.head.render(var7);
            this.beak.render(var7);
            this.waddle.render(var7);
            this.body.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.rightWing.render(var7);
            this.leftWing.render(var7);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.beak.rotationX = this.head.rotationX;
        this.beak.rotationY = this.head.rotationY;
        this.waddle.rotationX = this.head.rotationX;
        this.waddle.rotationY = this.head.rotationY;
        this.body.rotationX = (float) (Math.PI / 2);
        this.rightLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.leftLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.rightWing.rotationZ = var3;
        this.leftWing.rotationZ = -var3;
    }
}

