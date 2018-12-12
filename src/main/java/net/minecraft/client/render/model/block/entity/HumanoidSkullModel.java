package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public class HumanoidSkullModel extends SkullModel {
    private final ModelPart hat = new ModelPart(this, 32, 0);

    public HumanoidSkullModel() {
        super(0, 0, 64, 64);
        this.hat.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.25F);
        this.hat.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void m_42818616(float f, float g, float h, float i, float j, float k) {
        super.m_42818616(f, g, h, i, j, k);
        this.skull.rotationY = h * (float) (Math.PI / 180.0);
        this.skull.rotationX = i * (float) (Math.PI / 180.0);
        this.hat.rotationY = this.skull.rotationY;
        this.hat.rotationX = this.skull.rotationX;
        this.hat.render(k);
    }
}

