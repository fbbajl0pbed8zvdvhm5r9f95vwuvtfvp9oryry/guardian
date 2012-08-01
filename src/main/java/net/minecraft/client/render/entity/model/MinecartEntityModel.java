package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class MinecartEntityModel extends EntityModel {
    public ModelPart[] field_1488 = new ModelPart[7];

    public MinecartEntityModel() {
        this.field_1488[0] = new ModelPart(this, 0, 10);
        this.field_1488[1] = new ModelPart(this, 0, 0);
        this.field_1488[2] = new ModelPart(this, 0, 0);
        this.field_1488[3] = new ModelPart(this, 0, 0);
        this.field_1488[4] = new ModelPart(this, 0, 0);
        this.field_1488[5] = new ModelPart(this, 44, 10);
        byte var1 = 20;
        byte var2 = 8;
        byte var3 = 16;
        byte var4 = 4;
        this.field_1488[0].addCuboid(-var1 / 2, -var3 / 2, -1.0F, var1, var3, 2, 0.0F);
        this.field_1488[0].setPivot(0.0F, var4, 0.0F);
        this.field_1488[5].addCuboid(-var1 / 2 + 1, -var3 / 2 + 1, -1.0F, var1 - 2, var3 - 2, 1, 0.0F);
        this.field_1488[5].setPivot(0.0F, var4, 0.0F);
        this.field_1488[1].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.field_1488[1].setPivot(-var1 / 2 + 1, var4, 0.0F);
        this.field_1488[2].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.field_1488[2].setPivot(var1 / 2 - 1, var4, 0.0F);
        this.field_1488[3].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.field_1488[3].setPivot(0.0F, var4, -var3 / 2 + 1);
        this.field_1488[4].addCuboid(-var1 / 2 + 2, -var2 - 1, -1.0F, var1 - 4, var2, 2, 0.0F);
        this.field_1488[4].setPivot(0.0F, var4, var3 / 2 - 1);
        this.field_1488[0].posX = (float) (Math.PI / 2);
        this.field_1488[1].posY = (float) (Math.PI * 3.0 / 2.0);
        this.field_1488[2].posY = (float) (Math.PI / 2);
        this.field_1488[3].posY = (float) Math.PI;
        this.field_1488[5].posX = (float) (-Math.PI / 2);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.field_1488[5].pivotY = 4.0F - var4;

        for (int var8 = 0; var8 < 6; var8++) {
            this.field_1488[var8].render(var7);
        }
    }
}

