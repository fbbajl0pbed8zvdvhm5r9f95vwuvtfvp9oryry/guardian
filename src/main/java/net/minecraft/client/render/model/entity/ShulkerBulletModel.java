package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class ShulkerBulletModel extends Model {
    private final ModelPart bullet;

    public ShulkerBulletModel() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.bullet = new ModelPart(this);
        this.bullet.setTextureCoords(0, 0).addBox(-4.0F, -4.0F, -1.0F, 8, 8, 2, 0.0F);
        this.bullet.setTextureCoords(0, 10).addBox(-1.0F, -4.0F, -4.0F, 2, 8, 8, 0.0F);
        this.bullet.setTextureCoords(20, 0).addBox(-4.0F, -1.0F, -4.0F, 8, 2, 8, 0.0F);
        this.bullet.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.bullet.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.bullet.rotationY = i * (float) (Math.PI / 180.0);
        this.bullet.rotationX = j * (float) (Math.PI / 180.0);
    }
}

