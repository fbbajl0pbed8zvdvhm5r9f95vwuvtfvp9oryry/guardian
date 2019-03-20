package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.unmapped.C_30909473;

@Environment(EnvType.CLIENT)
public class ZombieModel<T extends ZombieEntity> extends C_30909473<T> {
    public ZombieModel() {
        this(0.0F, false);
    }

    public ZombieModel(float f, boolean bl) {
        super(f, 0.0F, 64, bl ? 32 : 64);
    }

    protected ZombieModel(float f, float g, int i, int j) {
        super(f, g, i, j);
    }

    public boolean m_12530353(T zombieEntity) {
        return zombieEntity.m_65250980();
    }
}

