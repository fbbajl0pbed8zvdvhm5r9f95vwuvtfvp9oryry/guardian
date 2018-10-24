package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class C_93874797 extends IllagerModel {
    public C_93874797(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.head.render(k);
        this.body.render(k);
        this.rightLeg.render(k);
        this.leftLeg.render(k);
        this.rightArm.render(k);
        this.leftArm.render(k);
    }
}

