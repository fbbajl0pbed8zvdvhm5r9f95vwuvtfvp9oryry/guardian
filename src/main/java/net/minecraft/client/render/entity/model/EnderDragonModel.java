package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;

@Environment(EnvType.CLIENT)
public class EnderDragonModel extends EntityModel {
    private ModelPart head;
    private ModelPart neck;
    private ModelPart jaw;
    private ModelPart body;
    private ModelPart rearLeg;
    private ModelPart frontLeg;
    private ModelPart rearLegTip;
    private ModelPart frontLegTip;
    private ModelPart rearFoot;
    private ModelPart frontFoot;
    private ModelPart wing;
    private ModelPart wingTip;
    private float tickDelta;

    public EnderDragonModel(float var1) {
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.putTexture("body.body", 0, 0);
        this.putTexture("wing.skin", -56, 88);
        this.putTexture("wingtip.skin", -56, 144);
        this.putTexture("rearleg.main", 0, 0);
        this.putTexture("rearfoot.main", 112, 0);
        this.putTexture("rearlegtip.main", 196, 0);
        this.putTexture("head.upperhead", 112, 30);
        this.putTexture("wing.bone", 112, 88);
        this.putTexture("head.upperlip", 176, 44);
        this.putTexture("jaw.jaw", 176, 65);
        this.putTexture("frontleg.main", 112, 104);
        this.putTexture("wingtip.bone", 112, 136);
        this.putTexture("frontfoot.main", 144, 104);
        this.putTexture("neck.box", 192, 104);
        this.putTexture("frontlegtip.main", 226, 138);
        this.putTexture("body.scale", 220, 53);
        this.putTexture("head.scale", 0, 0);
        this.putTexture("neck.scale", 48, 0);
        this.putTexture("head.nostril", 112, 0);
        float var2 = -16.0F;
        this.head = new ModelPart(this, "head");
        this.head.addCuboid("upperlip", -6.0F, -1.0F, -8.0F + var2, 12, 5, 16);
        this.head.addCuboid("upperhead", -8.0F, -8.0F, 6.0F + var2, 16, 16, 16);
        this.head.mirror = true;
        this.head.addCuboid("scale", -5.0F, -12.0F, 12.0F + var2, 2, 4, 6);
        this.head.addCuboid("nostril", -5.0F, -3.0F, -6.0F + var2, 2, 2, 4);
        this.head.mirror = false;
        this.head.addCuboid("scale", 3.0F, -12.0F, 12.0F + var2, 2, 4, 6);
        this.head.addCuboid("nostril", 3.0F, -3.0F, -6.0F + var2, 2, 2, 4);
        this.jaw = new ModelPart(this, "jaw");
        this.jaw.setPivot(0.0F, 4.0F, 8.0F + var2);
        this.jaw.addCuboid("jaw", -6.0F, 0.0F, -16.0F, 12, 4, 16);
        this.head.add(this.jaw);
        this.neck = new ModelPart(this, "neck");
        this.neck.addCuboid("box", -5.0F, -5.0F, -5.0F, 10, 10, 10);
        this.neck.addCuboid("scale", -1.0F, -9.0F, -3.0F, 2, 4, 6);
        this.body = new ModelPart(this, "body");
        this.body.setPivot(0.0F, 4.0F, 8.0F);
        this.body.addCuboid("body", -12.0F, 0.0F, -16.0F, 24, 24, 64);
        this.body.addCuboid("scale", -1.0F, -6.0F, -10.0F, 2, 6, 12);
        this.body.addCuboid("scale", -1.0F, -6.0F, 10.0F, 2, 6, 12);
        this.body.addCuboid("scale", -1.0F, -6.0F, 30.0F, 2, 6, 12);
        this.wing = new ModelPart(this, "wing");
        this.wing.setPivot(-12.0F, 5.0F, 2.0F);
        this.wing.addCuboid("bone", -56.0F, -4.0F, -4.0F, 56, 8, 8);
        this.wing.addCuboid("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
        this.wingTip = new ModelPart(this, "wingtip");
        this.wingTip.setPivot(-56.0F, 0.0F, 0.0F);
        this.wingTip.addCuboid("bone", -56.0F, -2.0F, -2.0F, 56, 4, 4);
        this.wingTip.addCuboid("skin", -56.0F, 0.0F, 2.0F, 56, 0, 56);
        this.wing.add(this.wingTip);
        this.frontLeg = new ModelPart(this, "frontleg");
        this.frontLeg.setPivot(-12.0F, 20.0F, 2.0F);
        this.frontLeg.addCuboid("main", -4.0F, -4.0F, -4.0F, 8, 24, 8);
        this.frontLegTip = new ModelPart(this, "frontlegtip");
        this.frontLegTip.setPivot(0.0F, 20.0F, -1.0F);
        this.frontLegTip.addCuboid("main", -3.0F, -1.0F, -3.0F, 6, 24, 6);
        this.frontLeg.add(this.frontLegTip);
        this.frontFoot = new ModelPart(this, "frontfoot");
        this.frontFoot.setPivot(0.0F, 23.0F, 0.0F);
        this.frontFoot.addCuboid("main", -4.0F, 0.0F, -12.0F, 8, 4, 16);
        this.frontLegTip.add(this.frontFoot);
        this.rearLeg = new ModelPart(this, "rearleg");
        this.rearLeg.setPivot(-16.0F, 16.0F, 42.0F);
        this.rearLeg.addCuboid("main", -8.0F, -4.0F, -8.0F, 16, 32, 16);
        this.rearLegTip = new ModelPart(this, "rearlegtip");
        this.rearLegTip.setPivot(0.0F, 32.0F, -4.0F);
        this.rearLegTip.addCuboid("main", -6.0F, -2.0F, 0.0F, 12, 32, 12);
        this.rearLeg.add(this.rearLegTip);
        this.rearFoot = new ModelPart(this, "rearfoot");
        this.rearFoot.setPivot(0.0F, 31.0F, 4.0F);
        this.rearFoot.addCuboid("main", -9.0F, 0.0F, -20.0F, 18, 6, 24);
        this.rearLegTip.add(this.rearFoot);
    }

    @Override
    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
        this.tickDelta = var4;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        GlStateManager.pushMatrix();
        EnderDragonEntity var8 = (EnderDragonEntity)var1;
        float var9 = var8.prevWingPosition + (var8.wingPosition - var8.prevWingPosition) * this.tickDelta;
        this.jaw.posX = (float)(Math.sin(var9 * (float) Math.PI * 2.0F) + 1.0) * 0.2F;
        float var10 = (float)(Math.sin(var9 * (float) Math.PI * 2.0F - 1.0F) + 1.0);
        var10 = (var10 * var10 * 1.0F + var10 * 2.0F) * 0.05F;
        GlStateManager.translate(0.0F, var10 - 2.0F, -3.0F);
        GlStateManager.rotate(var10 * 2.0F, 1.0F, 0.0F, 0.0F);
        float var11 = -30.0F;
        float var13 = 0.0F;
        float var14 = 1.5F;
        double[] var15 = var8.getSegmentProperties(6, this.tickDelta);
        float var16 = this.clampAngle(var8.getSegmentProperties(5, this.tickDelta)[0] - var8.getSegmentProperties(10, this.tickDelta)[0]);
        float var17 = this.clampAngle(var8.getSegmentProperties(5, this.tickDelta)[0] + var16 / 2.0F);
        var11 += 2.0F;
        float var18 = var9 * (float) Math.PI * 2.0F;
        var11 = 20.0F;
        float var12 = -12.0F;

        for (int var19 = 0; var19 < 5; var19++) {
            double[] var20 = var8.getSegmentProperties(5 - var19, this.tickDelta);
            float var21 = (float)Math.cos(var19 * 0.45F + var18) * 0.15F;
            this.neck.posY = this.clampAngle(var20[0] - var15[0]) * (float) Math.PI / 180.0F * var14;
            this.neck.posX = var21 + (float)(var20[1] - var15[1]) * (float) Math.PI / 180.0F * var14 * 5.0F;
            this.neck.posZ = -this.clampAngle(var20[0] - var17) * (float) Math.PI / 180.0F * var14;
            this.neck.pivotY = var11;
            this.neck.pivotZ = var12;
            this.neck.pivotX = var13;
            var11 = (float)(var11 + Math.sin(this.neck.posX) * 10.0);
            var12 = (float)(var12 - Math.cos(this.neck.posY) * Math.cos(this.neck.posX) * 10.0);
            var13 = (float)(var13 - Math.sin(this.neck.posY) * Math.cos(this.neck.posX) * 10.0);
            this.neck.render(var7);
        }

        this.head.pivotY = var11;
        this.head.pivotZ = var12;
        this.head.pivotX = var13;
        double[] var30 = var8.getSegmentProperties(0, this.tickDelta);
        this.head.posY = this.clampAngle(var30[0] - var15[0]) * (float) Math.PI / 180.0F * 1.0F;
        this.head.posZ = -this.clampAngle(var30[0] - var17) * (float) Math.PI / 180.0F * 1.0F;
        this.head.render(var7);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-var16 * var14 * 1.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.translate(0.0F, -1.0F, 0.0F);
        this.body.posZ = 0.0F;
        this.body.render(var7);

        for (int var32 = 0; var32 < 2; var32++) {
            GlStateManager.enableCull();
            float var34 = var9 * (float) Math.PI * 2.0F;
            this.wing.posX = 0.125F - (float)Math.cos(var34) * 0.2F;
            this.wing.posY = 0.25F;
            this.wing.posZ = (float)(Math.sin(var34) + 0.125) * 0.8F;
            this.wingTip.posZ = -((float)(Math.sin(var34 + 2.0F) + 0.5)) * 0.75F;
            this.rearLeg.posX = 1.0F + var10 * 0.1F;
            this.rearLegTip.posX = 0.5F + var10 * 0.1F;
            this.rearFoot.posX = 0.75F + var10 * 0.1F;
            this.frontLeg.posX = 1.3F + var10 * 0.1F;
            this.frontLegTip.posX = -0.5F - var10 * 0.1F;
            this.frontFoot.posX = 0.75F + var10 * 0.1F;
            this.wing.render(var7);
            this.frontLeg.render(var7);
            this.rearLeg.render(var7);
            GlStateManager.scale(-1.0F, 1.0F, 1.0F);
            if (var32 == 0) {
                GlStateManager.cullFace(1028);
            }
        }

        GlStateManager.popMatrix();
        GlStateManager.cullFace(1029);
        GlStateManager.disableCull();
        float var33 = -((float)Math.sin(var9 * (float) Math.PI * 2.0F)) * 0.0F;
        var18 = var9 * (float) Math.PI * 2.0F;
        var11 = 10.0F;
        var12 = 60.0F;
        var13 = 0.0F;
        var15 = var8.getSegmentProperties(11, this.tickDelta);

        for (int var35 = 0; var35 < 12; var35++) {
            var30 = var8.getSegmentProperties(12 + var35, this.tickDelta);
            var33 = (float)(var33 + Math.sin(var35 * 0.45F + var18) * 0.05F);
            this.neck.posY = (this.clampAngle(var30[0] - var15[0]) * var14 + 180.0F) * (float) Math.PI / 180.0F;
            this.neck.posX = var33 + (float)(var30[1] - var15[1]) * (float) Math.PI / 180.0F * var14 * 5.0F;
            this.neck.posZ = this.clampAngle(var30[0] - var17) * (float) Math.PI / 180.0F * var14;
            this.neck.pivotY = var11;
            this.neck.pivotZ = var12;
            this.neck.pivotX = var13;
            var11 = (float)(var11 + Math.sin(this.neck.posX) * 10.0);
            var12 = (float)(var12 - Math.cos(this.neck.posY) * Math.cos(this.neck.posX) * 10.0);
            var13 = (float)(var13 - Math.sin(this.neck.posY) * Math.cos(this.neck.posX) * 10.0);
            this.neck.render(var7);
        }

        GlStateManager.popMatrix();
    }

    private float clampAngle(double var1) {
        while (var1 >= 180.0) {
            var1 -= 360.0;
        }

        while (var1 < -180.0) {
            var1 += 360.0;
        }

        return (float)var1;
    }
}

