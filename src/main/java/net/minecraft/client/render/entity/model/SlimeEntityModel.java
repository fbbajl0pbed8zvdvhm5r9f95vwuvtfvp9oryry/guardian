package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SlimeEntityModel extends EntityModel {
    ModelPart field_1526;
    ModelPart field_1527;
    ModelPart field_1528;
    ModelPart field_1529;

    public SlimeEntityModel(int var1) {
        this.field_1526 = new ModelPart(this, 0, var1);
        this.field_1526.addCuboid(-4.0F, 16.0F, -4.0F, 8, 8, 8);
        if (var1 > 0) {
            this.field_1526 = new ModelPart(this, 0, var1);
            this.field_1526.addCuboid(-3.0F, 17.0F, -3.0F, 6, 6, 6);
            this.field_1527 = new ModelPart(this, 32, 0);
            this.field_1527.addCuboid(-3.25F, 18.0F, -3.5F, 2, 2, 2);
            this.field_1528 = new ModelPart(this, 32, 4);
            this.field_1528.addCuboid(1.25F, 18.0F, -3.5F, 2, 2, 2);
            this.field_1529 = new ModelPart(this, 32, 8);
            this.field_1529.addCuboid(0.0F, 21.0F, -3.5F, 1, 1, 1);
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_1526.render(var7);
        if (this.field_1527 != null) {
            this.field_1527.render(var7);
            this.field_1528.render(var7);
            this.field_1529.render(var7);
        }
    }
}

