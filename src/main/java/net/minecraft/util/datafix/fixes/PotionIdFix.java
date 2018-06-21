package net.minecraft.util.datafix.fixes;

import java.util.Objects;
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
import net.minecraft.util.Utils;

public class PotionIdFix extends C_78351241 {
    private static final String[] IDS = Utils.make(new String[128], strings -> {
        strings[0] = "minecraft:water";
        strings[1] = "minecraft:regeneration";
        strings[2] = "minecraft:swiftness";
        strings[3] = "minecraft:fire_resistance";
        strings[4] = "minecraft:poison";
        strings[5] = "minecraft:healing";
        strings[6] = "minecraft:night_vision";
        strings[7] = null;
        strings[8] = "minecraft:weakness";
        strings[9] = "minecraft:strength";
        strings[10] = "minecraft:slowness";
        strings[11] = "minecraft:leaping";
        strings[12] = "minecraft:harming";
        strings[13] = "minecraft:water_breathing";
        strings[14] = "minecraft:invisibility";
        strings[15] = null;
        strings[16] = "minecraft:awkward";
        strings[17] = "minecraft:regeneration";
        strings[18] = "minecraft:swiftness";
        strings[19] = "minecraft:fire_resistance";
        strings[20] = "minecraft:poison";
        strings[21] = "minecraft:healing";
        strings[22] = "minecraft:night_vision";
        strings[23] = null;
        strings[24] = "minecraft:weakness";
        strings[25] = "minecraft:strength";
        strings[26] = "minecraft:slowness";
        strings[27] = "minecraft:leaping";
        strings[28] = "minecraft:harming";
        strings[29] = "minecraft:water_breathing";
        strings[30] = "minecraft:invisibility";
        strings[31] = null;
        strings[32] = "minecraft:thick";
        strings[33] = "minecraft:strong_regeneration";
        strings[34] = "minecraft:strong_swiftness";
        strings[35] = "minecraft:fire_resistance";
        strings[36] = "minecraft:strong_poison";
        strings[37] = "minecraft:strong_healing";
        strings[38] = "minecraft:night_vision";
        strings[39] = null;
        strings[40] = "minecraft:weakness";
        strings[41] = "minecraft:strong_strength";
        strings[42] = "minecraft:slowness";
        strings[43] = "minecraft:strong_leaping";
        strings[44] = "minecraft:strong_harming";
        strings[45] = "minecraft:water_breathing";
        strings[46] = "minecraft:invisibility";
        strings[47] = null;
        strings[48] = null;
        strings[49] = "minecraft:strong_regeneration";
        strings[50] = "minecraft:strong_swiftness";
        strings[51] = "minecraft:fire_resistance";
        strings[52] = "minecraft:strong_poison";
        strings[53] = "minecraft:strong_healing";
        strings[54] = "minecraft:night_vision";
        strings[55] = null;
        strings[56] = "minecraft:weakness";
        strings[57] = "minecraft:strong_strength";
        strings[58] = "minecraft:slowness";
        strings[59] = "minecraft:strong_leaping";
        strings[60] = "minecraft:strong_harming";
        strings[61] = "minecraft:water_breathing";
        strings[62] = "minecraft:invisibility";
        strings[63] = null;
        strings[64] = "minecraft:mundane";
        strings[65] = "minecraft:long_regeneration";
        strings[66] = "minecraft:long_swiftness";
        strings[67] = "minecraft:long_fire_resistance";
        strings[68] = "minecraft:long_poison";
        strings[69] = "minecraft:healing";
        strings[70] = "minecraft:long_night_vision";
        strings[71] = null;
        strings[72] = "minecraft:long_weakness";
        strings[73] = "minecraft:long_strength";
        strings[74] = "minecraft:long_slowness";
        strings[75] = "minecraft:long_leaping";
        strings[76] = "minecraft:harming";
        strings[77] = "minecraft:long_water_breathing";
        strings[78] = "minecraft:long_invisibility";
        strings[79] = null;
        strings[80] = "minecraft:awkward";
        strings[81] = "minecraft:long_regeneration";
        strings[82] = "minecraft:long_swiftness";
        strings[83] = "minecraft:long_fire_resistance";
        strings[84] = "minecraft:long_poison";
        strings[85] = "minecraft:healing";
        strings[86] = "minecraft:long_night_vision";
        strings[87] = null;
        strings[88] = "minecraft:long_weakness";
        strings[89] = "minecraft:long_strength";
        strings[90] = "minecraft:long_slowness";
        strings[91] = "minecraft:long_leaping";
        strings[92] = "minecraft:harming";
        strings[93] = "minecraft:long_water_breathing";
        strings[94] = "minecraft:long_invisibility";
        strings[95] = null;
        strings[96] = "minecraft:thick";
        strings[97] = "minecraft:regeneration";
        strings[98] = "minecraft:swiftness";
        strings[99] = "minecraft:long_fire_resistance";
        strings[100] = "minecraft:poison";
        strings[101] = "minecraft:strong_healing";
        strings[102] = "minecraft:long_night_vision";
        strings[103] = null;
        strings[104] = "minecraft:long_weakness";
        strings[105] = "minecraft:strength";
        strings[106] = "minecraft:long_slowness";
        strings[107] = "minecraft:leaping";
        strings[108] = "minecraft:strong_harming";
        strings[109] = "minecraft:long_water_breathing";
        strings[110] = "minecraft:long_invisibility";
        strings[111] = null;
        strings[112] = null;
        strings[113] = "minecraft:regeneration";
        strings[114] = "minecraft:swiftness";
        strings[115] = "minecraft:long_fire_resistance";
        strings[116] = "minecraft:poison";
        strings[117] = "minecraft:strong_healing";
        strings[118] = "minecraft:long_night_vision";
        strings[119] = null;
        strings[120] = "minecraft:long_weakness";
        strings[121] = "minecraft:strength";
        strings[122] = "minecraft:long_slowness";
        strings[123] = "minecraft:leaping";
        strings[124] = "minecraft:strong_harming";
        strings[125] = "minecraft:long_water_breathing";
        strings[126] = "minecraft:long_invisibility";
        strings[127] = null;
    });

