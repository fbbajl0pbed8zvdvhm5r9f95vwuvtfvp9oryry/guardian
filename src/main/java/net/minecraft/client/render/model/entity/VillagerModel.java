package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class VillagerModel extends Model {
    public ModelPart head;
    public ModelPart body;
    public ModelPart arms;
    public ModelPart rightLeg;
    public ModelPart leftLeg;
    public ModelPart nose;

    public VillagerModel(float var1) {
        this(var1, 0.0F, 64, 64);
    }

    public VillagerModel(float var1, float var2, int var3, int var4) {
        this.head = new ModelPart(this).setTextureSize(var3, var4);
        this.head.setPos(0.0F, 0.0F + var2, 0.0F);
        this.head.setTextureCoords(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, var1);
        this.nose = new ModelPart(this).setTextureSize(var3, var4);
        this.nose.setPos(0.0F, var2 - 2.0F, 0.0F);
        this.nose.setTextureCoords(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2, 4, 2, var1);
        this.head.addChild(this.nose);
        this.body = new ModelPart(this).setTextureSize(var3, var4);
        this.body.setPos(0.0F, 0.0F + var2, 0.0F);
        this.body.setTextureCoords(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6, var1);
        this.body.setTextureCoords(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8, 18, 6, var1 + 0.5F);
        this.arms = new ModelPart(this).setTextureSize(var3, var4);
        this.arms.setPos(0.0F, 0.0F + var2 + 2.0F, 0.0F);
        this.arms.setTextureCoords(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4, 8, 4, var1);
        this.arms.setTextureCoords(44, 22).addBox(4.0F, -2.0F, -2.0F, 4, 8, 4, var1);
        this.arms.setTextureCoords(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8, 4, 4, var1);
        this.rightLeg = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.rightLeg.setPos(-2.0F, 12.0F + var2, 0.0F);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.leftLeg = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.leftLeg.flipped = true;
        this.leftLeg.setPos(2.0F, 12.0F + var2, 0.0F);
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.head.render(var7);
        this.body.render(var7);
        this.rightLeg.render(var7);
        this.leftLeg.render(var7);
        this.arms.render(var7);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
        this.arms.y = 3.0F;
        this.arms.z = -1.0F;
        this.arms.rotationX = -0.75F;
        this.rightLeg.rotationX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2 * 0.5F;
        this.leftLeg.rotationX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2 * 0.5F;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
    }
}

