package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PigModel extends QuadrupedModel {
    public PigModel() {
        this(0.0F);
    }

    public PigModel(float var1) {
        super(6, var1);
        this.head.setTextureCoords(16, 16).addBox(-2.0F, 0.0F, -9.0F, 4, 3, 1, var1);
        this.babyHeadHeightOffset = 4.0F;
    }
}

