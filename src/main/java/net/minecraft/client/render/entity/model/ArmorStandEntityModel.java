package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;

@Environment(EnvType.CLIENT)
public class ArmorStandEntityModel extends ArmorStandArmorEntityModel {
    public ModelPart rightTorso;
    public ModelPart leftTorso;
    public ModelPart hip;
    public ModelPart plate;

    public ArmorStandEntityModel() {
        this(0.0F);
    }

    public ArmorStandEntityModel(float var1) {
        super(var1, 64, 64);
        this.head = new ModelPart(this, 0, 0);
        this.head.addCuboid(-1.0F, -7.0F, -1.0F, 2, 7, 2, var1);
        this.head.setPivot(0.0F, 0.0F, 0.0F);
        this.body = new ModelPart(this, 0, 26);
        this.body.addCuboid(-6.0F, 0.0F, -1.5F, 12, 3, 3, var1);
        this.body.setPivot(0.0F, 0.0F, 0.0F);
        this.rightArm = new ModelPart(this, 24, 0);
        this.rightArm.addCuboid(-2.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.rightArm.setPivot(-5.0F, 2.0F, 0.0F);
        this.leftArm = new ModelPart(this, 32, 16);
        this.leftArm.mirror = true;
        this.leftArm.addCuboid(0.0F, -2.0F, -1.0F, 2, 12, 2, var1);
        this.leftArm.setPivot(5.0F, 2.0F, 0.0F);
        this.rightLeg = new ModelPart(this, 8, 0);
        this.rightLeg.addCuboid(-1.0F, 0.0F, -1.0F, 2, 11, 2, var1);
        this.rightLeg.setPivot(-1.9F, 12.0F, 0.0F);
        this.leftLeg = new ModelPart(this, 40, 16);
        this.leftLeg.mirror = true;
        this.leftLeg.addCuboid(-1.0F, 0.0F, -1.0F, 2, 11, 2, var1);
        this.leftLeg.setPivot(1.9F, 12.0F, 0.0F);
        this.rightTorso = new ModelPart(this, 16, 0);
        this.rightTorso.addCuboid(-3.0F, 3.0F, -1.0F, 2, 7, 2, var1);
        this.rightTorso.setPivot(0.0F, 0.0F, 0.0F);
        this.rightTorso.visible = true;
        this.leftTorso = new ModelPart(this, 48, 16);
        this.leftTorso.addCuboid(1.0F, 3.0F, -1.0F, 2, 7, 2, var1);
        this.leftTorso.setPivot(0.0F, 0.0F, 0.0F);
        this.hip = new ModelPart(this, 0, 48);
        this.hip.addCuboid(-4.0F, 10.0F, -1.0F, 8, 2, 2, var1);
        this.hip.setPivot(0.0F, 0.0F, 0.0F);
        this.plate = new ModelPart(this, 0, 32);
        this.plate.addCuboid(-6.0F, 11.0F, -6.0F, 12, 1, 12, var1);
        this.plate.setPivot(0.0F, 12.0F, 0.0F);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        if (var7 instanceof ArmorStandEntity) {
            ArmorStandEntity var8 = (ArmorStandEntity)var7;
            this.leftArm.visible = var8.shouldShowArms();
            this.rightArm.visible = var8.shouldShowArms();
            this.plate.visible = !var8.hasNoBasePlate();
            this.leftLeg.setPivot(1.9F, 12.0F, 0.0F);
            this.rightLeg.setPivot(-1.9F, 12.0F, 0.0F);
            this.rightTorso.posX = (float) (Math.PI / 180.0) * var8.getBodyAngle().getPitch();
            this.rightTorso.posY = (float) (Math.PI / 180.0) * var8.getBodyAngle().getYaw();
            this.rightTorso.posZ = (float) (Math.PI / 180.0) * var8.getBodyAngle().getRoll();
            this.leftTorso.posX = (float) (Math.PI / 180.0) * var8.getBodyAngle().getPitch();
            this.leftTorso.posY = (float) (Math.PI / 180.0) * var8.getBodyAngle().getYaw();
            this.leftTorso.posZ = (float) (Math.PI / 180.0) * var8.getBodyAngle().getRoll();
            this.hip.posX = (float) (Math.PI / 180.0) * var8.getBodyAngle().getPitch();
            this.hip.posY = (float) (Math.PI / 180.0) * var8.getBodyAngle().getYaw();
            this.hip.posZ = (float) (Math.PI / 180.0) * var8.getBodyAngle().getRoll();
            float var9 = (var8.getLeftLegAngle().getPitch() + var8.getRightLegAngle().getPitch()) / 2.0F;
            float var10 = (var8.getLeftLegAngle().getYaw() + var8.getRightLegAngle().getYaw()) / 2.0F;
            float var11 = (var8.getLeftLegAngle().getRoll() + var8.getRightLegAngle().getRoll()) / 2.0F;
            this.plate.posX = 0.0F;
            this.plate.posY = (float) (Math.PI / 180.0) * -var7.yaw;
            this.plate.posZ = 0.0F;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.render(var1, var2, var3, var4, var5, var6, var7);
        GlStateManager.pushMatrix();
        if (this.child) {
            float var8 = 2.0F;
            GlStateManager.scale(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translate(0.0F, 24.0F * var7, 0.0F);
            this.rightTorso.render(var7);
            this.leftTorso.render(var7);
            this.hip.render(var7);
            this.plate.render(var7);
        } else {
            if (var1.isSneaking()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }

            this.rightTorso.render(var7);
            this.leftTorso.render(var7);
            this.hip.render(var7);
            this.plate.render(var7);
        }

        GlStateManager.popMatrix();
    }

    @Override
    public void setArmAngle(float var1) {
        boolean var2 = this.rightArm.visible;
        this.rightArm.visible = true;
        super.setArmAngle(var1);
        this.rightArm.visible = var2;
    }
}

