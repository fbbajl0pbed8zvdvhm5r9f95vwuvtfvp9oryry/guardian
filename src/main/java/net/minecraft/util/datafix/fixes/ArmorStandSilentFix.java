package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_8215692;

public class ArmorStandSilentFix extends C_6128795 {
    public ArmorStandSilentFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityArmorStandSilentFix", C_3580359.f_1648932, "ArmorStand");
    }

    public C_8215692<?> m_4059729(C_8215692<?> c_8215692) {
        return c_8215692.m_1542783("Silent") && !c_8215692.m_1542783("Marker") ? c_8215692.m_4282120("Silent") : c_8215692;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_4059729);
    }
}

