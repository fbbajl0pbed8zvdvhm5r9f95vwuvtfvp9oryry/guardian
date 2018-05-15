package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class BedColorFix extends C_78351241 {
    public BedColorFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        return this.m_72574737("BedItemColorFix", this.m_72622138().m_12844247(C_17592268.f_31537164), c_32811432 -> {
            Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
            if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:bed")) {
                NbtCompound nbtCompound = c_32811432.m_13619890(C_17592268.m_72489512());
                if (nbtCompound.getShort("Damage") == 0) {
                    nbtCompound.putShort("Damage", (short)14);
                    return c_32811432.m_57521111(C_17592268.m_72489512(), nbtCompound);
                }
            }

            return c_32811432;
        });
    }
}

