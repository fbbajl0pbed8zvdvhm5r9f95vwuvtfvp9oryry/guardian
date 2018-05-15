package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;

public class ArmorStandSilentFix extends C_44893374 {
    public ArmorStandSilentFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityArmorStandSilentFix", C_17592268.f_06849254, "ArmorStand");
    }

    public NbtCompound m_77103405(NbtCompound nbtCompound) {
        if (nbtCompound.getBoolean("Silent") && !nbtCompound.getBoolean("Marker")) {
            nbtCompound.remove("Silent");
        }

        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_77103405);
    }
}

