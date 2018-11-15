package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;

public interface C_4983465 {
    @Nullable
    BlockView m_6525570(int i, int j);

    default void m_9405110(LightType lightType, int i, int j, int k) {
    }

    BlockView m_8827957();
}

