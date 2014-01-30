package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherModel extends Model {
    private ModelPart[] body;
    private ModelPart[] skulls;

    public WitherModel(float var1) {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.body = new ModelPart[3];
        this.body[0] = new ModelPart(this, 0, 16);
        this.body[0].addBox(-10.0F, 3.9F, -0.5F, 20, 3, 3, var1);
        this.body[1] = new ModelPart(this).setTextureSize(this.textureWidth, this.textureHeight);
        this.body[1].setPos(-2.0F, 6.9F, -0.5F);
        this.body[1].setTextureCoords(0, 22).addBox(0.0F, 0.0F, 0.0F, 3, 10, 3, var1);
        this.body[1].setTextureCoords(24, 22).addBox(-4.0F, 1.5F, 0.5F, 11, 2, 2, var1);
        this.body[1].setTextureCoords(24, 22).addBox(-4.0F, 4.0F, 0.5F, 11, 2, 2, var1);
        this.body[1].setTextureCoords(24, 22).addBox(-4.0F, 6.5F, 0.5F, 11, 2, 2, var1);
        this.body[2] = new ModelPart(this, 12, 22);
        this.body[2].addBox(0.0F, 0.0F, 0.0F, 3, 6, 3, var1);
        this.skulls = new ModelPart[3];
        this.skulls[0] = new ModelPart(this, 0, 0);
        this.skulls[0].addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8, var1);
        this.skulls[1] = new ModelPart(this, 32, 0);
        this.skulls[1].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, var1);
        this.skulls[1].x = -8.0F;
        this.skulls[1].y = 4.0F;
        this.skulls[2] = new ModelPart(this, 32, 0);
        this.skulls[2].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, var1);
        this.skulls[2].x = 10.0F;
        this.skulls[2].y = 4.0F;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);

        for (ModelPart var11 : this.skulls) {
            var11.render(var7);
        }

        for (ModelPart var15 : this.body) {
            var15.render(var7);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        float var8 = MathHelper.cos(var3 * 0.1F);
        this.body[1].rotationX = (0.065F + 0.05F * var8) * (float) Math.PI;
        this.body[2].setPos(-2.0F, 6.9F + MathHelper.cos(this.body[1].rotationX) * 10.0F, -0.5F + MathHelper.sin(this.body[1].rotationX) * 10.0F);
        this.body[2].rotationX = (0.265F + 0.1F * var8) * (float) Math.PI;
        this.skulls[0].rotationY = var4 / (180.0F / (float)Math.PI);
        this.skulls[0].rotationX = var5 / (180.0F / (float)Math.PI);
    }

    @Override
    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
        WitherEntity var5 = (WitherEntity)var1;

        for (int var6 = 1; var6 < 3; var6++) {
            this.skulls[var6].rotationY = (var5.getHeadYaw(var6 - 1) - var1.bodyYaw) / (180.0F / (float)Math.PI);
            this.skulls[var6].rotationX = var5.getHeadPitch(var6 - 1) / (180.0F / (float)Math.PI);
        }
    }
}

