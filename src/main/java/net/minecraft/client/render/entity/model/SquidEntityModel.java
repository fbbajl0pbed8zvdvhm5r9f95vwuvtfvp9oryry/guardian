package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SquidEntityModel extends EntityModel {
    ModelPart field_1546;
    ModelPart[] field_1547 = new ModelPart[8];

    public SquidEntityModel() {
        byte var1 = -16;
        this.field_1546 = new ModelPart(this, 0, 0);
        this.field_1546.addCuboid(-6.0F, -8.0F, -6.0F, 12, 16, 12);
        this.field_1546.pivotY += 24 + var1;

        for (int var2 = 0; var2 < this.field_1547.length; var2++) {
            this.field_1547[var2] = new ModelPart(this, 48, 0);
            double var3 = var2 * Math.PI * 2.0 / this.field_1547.length;
            float var5 = (float)Math.cos(var3) * 5.0F;
            float var6 = (float)Math.sin(var3) * 5.0F;
            this.field_1547[var2].addCuboid(-1.0F, 0.0F, -1.0F, 2, 18, 2);
            this.field_1547[var2].pivotX = var5;
            this.field_1547[var2].pivotZ = var6;
            this.field_1547[var2].pivotY = 31 + var1;
            var3 = var2 * Math.PI * -2.0 / this.field_1547.length + (Math.PI / 2);
            this.field_1547[var2].posY = (float)var3;
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        for (ModelPart var11 : this.field_1547) {
            var11.posX = var3;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_1546.render(var7);

        for (int var8 = 0; var8 < this.field_1547.length; var8++) {
            this.field_1547[var8].render(var7);
        }
    }
}

