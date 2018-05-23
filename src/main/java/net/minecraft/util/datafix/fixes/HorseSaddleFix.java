package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_82644596;

public class HorseSaddleFix extends C_44893374 {
    public HorseSaddleFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityHorseSaddleFix", C_17592268.f_06849254, "EntityHorse");
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        C_50967849<?> c_50967849 = this.m_72622138().m_87356508(C_17592268.f_31537164);
        C_82644596<?> c_826445962 = C_17592268.m_30143339("SaddleItem", c_50967849);
        Optional<? extends C_32811432<?>> optional = c_32811432.m_17268687(c_826445962);
        NbtCompound nbtCompound = c_32811432.m_13619890(C_17592268.m_72489512());
        if (!optional.isPresent() && nbtCompound.getBoolean("Saddle")) {
            C_32811432<?> c_328114322 = c_50967849.m_02018918().orElseThrow(IllegalStateException::new);
            c_328114322 = c_328114322.m_57521111(c_82644596, C_16692459.m_80240729(C_17592268.f_88183208.m_39296074(), "minecraft:saddle"));
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putByte("Count", (byte)1);
            nbtCompound2.putShort("Damage", (short)0);
            c_328114322 = c_328114322.m_57521111(C_17592268.m_72489512(), nbtCompound2);
            nbtCompound.remove("Saddle");
            return c_32811432.m_95699255(c_826445962, c_328114322).m_57521111(C_17592268.m_72489512(), nbtCompound);
        } else {
            return c_32811432;
        }
    }
}

