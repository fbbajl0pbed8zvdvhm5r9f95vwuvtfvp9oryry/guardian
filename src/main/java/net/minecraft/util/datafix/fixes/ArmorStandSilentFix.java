package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;

public class ArmorStandSilentFix extends C_44893374 {
    public ArmorStandSilentFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityArmorStandSilentFix", C_17592268.f_06849254, "ArmorStand");
    }

    public C_22499196<?> m_77103405(C_22499196<?> c_22499196) {
        return c_22499196.m_01521526("Silent") && !c_22499196.m_01521526("Marker") ? c_22499196.m_02104771("Silent") : c_22499196;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_77103405);
    }
}

