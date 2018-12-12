package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class MagmaCubeModel<T extends SlimeEntity> extends Model<T> {
    private final ModelPart[] slices = new ModelPart[8];
    private final ModelPart body;

    public MagmaCubeModel() {
        for (int i = 0; i < this.slices.length; i++) {
            int j = 0;
            int k = i;
            if (i == 2) {
                j = 24;
                k = 10;
            } else if (i == 3) {
                j = 24;
                k = 19;
            }

            this.slices[i] = new ModelPart(this, j, k);
            this.slices[i].addBox(-4.0F, 16 + i, -4.0F, 8, 1, 8);
        }

        this.body = new ModelPart(this, 0, 16);
        this.body.addBox(-2.0F, 18.0F, -2.0F, 4, 4, 4);
    }

    public void prepare(T slimeEntity, float f, float g, float h) {
        float i = MathHelper.m_59757993(h, slimeEntity.lastStretch, slimeEntity.stretch);
        if (i < 0.0F) {
            i = 0.0F;
        }

        for (int j = 0; j < this.slices.length; j++) {
            this.slices[j].y = -(4 - j) * i * 1.7F;
        }
    }

    public void render(T slimeEntity, float f, float g, float h, float i, float j, float k) {
        this.setup(slimeEntity, f, g, h, i, j, k);
        this.body.render(k);

        for (ModelPart modelPart : this.slices) {
            modelPart.render(k);
        }
    }
}

