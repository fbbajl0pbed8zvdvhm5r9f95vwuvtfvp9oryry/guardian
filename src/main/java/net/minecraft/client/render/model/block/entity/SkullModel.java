package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.unmapped.C_05340280;

@Environment(EnvType.CLIENT)
public class SkullModel extends C_05340280 {
    protected final ModelPart skull;

    public SkullModel() {
        this(0, 35, 64, 64);
    }

    public SkullModel(int i, int j, int k, int l) {
        this.f_35376783 = k;
        this.f_50207596 = l;
        this.skull = new ModelPart(this, i, j);
        this.skull.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        this.skull.setPos(0.0F, 0.0F, 0.0F);
    }

    public void m_42818616(float f, float g, float h, float i, float j, float k) {
        this.skull.rotationY = i * (float) (Math.PI / 180.0);
        this.skull.rotationX = j * (float) (Math.PI / 180.0);
        this.skull.render(k);
    }
}

