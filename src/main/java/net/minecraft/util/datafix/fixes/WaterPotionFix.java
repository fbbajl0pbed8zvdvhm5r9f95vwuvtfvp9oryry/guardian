package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class WaterPotionFix extends C_78351241 {
    public WaterPotionFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339(
            "id", C_17592268.m_65684056(C_17592268.f_88183208.m_39296074(), C_17592268.m_73240577())
        );
        C_82644596<?> c_826445962 = c_50967849.m_75424284("tag");
        return this.m_72574737(
            "ItemWaterPotionFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
                if (optional.isPresent()) {
                    String string = optional.get().m_43755248();
                    if ("minecraft:potion".equals(string)
                        || "minecraft:splash_potion".equals(string)
                        || "minecraft:lingering_potion".equals(string)
                        || "minecraft:tipped_arrow".equals(string)) {
                        C_32811432<?> c_328114322 = c_32811432.m_30808008(c_826445962);
                        C_22499196<?> c_22499196 = c_328114322.m_13619890(C_17592268.m_72489512());
                        if (!c_22499196.m_58132698("Potion").flatMap(C_22499196::m_14072185).isPresent()) {
                            c_22499196 = c_22499196.m_19569765("Potion", c_22499196.m_87124683("minecraft:water"));
                        }

                        return c_32811432.m_95699255(c_826445962, c_328114322.m_57521111(C_17592268.m_72489512(), c_22499196));
                    }
                }

                return c_32811432;
            }
        );
    }
}

