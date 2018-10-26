package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SlimeModel extends Model {
    private final ModelPart body;
    private final ModelPart rightEye;
    private final ModelPart leftEye;
    private final ModelPart mouth;

    public SlimeModel(int i) {
        if (i > 0) {
            this.body = new ModelPart(this, 0, i);
            this.body.addBox(-3.0F, 17.0F, -3.0F, 6, 6, 6);
            this.rightEye = new ModelPart(this, 32, 0);
            this.rightEye.addBox(-3.25F, 18.0F, -3.5F, 2, 2, 2);
            this.leftEye = new ModelPart(this, 32, 4);
            this.leftEye.addBox(1.25F, 18.0F, -3.5F, 2, 2, 2);
            this.mouth = new ModelPart(this, 32, 8);
            this.mouth.addBox(0.0F, 21.0F, -3.5F, 1, 1, 1);
        } else {
            this.body = new ModelPart(this, 0, i);
            this.body.addBox(-4.0F, 16.0F, -4.0F, 8, 8, 8);
            this.rightEye = null;
            this.leftEye = null;
            this.mouth = null;
        }
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        GlStateManager.translatef(0.0F, 0.001F, 0.0F);
        this.body.render(k);
        if (this.rightEye != null) {
            this.rightEye.render(k);
            this.leftEye.render(k);
            this.mouth.render(k);
        }
    }
}

