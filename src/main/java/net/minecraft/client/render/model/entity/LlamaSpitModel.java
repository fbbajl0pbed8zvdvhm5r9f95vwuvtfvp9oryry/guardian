package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class LlamaSpitModel<T extends Entity> extends Model<T> {
    private final ModelPart spit = new ModelPart(this);

    public LlamaSpitModel() {
        this(0.0F);
    }

    public LlamaSpitModel(float f) {
        int i = 2;
        this.spit.setTextureCoords(0, 0).addBox(-4.0F, 0.0F, 0.0F, 2, 2, 2, f);
        this.spit.setTextureCoords(0, 0).addBox(0.0F, -4.0F, 0.0F, 2, 2, 2, f);
        this.spit.setTextureCoords(0, 0).addBox(0.0F, 0.0F, -4.0F, 2, 2, 2, f);
        this.spit.setTextureCoords(0, 0).addBox(0.0F, 0.0F, 0.0F, 2, 2, 2, f);
        this.spit.setTextureCoords(0, 0).addBox(2.0F, 0.0F, 0.0F, 2, 2, 2, f);
        this.spit.setTextureCoords(0, 0).addBox(0.0F, 2.0F, 0.0F, 2, 2, 2, f);
        this.spit.setTextureCoords(0, 0).addBox(0.0F, 0.0F, 2.0F, 2, 2, 2, f);
        this.spit.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.setup(entity, f, g, h, i, j, k);
        this.spit.render(k);
    }
}

