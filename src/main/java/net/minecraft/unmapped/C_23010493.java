package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;

public interface C_23010493 {
    @Nullable
    BlockView m_16648713(int i, int j);

    default void m_52243058(LightType lightType, int i, int j, int k) {
    }

    BlockView m_18984568();
}

