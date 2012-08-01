package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PigEntityModel extends QuadruPedEntityModel {
    public PigEntityModel() {
        this(0.0F);
    }

    public PigEntityModel(float var1) {
        super(6, var1);
        this.head.setTextureOffset(16, 16).addCuboid(-2.0F, 0.0F, -9.0F, 4, 3, 1, var1);
        this.field_1514 = 4.0F;
    }
}

