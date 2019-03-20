package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface RealmsAbstractButtonProxy<T extends AbstractRealmsButton<?>> {
    T m_54664459();

    boolean m_35809149();

    void m_74182679(boolean bl);

    boolean m_27545598();

    void m_03063377(boolean bl);
}

