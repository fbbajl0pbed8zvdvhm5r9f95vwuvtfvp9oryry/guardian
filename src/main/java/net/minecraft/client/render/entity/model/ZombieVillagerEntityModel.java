package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ZombieVillagerEntityModel extends BiPedModel {
    public ZombieVillagerEntityModel() {
        this(0.0F, 0.0F, false);
    }

    public ZombieVillagerEntityModel(float var1, float var2, boolean var3) {
        super(var1, 0.0F, 64, var3 ? 32 : 64);
        if (var3) {
            this.head = new ModelPart(this, 0, 0);
            this.head.addCuboid(-4.0F, -10.0F, -4.0F, 8, 8, 8, var1);
            this.head.setPivot(0.0F, 0.0F + var2, 0.0F);
        } else {
            this.head = new ModelPart(this);
            this.head.setPivot(0.0F, 0.0F + var2, 0.0F);
            this.head.setTextureOffset(0, 32).addCuboid(-4.0F, -10.0F, -4.0F, 8, 10, 8, var1);
            this.head.setTextureOffset(24, 32).addCuboid(-1.0F, -3.0F, -6.0F, 2, 4, 2, var1);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        float var8 = MathHelper.sin(this.handSwingProgress * (float) Math.PI);
        float var9 = MathHelper.sin((1.0F - (1.0F - this.handSwingProgress) * (1.0F - this.handSwingProgress)) * (float) Math.PI);
        this.rightArm.posZ = 0.0F;
        this.leftArm.posZ = 0.0F;
        this.rightArm.posY = -(0.1F - var8 * 0.6F);
        this.leftArm.posY = 0.1F - var8 * 0.6F;
        this.rightArm.posX = (float) (-Math.PI / 2);
        this.leftArm.posX = (float) (-Math.PI / 2);
        this.rightArm.posX -= var8 * 1.2F - var9 * 0.4F;
        this.leftArm.posX -= var8 * 1.2F - var9 * 0.4F;
        this.rightArm.posZ = this.rightArm.posZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.leftArm.posZ = this.leftArm.posZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.rightArm.posX = this.rightArm.posX + MathHelper.sin(var3 * 0.067F) * 0.05F;
        this.leftArm.posX = this.leftArm.posX - MathHelper.sin(var3 * 0.067F) * 0.05F;
    }
}

