package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class MinecartModel<T extends Entity> extends Model<T> {
    private final ModelPart[] parts = new ModelPart[7];

    public MinecartModel() {
        this.parts[0] = new ModelPart(this, 0, 10);
        this.parts[1] = new ModelPart(this, 0, 0);
        this.parts[2] = new ModelPart(this, 0, 0);
        this.parts[3] = new ModelPart(this, 0, 0);
        this.parts[4] = new ModelPart(this, 0, 0);
        this.parts[5] = new ModelPart(this, 44, 10);
        int i = 20;
        int j = 8;
        int k = 16;
        int l = 4;
        this.parts[0].addBox(-10.0F, -8.0F, -1.0F, 20, 16, 2, 0.0F);
        this.parts[0].setPos(0.0F, 4.0F, 0.0F);
        this.parts[5].addBox(-9.0F, -7.0F, -1.0F, 18, 14, 1, 0.0F);
        this.parts[5].setPos(0.0F, 4.0F, 0.0F);
        this.parts[1].addBox(-8.0F, -9.0F, -1.0F, 16, 8, 2, 0.0F);
        this.parts[1].setPos(-9.0F, 4.0F, 0.0F);
        this.parts[2].addBox(-8.0F, -9.0F, -1.0F, 16, 8, 2, 0.0F);
        this.parts[2].setPos(9.0F, 4.0F, 0.0F);
        this.parts[3].addBox(-8.0F, -9.0F, -1.0F, 16, 8, 2, 0.0F);
        this.parts[3].setPos(0.0F, 4.0F, -7.0F);
        this.parts[4].addBox(-8.0F, -9.0F, -1.0F, 16, 8, 2, 0.0F);
        this.parts[4].setPos(0.0F, 4.0F, 7.0F);
        this.parts[0].rotationX = (float) (Math.PI / 2);
        this.parts[1].rotationY = (float) (Math.PI * 3.0 / 2.0);
        this.parts[2].rotationY = (float) (Math.PI / 2);
        this.parts[3].rotationY = (float) Math.PI;
        this.parts[5].rotationX = (float) (-Math.PI / 2);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.parts[5].y = 4.0F - h;

        for (int l = 0; l < 6; l++) {
            this.parts[l].render(k);
        }
    }
}

