package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ZombieVillagerModel extends HumanoidModel {
    public ZombieVillagerModel() {
        this(0.0F, 0.0F, false);
    }

    public ZombieVillagerModel(float var1, float var2, boolean var3) {
        super(var1, 0.0F, 64, var3 ? 32 : 64);
        if (var3) {
            this.head = new ModelPart(this, 0, 0);
            this.head.addBox(-4.0F, -10.0F, -4.0F, 8, 6, 8, var1);
            this.head.setPos(0.0F, 0.0F + var2, 0.0F);
        } else {
            this.head = new ModelPart(this);
            this.head.setPos(0.0F, 0.0F + var2, 0.0F);
            this.head.setTextureCoords(0, 32).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, var1);
            this.head.setTextureCoords(24, 32).addBox(-1.0F, -3.0F, -6.0F, 2, 4, 2, var1);
        }
    }

    public int maxHands() {
        return 10;
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        float var8 = MathHelper.sin(this.attackAnimationProgress * (float) Math.PI);
        float var9 = MathHelper.sin((1.0F - (1.0F - this.attackAnimationProgress) * (1.0F - this.attackAnimationProgress)) * (float) Math.PI);
        this.rightArm.rotationZ = 0.0F;
        this.leftArm.rotationZ = 0.0F;
        this.rightArm.rotationY = -(0.1F - var8 * 0.6F);
        this.leftArm.rotationY = 0.1F - var8 * 0.6F;
        this.rightArm.rotationX = (float) (-Math.PI / 2);
        this.leftArm.rotationX = (float) (-Math.PI / 2);
        this.rightArm.rotationX -= var8 * 1.2F - var9 * 0.4F;
        this.leftArm.rotationX -= var8 * 1.2F - var9 * 0.4F;
        this.rightArm.rotationZ = this.rightArm.rotationZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.leftArm.rotationZ = this.leftArm.rotationZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.rightArm.rotationX = this.rightArm.rotationX + MathHelper.sin(var3 * 0.067F) * 0.05F;
        this.leftArm.rotationX = this.leftArm.rotationX - MathHelper.sin(var3 * 0.067F) * 0.05F;
    }
}

