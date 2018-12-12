package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_05340280;

@Environment(EnvType.CLIENT)
public abstract class Model<T extends Entity> extends C_05340280 {
    public float attackAnimationProgress;
    public boolean riding;
    public boolean isBaby = true;

    public void render(T entity, float f, float g, float h, float i, float j, float k) {
    }

    public void setup(T entity, float f, float g, float h, float i, float j, float k) {
    }

    public void prepare(T entity, float f, float g, float h) {
    }

    public void m_95427286(Model<T> model) {
        model.attackAnimationProgress = this.attackAnimationProgress;
        model.riding = this.riding;
        model.isBaby = this.isBaby;
    }
}

