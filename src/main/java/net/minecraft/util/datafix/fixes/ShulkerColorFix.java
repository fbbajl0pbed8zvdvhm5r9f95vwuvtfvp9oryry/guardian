package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_8215692;

public class ShulkerColorFix extends C_6128795 {
    public ShulkerColorFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityShulkerColorFix", C_3580359.f_1648932, "minecraft:shulker");
    }

    public C_8215692<?> m_9757596(C_8215692<?> c_8215692) {
        return !c_8215692.m_4434135("Color").map(C_8215692::m_3169012).isPresent() ? c_8215692.m_8354728("Color", c_8215692.m_5470005((byte)10)) : c_8215692;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_9757596);
    }
}

