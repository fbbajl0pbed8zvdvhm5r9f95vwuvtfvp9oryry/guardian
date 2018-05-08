package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;

public class WaterPotionFix extends C_78351241 {
    public WaterPotionFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("tag");
        C_82644596<C_16692459<String, String>> c_82644596 = C_17592268.m_30143339("id", C_17592268.m_65684056("item_name", C_17592268.m_73240577()));
        C_82644596<?> c_826445962 = C_17592268.m_30143339("tag", c_509678492);
        C_82644596<NbtCompound> c_826445963 = C_17592268.m_30097819().m_83153719();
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
                        NbtCompound nbtCompound = c_328114322.m_13619890(c_826445963);
                        if (!nbtCompound.contains("Potion", 8)) {
                            nbtCompound.putString("Potion", "minecraft:water");
                        }

                        return c_32811432.m_95699255(c_826445962, c_328114322.m_57521111(c_826445963, nbtCompound));
                    }
                }

                return c_32811432;
            }
        );
    }
}

