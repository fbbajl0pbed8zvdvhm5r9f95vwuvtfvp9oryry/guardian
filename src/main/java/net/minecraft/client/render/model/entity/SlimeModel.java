package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SlimeModel extends Model {
    ModelPart body;
    ModelPart rightEye;
    ModelPart leftEye;
    ModelPart mouth;

    public SlimeModel(int var1) {
        this.body = new ModelPart(this, 0, var1);
        this.body.addBox(-4.0F, 16.0F, -4.0F, 8, 8, 8);
        if (var1 > 0) {
            this.body = new ModelPart(this, 0, var1);
            this.body.addBox(-3.0F, 17.0F, -3.0F, 6, 6, 6);
            this.rightEye = new ModelPart(this, 32, 0);
            this.rightEye.addBox(-3.25F, 18.0F, -3.5F, 2, 2, 2);
            this.leftEye = new ModelPart(this, 32, 4);
            this.leftEye.addBox(1.25F, 18.0F, -3.5F, 2, 2, 2);
            this.mouth = new ModelPart(this, 32, 8);
            this.mouth.addBox(0.0F, 21.0F, -3.5F, 1, 1, 1);
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.body.render(var7);
        if (this.rightEye != null) {
            this.rightEye.render(var7);
            this.leftEye.render(var7);
            this.mouth.render(var7);
        }
    }
}

