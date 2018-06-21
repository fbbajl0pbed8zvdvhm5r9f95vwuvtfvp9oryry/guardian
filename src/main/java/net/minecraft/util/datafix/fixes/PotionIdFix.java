package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.Utils;

public class PotionIdFix extends C_2182729 {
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

    public PotionIdFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = c_9475358.m_7558365("tag");
        return this.m_2540837(
            "ItemPotionFix",
            c_9475358,
            c_2062529 -> {
                Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
                if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:potion")) {
                    C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
                    Optional<? extends C_2062529<?>> optional2 = c_2062529.m_9067389(c_47428122);
                    short s = c_8215692.m_4434135("Damage").flatMap(C_8215692::m_3169012).orElse(0).shortValue();
                    if (optional2.isPresent()) {
                        C_2062529<?> c_20625292 = c_2062529;
                        C_8215692<?> c_82156922 = optional2.get().m_9099615(C_3580359.m_4619061());
                        Optional<String> optional3 = c_82156922.m_4434135("Potion").flatMap(C_8215692::m_4405949);
                        if (!optional3.isPresent()) {
                            String string = IDS[s & 127];
                            C_2062529<?> c_20625293 = optional2.get()
                                .m_1112527(
                                    C_3580359.m_4619061(), c_82156922.m_8354728("Potion", c_82156922.m_7591689(string == null ? "minecraft:water" : string))
                                );
                            c_20625292 = c_20625292.m_2792316(c_47428122, c_20625293);
                            if ((s & 16384) == 16384) {
                                c_20625292 = c_20625292.m_1112527(c_4742812, C_3327223.m_4516495(C_3580359.f_6399317.typeName(), "minecraft:splash_potion"));
                            }
                        }

                        if (s != 0) {
                            c_8215692 = c_8215692.m_8354728("Damage", c_8215692.m_5370300((short)0));
                        }

                        return c_20625292.m_1112527(C_3580359.m_4619061(), c_8215692);
                    }
                }

                return c_2062529;
            }
        );
    }
}

