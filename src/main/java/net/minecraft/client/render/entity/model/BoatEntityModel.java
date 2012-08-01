package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class BoatEntityModel extends EntityModel {
    public ModelPart[] boatParts = new ModelPart[5];

    public BoatEntityModel() {
        this.boatParts[0] = new ModelPart(this, 0, 8);
        this.boatParts[1] = new ModelPart(this, 0, 0);
        this.boatParts[2] = new ModelPart(this, 0, 0);
        this.boatParts[3] = new ModelPart(this, 0, 0);
        this.boatParts[4] = new ModelPart(this, 0, 0);
        byte var1 = 24;
        byte var2 = 6;
        byte var3 = 20;
        byte var4 = 4;
        this.boatParts[0].addCuboid(-var1 / 2, -var3 / 2 + 2, -3.0F, var1, var3 - 4, 4, 0.0F);
        this.boatParts[0].setPivot(0.0F, var4, 0.0F);
        this.boatParts[1].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.boatParts[1].setPivot(-var1 / 2 + 1, var4, 0.0F);
        this.boatParts[2].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.boatParts[2].setPivot(var1 / 2 - 1, var4, 0.0F);
        this.boatParts[3].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.boatParts[3].setPivot(0.0F, var4, -var3 / 2 + 1);
        this.boatParts[4].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.boatParts[4].setPivot(0.0F, var4, var3 / 2 - 1);
        this.boatParts[0].posX = (float) (Math.PI / 2);
        this.boatParts[1].posY = (float) (Math.PI * 3.0 / 2.0);
        this.boatParts[2].posY = (float) (Math.PI / 2);
        this.boatParts[3].posY = (float) Math.PI;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        for (int var8 = 0; var8 < 5; var8++) {
            this.boatParts[var8].render(var7);
        }
    }
}