    public PotionIdFix(C_16776919 c_16776919, boolean bl) {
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
            "ItemPotionFix",
            c_50967849,
            c_32811432 -> {
                Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_82644596);
                if (optional.isPresent() && Objects.equals(optional.get().m_43755248(), "minecraft:potion")) {
                    C_22499196<?> c_22499196 = c_32811432.m_13619890(C_17592268.m_72489512());
                    Optional<? extends C_32811432<?>> optional2 = c_32811432.m_17268687(c_826445962);
                    short s = c_22499196.m_58132698("Damage").flatMap(C_22499196::m_12658505).orElse(0).shortValue();
                    if (optional2.isPresent()) {
                        C_32811432<?> c_328114322 = c_32811432;
                        C_22499196<?> c_224991962 = optional2.get().m_13619890(C_17592268.m_72489512());
                        Optional<String> optional3 = c_224991962.m_58132698("Potion").flatMap(C_22499196::m_14072185);
                        if (!optional3.isPresent()) {
                            String string = IDS[s & 127];
                            C_32811432<?> c_328114323 = optional2.get()
                                .m_57521111(
                                    C_17592268.m_72489512(),
                                    c_224991962.m_19569765("Potion", c_224991962.m_87124683(string == null ? "minecraft:water" : string))
                                );
                            c_328114322 = c_328114322.m_95699255(c_826445962, c_328114323);
                            if ((s & 16384) == 16384) {
                                c_328114322 = c_328114322.m_57521111(
                                    c_82644596, C_16692459.m_80240729(C_17592268.f_88183208.m_39296074(), "minecraft:splash_potion")
                                );
                            }
                        }

                        if (s != 0) {
                            c_22499196 = c_22499196.m_19569765("Damage", c_22499196.m_03445762((short)0));
                        }

                        return c_328114322.m_57521111(C_17592268.m_72489512(), c_22499196);
                    }
                }

                return c_32811432;
            }
        );
    }
}

