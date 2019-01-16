package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.GiantEntity;

@Environment(EnvType.CLIENT)
public class C_2999544 extends C_1933053<GiantEntity> {
    public C_2999544() {
        this(0.0F, false);
    }

    public C_2999544(float f, boolean bl) {
        super(f, 0.0F, 64, bl ? 32 : 64);
    }

    public boolean m_5921461(GiantEntity giantEntity) {
        return false;
    }
}

