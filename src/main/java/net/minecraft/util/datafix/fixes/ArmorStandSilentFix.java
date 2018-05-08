package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;
import net.minecraft.unmapped.C_82644596;

public class ArmorStandSilentFix extends C_44893374 {
    public ArmorStandSilentFix(int i, boolean bl) {
        super(i, bl, "EntityArmorStandSilentFix", C_17592268.f_06849254, "ArmorStand");
    }

    public NbtCompound m_77103405(NbtCompound nbtCompound) {
        if (nbtCompound.getBoolean("Silent") && !nbtCompound.getBoolean("Marker")) {
            nbtCompound.remove("Silent");
        }

        return nbtCompound;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
        return c_32811432.m_57521111(c_82644596, this.m_77103405(nbtCompound));
    }
}

