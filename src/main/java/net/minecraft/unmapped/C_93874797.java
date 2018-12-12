package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;

@Environment(EnvType.CLIENT)
public class C_93874797<T extends IllagerEntity> extends IllagerModel<T> {
    public C_93874797(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    @Override
    public void render(T illagerEntity, float f, float g, float h, float i, float j, float k) {
        this.setup(illagerEntity, f, g, h, i, j, k);
        this.head.render(k);
        this.body.render(k);
        this.rightLeg.render(k);
        this.leftLeg.render(k);
        this.rightArm.render(k);
        this.leftArm.render(k);
    }
}

