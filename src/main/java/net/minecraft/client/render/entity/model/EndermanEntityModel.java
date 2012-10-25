package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class EndermanEntityModel extends BiPedModel {
    public boolean carryingBlock = false;
    public boolean angry = false;

    public EndermanEntityModel() {
        super(0.0F, -14.0F, 64, 32);
        float var1 = -14.0F;
        float var2 = 0.0F;
        this.hat = new ModelPart(this, 0, 16);
        this.hat.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var2 - 0.5F);
        this.hat.setPivot(0.0F, 0.0F + var1, 0.0F);
        this.body = new ModelPart(this, 32, 16);
        this.body.addCuboid(-4.0F, 0.0F, -2.0F, 8, 12, 4, var2);
        this.body.setPivot(0.0F, 0.0F + var1, 0.0F);
        this.field_1476 = new ModelPart(this, 56, 0);
        this.field_1476.addCuboid(-1.0F, -2.0F, -1.0F, 2, 30, 2, var2);
        this.field_1476.setPivot(-3.0F, 2.0F + var1, 0.0F);
        this.field_1477 = new ModelPart(this, 56, 0);
        this.field_1477.mirror = true;
        this.field_1477.addCuboid(-1.0F, -2.0F, -1.0F, 2, 30, 2, var2);
        this.field_1477.setPivot(5.0F, 2.0F + var1, 0.0F);
        this.field_1478 = new ModelPart(this, 56, 0);
        this.field_1478.addCuboid(-1.0F, 0.0F, -1.0F, 2, 30, 2, var2);
        this.field_1478.setPivot(-2.0F, 12.0F + var1, 0.0F);
        this.field_1479 = new ModelPart(this, 56, 0);
        this.field_1479.mirror = true;
        this.field_1479.addCuboid(-1.0F, 0.0F, -1.0F, 2, 30, 2, var2);
        this.field_1479.setPivot(2.0F, 12.0F + var1, 0.0F);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.head.visible = true;
        float var8 = -14.0F;
        this.body.posX = 0.0F;
        this.body.pivotY = var8;
        this.body.pivotZ = -0.0F;
        this.field_1478.posX -= 0.0F;
        this.field_1479.posX -= 0.0F;
        this.field_1476.posX = (float)(this.field_1476.posX * 0.5);
        this.field_1477.posX = (float)(this.field_1477.posX * 0.5);
        this.field_1478.posX = (float)(this.field_1478.posX * 0.5);
        this.field_1479.posX = (float)(this.field_1479.posX * 0.5);
        float var9 = 0.4F;
        if (this.field_1476.posX > var9) {
            this.field_1476.posX = var9;
        }

        if (this.field_1477.posX > var9) {
            this.field_1477.posX = var9;
        }

        if (this.field_1476.posX < -var9) {
            this.field_1476.posX = -var9;
        }

        if (this.field_1477.posX < -var9) {
            this.field_1477.posX = -var9;
        }

        if (this.field_1478.posX > var9) {
            this.field_1478.posX = var9;
        }

        if (this.field_1479.posX > var9) {
            this.field_1479.posX = var9;
        }

        if (this.field_1478.posX < -var9) {
            this.field_1478.posX = -var9;
        }

        if (this.field_1479.posX < -var9) {
            this.field_1479.posX = -var9;
        }

        if (this.carryingBlock) {
            this.field_1476.posX = -0.5F;
            this.field_1477.posX = -0.5F;
            this.field_1476.posZ = 0.05F;
            this.field_1477.posZ = -0.05F;
        }

        this.field_1476.pivotZ = 0.0F;
        this.field_1477.pivotZ = 0.0F;
        this.field_1478.pivotZ = 0.0F;
        this.field_1479.pivotZ = 0.0F;
        this.field_1478.pivotY = 9.0F + var8;
        this.field_1479.pivotY = 9.0F + var8;
        this.head.pivotZ = -0.0F;
        this.head.pivotY = var8 + 1.0F;
        this.hat.pivotX = this.head.pivotX;
        this.hat.pivotY = this.head.pivotY;
        this.hat.pivotZ = this.head.pivotZ;
        this.hat.posX = this.head.posX;
        this.hat.posY = this.head.posY;
        this.hat.posZ = this.head.posZ;
        if (this.angry) {
            float var10 = 1.0F;
            this.head.pivotY -= var10 * 5.0F;
        }
    }
}

