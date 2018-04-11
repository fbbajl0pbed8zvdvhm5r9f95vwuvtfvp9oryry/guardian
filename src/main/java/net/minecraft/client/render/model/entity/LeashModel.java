package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class LeashModel extends Model {
    private final ModelPart leash;

    public LeashModel() {
        this(0, 0, 32, 32);
    }

    public LeashModel(int i, int j, int k, int l) {
        this.textureWidth = k;
        this.textureHeight = l;
        this.leash = new ModelPart(this, i, j);
        this.leash.addBox(-3.0F, -6.0F, -3.0F, 6, 8, 6, 0.0F);
        this.leash.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.leash.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.leash.rotationY = i * (float) (Math.PI / 180.0);
        this.leash.rotationX = j * (float) (Math.PI / 180.0);
    }
}

