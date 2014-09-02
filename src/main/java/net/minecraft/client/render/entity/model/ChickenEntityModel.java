package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChickenEntityModel extends EntityModel {
    public ModelPart head;
    public ModelPart torso;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public ModelPart rightWing;
    public ModelPart leftWing;
    public ModelPart beak;
    public ModelPart wattle;

    public ChickenEntityModel() {
        byte var1 = 16;
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-2.0F, -6.0F, -2.0F, 4, 6, 3, 0.0F);
        this.head.setPivot(0.0F, -1 + var1, -4.0F);
        this.beak = new ModelPart(this, 14, 0);
        this.beak.addCuboid(-2.0F, -4.0F, -4.0F, 4, 2, 2, 0.0F);
        this.beak.setPivot(0.0F, -1 + var1, -4.0F);
        this.wattle = new ModelPart(this, 14, 4);
        this.wattle.addCuboid(-1.0F, -2.0F, -3.0F, 2, 2, 2, 0.0F);
        this.wattle.setPivot(0.0F, -1 + var1, -4.0F);
        this.torso = new ModelPart(this, 0, 9);
        this.torso.addCuboid(-3.0F, -4.0F, -3.0F, 6, 8, 6, 0.0F);
        this.torso.setPivot(0.0F, var1, 0.0F);
        this.rightLeg = new ModelPart(this, 26, 0);
        this.rightLeg.addCuboid(-1.0F, 0.0F, -3.0F, 3, 5, 3);
        this.rightLeg.setPivot(-2.0F, 3 + var1, 1.0F);
        this.leftLeg = new ModelPart(this, 26, 0);
        this.leftLeg.addCuboid(-1.0F, 0.0F, -3.0F, 3, 5, 3);
        this.leftLeg.setPivot(1.0F, 3 + var1, 1.0F);
        this.rightWing = new ModelPart(this, 24, 13);
        this.rightWing.addCuboid(0.0F, 0.0F, -3.0F, 1, 4, 6);
        this.rightWing.setPivot(-4.0F, -3 + var1, 0.0F);
        this.leftWing = new ModelPart(this, 24, 13);
        this.leftWing.addCuboid(-1.0F, 0.0F, -3.0F, 1, 4, 6);
        this.leftWing.setPivot(4.0F, -3 + var1, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        if (this.child) {
            float var8 = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 5.0F * var7, 2.0F * var7);
            this.head.render(var7);
            this.beak.render(var7);
            this.wattle.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
            this.torso.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.rightWing.render(var7);
            this.leftWing.render(var7);
            GlStateManager.popMatrix();
        } else {
            this.head.render(var7);
            this.beak.render(var7);
            this.wattle.render(var7);
            this.torso.render(var7);
            this.rightLeg.render(var7);
            this.leftLeg.render(var7);
            this.rightWing.render(var7);
            this.leftWing.render(var7);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.posX = var5 / (180.0F / (float)Math.PI);
        this.head.posY = var4 / (180.0F / (float)Math.PI);
        this.beak.posX = this.head.posX;
        this.beak.posY = this.head.posY;
        this.wattle.posX = this.head.posX;
        this.wattle.posY = this.head.posY;
        this.torso.posX = (float) (Math.PI / 2);
        this.rightLeg.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.leftLeg.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.rightWing.posZ = var3;
        this.leftWing.posZ = -var3;
    }
}

