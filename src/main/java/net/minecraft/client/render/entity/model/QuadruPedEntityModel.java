package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class QuadruPedEntityModel extends EntityModel {
    public ModelPart head;
    public ModelPart torso;
    public ModelPart backRightLeg;
    public ModelPart backLeftLeg;
    public ModelPart frontRightLeg;
    public ModelPart frontLeftLeg;
    protected float field_1514 = 8.0F;
    protected float field_1515 = 4.0F;

    public QuadruPedEntityModel(int var1, float var2) {
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-4.0F, -4.0F, -8.0F, 8, 8, 8, var2);
        this.head.setPivot(0.0F, 18 - var1, -6.0F);
        this.torso = new ModelPart(this, 28, 8);
        this.torso.addCuboid(-5.0F, -10.0F, -7.0F, 10, 16, 8, var2);
        this.torso.setPivot(0.0F, 17 - var1, 2.0F);
        this.backRightLeg = new ModelPart(this, 0, 16);
        this.backRightLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.backRightLeg.setPivot(-3.0F, 24 - var1, 7.0F);
        this.backLeftLeg = new ModelPart(this, 0, 16);
        this.backLeftLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.backLeftLeg.setPivot(3.0F, 24 - var1, 7.0F);
        this.frontRightLeg = new ModelPart(this, 0, 16);
        this.frontRightLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.frontRightLeg.setPivot(-3.0F, 24 - var1, -5.0F);
        this.frontLeftLeg = new ModelPart(this, 0, 16);
        this.frontLeftLeg.addCuboid(-2.0F, 0.0F, -2.0F, 4, var1, 4, var2);
        this.frontLeftLeg.setPivot(3.0F, 24 - var1, -5.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        if (this.child) {
            float var8 = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, this.field_1514 * var7, this.field_1515 * var7);
            this.head.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
            this.torso.render(var7);
            this.backRightLeg.render(var7);
            this.backLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
            GlStateManager.popMatrix();
        } else {
            this.head.render(var7);
            this.torso.render(var7);
            this.backRightLeg.render(var7);
            this.backLeftLeg.render(var7);
            this.frontRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = 180.0F / (float)Math.PI;
        this.head.posX = var5 / (180.0F / (float)Math.PI);
        this.head.posY = var4 / (180.0F / (float)Math.PI);
        this.torso.posX = (float) (Math.PI / 2);
        this.backRightLeg.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
        this.backLeftLeg.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.frontRightLeg.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.frontLeftLeg.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2;
    }
}

