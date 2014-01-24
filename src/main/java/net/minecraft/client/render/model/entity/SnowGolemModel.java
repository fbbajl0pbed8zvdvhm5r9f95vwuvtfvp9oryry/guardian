package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SnowGolemModel extends Model {
    public ModelPart top;
    public ModelPart bottom;
    public ModelPart head;
    public ModelPart rightArm;
    public ModelPart leftArm;

    public SnowGolemModel() {
        float var1 = 4.0F;
        float var2 = 0.0F;
        this.head = new ModelPart(this, 0, 0).setTextureSize(64, 64);
        this.head.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, var2 - 0.5F);
        this.head.setPos(0.0F, 0.0F + var1, 0.0F);
        this.rightArm = new ModelPart(this, 32, 0).setTextureSize(64, 64);
        this.rightArm.addBox(-1.0F, 0.0F, -1.0F, 12, 2, 2, var2 - 0.5F);
        this.rightArm.setPos(0.0F, 0.0F + var1 + 9.0F - 7.0F, 0.0F);
        this.leftArm = new ModelPart(this, 32, 0).setTextureSize(64, 64);
        this.leftArm.addBox(-1.0F, 0.0F, -1.0F, 12, 2, 2, var2 - 0.5F);
        this.leftArm.setPos(0.0F, 0.0F + var1 + 9.0F - 7.0F, 0.0F);
        this.top = new ModelPart(this, 0, 16).setTextureSize(64, 64);
        this.top.addBox(-5.0F, -10.0F, -5.0F, 10, 10, 10, var2 - 0.5F);
        this.top.setPos(0.0F, 0.0F + var1 + 9.0F, 0.0F);
        this.bottom = new ModelPart(this, 0, 36).setTextureSize(64, 64);
        this.bottom.addBox(-6.0F, -12.0F, -6.0F, 12, 12, 12, var2 - 0.5F);
        this.bottom.setPos(0.0F, 0.0F + var1 + 20.0F, 0.0F);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.top.rotationY = var4 / (180.0F / (float)Math.PI) * 0.25F;
        float var8 = MathHelper.sin(this.top.rotationY);
        float var9 = MathHelper.cos(this.top.rotationY);
        this.rightArm.rotationZ = 1.0F;
        this.leftArm.rotationZ = -1.0F;
        this.rightArm.rotationY = 0.0F + this.top.rotationY;
        this.leftArm.rotationY = (float) Math.PI + this.top.rotationY;
        this.rightArm.x = var9 * 5.0F;
        this.rightArm.z = -var8 * 5.0F;
        this.leftArm.x = -var9 * 5.0F;
        this.leftArm.z = var8 * 5.0F;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.top.render(var7);
        this.bottom.render(var7);
        this.head.render(var7);
        this.rightArm.render(var7);
        this.leftArm.render(var7);
    }
}

