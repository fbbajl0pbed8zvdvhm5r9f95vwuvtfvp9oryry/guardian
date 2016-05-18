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
    private final ModelPart[] body;
    private final ModelPart[] skulls;

    public WitherModel(float f) {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.body = new ModelPart[3];
        this.body[0] = new ModelPart(this, 0, 16);
        this.body[0].addBox(-10.0F, 3.9F, -0.5F, 20, 3, 3, f);
        this.body[1] = new ModelPart(this).setTextureSize(this.textureWidth, this.textureHeight);
        this.body[1].setPos(-2.0F, 6.9F, -0.5F);
        this.body[1].setTextureCoords(0, 22).addBox(0.0F, 0.0F, 0.0F, 3, 10, 3, f);
        this.body[1].setTextureCoords(24, 22).addBox(-4.0F, 1.5F, 0.5F, 11, 2, 2, f);
        this.body[1].setTextureCoords(24, 22).addBox(-4.0F, 4.0F, 0.5F, 11, 2, 2, f);
        this.body[1].setTextureCoords(24, 22).addBox(-4.0F, 6.5F, 0.5F, 11, 2, 2, f);
        this.body[2] = new ModelPart(this, 12, 22);
        this.body[2].addBox(0.0F, 0.0F, 0.0F, 3, 6, 3, f);
        this.skulls = new ModelPart[3];
        this.skulls[0] = new ModelPart(this, 0, 0);
        this.skulls[0].addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8, f);
        this.skulls[1] = new ModelPart(this, 32, 0);
        this.skulls[1].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, f);
        this.skulls[1].x = -8.0F;
        this.skulls[1].y = 4.0F;
        this.skulls[2] = new ModelPart(this, 32, 0);
        this.skulls[2].addBox(-4.0F, -4.0F, -4.0F, 6, 6, 6, f);
        this.skulls[2].x = 10.0F;
        this.skulls[2].y = 4.0F;
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);

        for (ModelPart modelPart : this.skulls) {
            modelPart.render(k);
        }

        for (ModelPart modelPart2 : this.body) {
            modelPart2.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = MathHelper.cos(h * 0.1F);
        this.body[1].rotationX = (0.065F + 0.05F * l) * (float) Math.PI;
        this.body[2].setPos(-2.0F, 6.9F + MathHelper.cos(this.body[1].rotationX) * 10.0F, -0.5F + MathHelper.sin(this.body[1].rotationX) * 10.0F);
        this.body[2].rotationX = (0.265F + 0.1F * l) * (float) Math.PI;
        this.skulls[0].rotationY = i * (float) (Math.PI / 180.0);
        this.skulls[0].rotationX = j * (float) (Math.PI / 180.0);
    }

    @Override
    public void prepare(LivingEntity livingEntity, float f, float g, float h) {
        WitherEntity witherEntity = (WitherEntity)livingEntity;

        for (int i = 1; i < 3; i++) {
            this.skulls[i].rotationY = (witherEntity.getHeadYaw(i - 1) - livingEntity.bodyYaw) * (float) (Math.PI / 180.0);
            this.skulls[i].rotationX = witherEntity.getHeadPitch(i - 1) * (float) (Math.PI / 180.0);
        }
    }
}

