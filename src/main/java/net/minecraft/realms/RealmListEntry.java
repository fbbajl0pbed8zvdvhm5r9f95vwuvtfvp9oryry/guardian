package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_08318585;

@Environment(EnvType.CLIENT)
public abstract class RealmListEntry extends C_08318585.C_95756557<RealmListEntry> {
    @Override
    public abstract void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f);

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return false;
    }
}

