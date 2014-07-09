package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class OcelotModel extends Model {
    ModelPart backLeftLeg;
    ModelPart backRightLeg;
    ModelPart frontLeftLeg;
    ModelPart frontrightLeg;
    ModelPart upperTail;
    ModelPart lowerTail;
    ModelPart head;
    ModelPart body;
    int state = 1;

    public OcelotModel() {
        this.setTexturePos("head.main", 0, 0);
        this.setTexturePos("head.nose", 0, 24);
        this.setTexturePos("head.ear1", 0, 10);
        this.setTexturePos("head.ear2", 6, 10);
        this.head = new ModelPart(this, "head");
        this.head.addBox("main", -2.5F, -2.0F, -3.0F, 5, 4, 5);
        this.head.addBox("nose", -1.5F, 0.0F, -4.0F, 3, 2, 2);
        this.head.addBox("ear1", -2.0F, -3.0F, 0.0F, 1, 1, 2);
        this.head.addBox("ear2", 1.0F, -3.0F, 0.0F, 1, 1, 2);
        this.head.setPos(0.0F, 15.0F, -9.0F);
        this.body = new ModelPart(this, 20, 0);
        this.body.addBox(-2.0F, 3.0F, -8.0F, 4, 16, 6, 0.0F);
        this.body.setPos(0.0F, 12.0F, -10.0F);
        this.upperTail = new ModelPart(this, 0, 15);
        this.upperTail.addBox(-0.5F, 0.0F, 0.0F, 1, 8, 1);
        this.upperTail.rotationX = 0.9F;
        this.upperTail.setPos(0.0F, 15.0F, 8.0F);
        this.lowerTail = new ModelPart(this, 4, 15);
        this.lowerTail.addBox(-0.5F, 0.0F, 0.0F, 1, 8, 1);
        this.lowerTail.setPos(0.0F, 20.0F, 14.0F);
        this.backLeftLeg = new ModelPart(this, 8, 13);
        this.backLeftLeg.addBox(-1.0F, 0.0F, 1.0F, 2, 6, 2);
        this.backLeftLeg.setPos(1.1F, 18.0F, 5.0F);
        this.backRightLeg = new ModelPart(this, 8, 13);
        this.backRightLeg.addBox(-1.0F, 0.0F, 1.0F, 2, 6, 2);
        this.backRightLeg.setPos(-1.1F, 18.0F, 5.0F);
        this.frontLeftLeg = new ModelPart(this, 40, 0);
        this.frontLeftLeg.addBox(-1.0F, 0.0F, 0.0F, 2, 10, 2);
        this.frontLeftLeg.setPos(1.2F, 13.8F, -5.0F);
        this.frontrightLeg = new ModelPart(this, 40, 0);
        this.frontrightLeg.addBox(-1.0F, 0.0F, 0.0F, 2, 10, 2);
        this.frontrightLeg.setPos(-1.2F, 13.8F, -5.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        if (this.isBaby) {
            float var8 = 2.0F;
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.5F / var8, 1.5F / var8, 1.5F / var8);
            GlStateManager.translatef(0.0F, 10.0F * var7, 4.0F * var7);
            this.head.render(var7);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GlStateManager.translatef(0.0F, 24.0F * var7, 0.0F);
            this.body.render(var7);
            this.backLeftLeg.render(var7);
            this.backRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
            this.frontrightLeg.render(var7);
            this.upperTail.render(var7);
            this.lowerTail.render(var7);
            GlStateManager.popMatrix();
        } else {
            this.head.render(var7);
            this.body.render(var7);
            this.upperTail.render(var7);
            this.lowerTail.render(var7);
            this.backLeftLeg.render(var7);
            this.backRightLeg.render(var7);
            this.frontLeftLeg.render(var7);
            this.frontrightLeg.render(var7);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        if (this.state != 3) {
            this.body.rotationX = (float) (Math.PI / 2);
            if (this.state == 2) {
                this.backLeftLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.0F * var2;
                this.backRightLeg.rotationX = MathHelper.cos(var1 * 0.6662F + 0.3F) * 1.0F * var2;
                this.frontLeftLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI + 0.3F) * 1.0F * var2;
                this.frontrightLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.0F * var2;
                this.lowerTail.rotationX = 1.7278761F + (float) (Math.PI / 10) * MathHelper.cos(var1) * var2;
            } else {
                this.backLeftLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.0F * var2;
                this.backRightLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.0F * var2;
                this.frontLeftLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.0F * var2;
                this.frontrightLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.0F * var2;
                if (this.state == 1) {
                    this.lowerTail.rotationX = 1.7278761F + (float) (Math.PI / 4) * MathHelper.cos(var1) * var2;
                } else {
                    this.lowerTail.rotationX = 1.7278761F + 0.47123894F * MathHelper.cos(var1) * var2;
                }
            }
        }
    }

    @Override
    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
        OcelotEntity var5 = (OcelotEntity)var1;
        this.body.y = 12.0F;
        this.body.z = -10.0F;
        this.head.y = 15.0F;
        this.head.z = -9.0F;
        this.upperTail.y = 15.0F;
        this.upperTail.z = 8.0F;
        this.lowerTail.y = 20.0F;
        this.lowerTail.z = 14.0F;
        this.frontLeftLeg.y = this.frontrightLeg.y = 13.8F;
        this.frontLeftLeg.z = this.frontrightLeg.z = -5.0F;
        this.backLeftLeg.y = this.backRightLeg.y = 18.0F;
        this.backLeftLeg.z = this.backRightLeg.z = 5.0F;
        this.upperTail.rotationX = 0.9F;
        if (var5.isSneaking()) {
            this.body.y++;
            this.head.y += 2.0F;
            this.upperTail.y++;
            this.lowerTail.y += -4.0F;
            this.lowerTail.z += 2.0F;
            this.upperTail.rotationX = (float) (Math.PI / 2);
            this.lowerTail.rotationX = (float) (Math.PI / 2);
            this.state = 0;
        } else if (var5.isSprinting()) {
            this.lowerTail.y = this.upperTail.y;
            this.lowerTail.z += 2.0F;
            this.upperTail.rotationX = (float) (Math.PI / 2);
            this.lowerTail.rotationX = (float) (Math.PI / 2);
            this.state = 2;
        } else if (var5.isSitting()) {
            this.body.rotationX = (float) (Math.PI / 4);
            this.body.y += -4.0F;
            this.body.z += 5.0F;
            this.head.y += -3.3F;
            this.head.z++;
            this.upperTail.y += 8.0F;
            this.upperTail.z += -2.0F;
            this.lowerTail.y += 2.0F;
            this.lowerTail.z += -0.8F;
            this.upperTail.rotationX = 1.7278761F;
            this.lowerTail.rotationX = 2.670354F;
            this.frontLeftLeg.rotationX = this.frontrightLeg.rotationX = (float) (-Math.PI / 20);
            this.frontLeftLeg.y = this.frontrightLeg.y = 15.8F;
            this.frontLeftLeg.z = this.frontrightLeg.z = -7.0F;
            this.backLeftLeg.rotationX = this.backRightLeg.rotationX = (float) (-Math.PI / 2);
            this.backLeftLeg.y = this.backRightLeg.y = 21.0F;
            this.backLeftLeg.z = this.backRightLeg.z = 1.0F;
            this.state = 3;
        } else {
            this.state = 1;
        }
    }
}

