package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class BoatModel extends Model {
    public ModelPart[] parts = new ModelPart[5];

    public BoatModel() {
        this.parts[0] = new ModelPart(this, 0, 8);
        this.parts[1] = new ModelPart(this, 0, 0);
        this.parts[2] = new ModelPart(this, 0, 0);
        this.parts[3] = new ModelPart(this, 0, 0);
        this.parts[4] = new ModelPart(this, 0, 0);
        byte var1 = 24;
        byte var2 = 6;
        byte var3 = 20;
        byte var4 = 4;
        this.parts[0].addBox(-var1 / 2, -var3 / 2 + 2, -3.0F, var1, var3 - 4, 4, 0.0F);
        this.parts[0].setPos(0.0F, var4, 0.0F);
        this.parts[1].addBox(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.parts[1].setPos(-var1 / 2 + 1, var4, 0.0F);
        this.parts[2].addBox(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.parts[2].setPos(var1 / 2 - 1, var4, 0.0F);
        this.parts[3].addBox(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.parts[3].setPos(0.0F, var4, -var3 / 2 + 1);
        this.parts[4].addBox(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.parts[4].setPos(0.0F, var4, var3 / 2 - 1);
        this.parts[0].rotationX = (float) (Math.PI / 2);
        this.parts[1].rotationY = (float) (Math.PI * 3.0 / 2.0);
        this.parts[2].rotationY = (float) (Math.PI / 2);
        this.parts[3].rotationY = (float) Math.PI;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        for (int var8 = 0; var8 < 5; var8++) {
            this.parts[var8].render(var7);
        }
    }
}

