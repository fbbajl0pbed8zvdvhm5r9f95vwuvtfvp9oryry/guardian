package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class LeashModel<T extends Entity> extends Model<T> {
    private final ModelPart leash;

    public LeashModel() {
        this(0, 0, 32, 32);
    }

    public LeashModel(int i, int j, int k, int l) {
        this.f_35376783 = k;
        this.f_50207596 = l;
        this.leash = new ModelPart(this, i, j);
        this.leash.addBox(-3.0F, -6.0F, -3.0F, 6, 8, 6, 0.0F);
        this.leash.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.setup(entity, f, g, h, i, j, k);
        this.leash.render(k);
    }

    @Override
    public void setup(T entity, float f, float g, float h, float i, float j, float k) {
        super.setup(entity, f, g, h, i, j, k);
        this.leash.rotationY = i * (float) (Math.PI / 180.0);
        this.leash.rotationX = j * (float) (Math.PI / 180.0);
    }
}

