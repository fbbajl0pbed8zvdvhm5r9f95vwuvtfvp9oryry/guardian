package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherEntityModel extends EntityModel {
    private ModelPart[] field_5136;
    private ModelPart[] field_5137;

    public WitherEntityModel(float var1) {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.field_5136 = new ModelPart[3];
        this.field_5136[0] = new ModelPart(this, 0, 16);
        this.field_5136[0].addCuboid(-10.0F, 3.9F, -0.5F, 20, 3, 3, var1);
        this.field_5136[1] = new ModelPart(this).setTextureSize(this.textureWidth, this.textureHeight);
        this.field_5136[1].setPivot(-2.0F, 6.9F, -0.5F);
        this.field_5136[1].setTextureOffset(0, 22).addCuboid(0.0F, 0.0F, 0.0F, 3, 10, 3, var1);
        this.field_5136[1].setTextureOffset(24, 22).addCuboid(-4.0F, 1.5F, 0.5F, 11, 2, 2, var1);
        this.field_5136[1].setTextureOffset(24, 22).addCuboid(-4.0F, 4.0F, 0.5F, 11, 2, 2, var1);
        this.field_5136[1].setTextureOffset(24, 22).addCuboid(-4.0F, 6.5F, 0.5F, 11, 2, 2, var1);
        this.field_5136[2] = new ModelPart(this, 12, 22);
        this.field_5136[2].addCuboid(0.0F, 0.0F, 0.0F, 3, 6, 3, var1);
        this.field_5137 = new ModelPart[3];
        this.field_5137[0] = new ModelPart(this, 0, 0);
        this.field_5137[0].addCuboid(-4.0F, -4.0F, -4.0F, 8, 8, 8, var1);
        this.field_5137[1] = new ModelPart(this, 32, 0);
        this.field_5137[1].addCuboid(-4.0F, -4.0F, -4.0F, 6, 6, 6, var1);
        this.field_5137[1].pivotX = -8.0F;
        this.field_5137[1].pivotY = 4.0F;
        this.field_5137[2] = new ModelPart(this, 32, 0);
        this.field_5137[2].addCuboid(-4.0F, -4.0F, -4.0F, 6, 6, 6, var1);
        this.field_5137[2].pivotX = 10.0F;
        this.field_5137[2].pivotY = 4.0F;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);

        for (ModelPart var11 : this.field_5137) {
            var11.render(var7);
        }

        for (ModelPart var15 : this.field_5136) {
            var15.render(var7);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = MathHelper.cos(var3 * 0.1F);
        this.field_5136[1].posX = (0.065F + 0.05F * var8) * (float) Math.PI;
        this.field_5136[2].setPivot(-2.0F, 6.9F + MathHelper.cos(this.field_5136[1].posX) * 10.0F, -0.5F + MathHelper.sin(this.field_5136[1].posX) * 10.0F);
        this.field_5136[2].posX = (0.265F + 0.1F * var8) * (float) Math.PI;
        this.field_5137[0].posY = var4 / (180.0F / (float)Math.PI);
        this.field_5137[0].posX = var5 / (180.0F / (float)Math.PI);
    }

    @Override
    public void animateModel(LivingEntity var1, float var2, float var3, float var4) {
        WitherEntity var5 = (WitherEntity)var1;

        for (int var6 = 1; var6 < 3; var6++) {
            this.field_5137[var6].posY = (var5.getHeadYaw(var6 - 1) - var1.bodyYaw) / (180.0F / (float)Math.PI);
            this.field_5137[var6].posX = var5.getHeadPitch(var6 - 1) / (180.0F / (float)Math.PI);
        }
    }
}

