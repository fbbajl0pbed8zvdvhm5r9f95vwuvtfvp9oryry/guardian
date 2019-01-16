package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.GiantEntity;

@Environment(EnvType.CLIENT)
public class C_15285452 extends C_30909473<GiantEntity> {
    public C_15285452() {
        this(0.0F, false);
    }

    public C_15285452(float f, boolean bl) {
        super(f, 0.0F, 64, bl ? 32 : 64);
    }

    public boolean m_16506409(GiantEntity giantEntity) {
        return false;
    }
}

