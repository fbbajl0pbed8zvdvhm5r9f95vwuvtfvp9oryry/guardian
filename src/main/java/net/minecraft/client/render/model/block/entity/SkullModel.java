package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SkullModel extends Model {
    protected ModelPart skull;

    public SkullModel() {
        this(0, 35, 64, 64);
    }

    public SkullModel(int i, int j, int k, int l) {
        this.textureWidth = k;
        this.textureHeight = l;
        this.skull = new ModelPart(this, i, j);
        this.skull.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        this.skull.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.skull.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        super.setupAnimation(f, g, h, i, j, k, entity);
        this.skull.rotationY = i * (float) (Math.PI / 180.0);
        this.skull.rotationX = j * (float) (Math.PI / 180.0);
    }
}

