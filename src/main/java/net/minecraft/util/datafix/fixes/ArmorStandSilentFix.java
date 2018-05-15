package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;

public class ArmorStandSilentFix extends C_6128795 {
    public ArmorStandSilentFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityArmorStandSilentFix", C_3580359.f_1648932, "ArmorStand");
    }

    public NbtCompound m_4059729(NbtCompound nbtCompound) {
        if (nbtCompound.getBoolean("Silent") && !nbtCompound.getBoolean("Marker")) {
            nbtCompound.remove("Silent");
        }

        return nbtCompound;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_4059729);
    }
}

