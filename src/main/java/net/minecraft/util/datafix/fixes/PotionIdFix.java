package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class PotionIdFix extends C_2182729 {
    private static final String[] IDS = new String[128];

    public PotionIdFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = c_9475358.m_7558365("tag");
        return this.m_2540837("ItemPotionFix", c_9475358, c_2062529 -> {
            Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
            if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:potion")) {
                NbtCompound nbtCompound = c_2062529.m_9099615(C_3580359.m_4619061());
                Optional<? extends C_2062529<?>> optional2 = c_2062529.m_9067389(c_47428122);
                short s = nbtCompound.getShort("Damage");
                if (optional2.isPresent()) {
                    C_2062529<?> c_20625292 = c_2062529;
                    NbtCompound nbtCompound2 = optional2.get().m_9099615(C_3580359.m_4619061());
                    if (!nbtCompound2.contains("Potion", 8)) {
                        String string = IDS[s & 127];
                        nbtCompound2.putString("Potion", string == null ? "minecraft:water" : string);
                        C_2062529<?> c_20625293 = optional2.get().m_1112527(C_3580359.m_4619061(), nbtCompound2);
                        c_20625292 = c_20625292.m_2792316(c_47428122, c_20625293);
                        if ((s & 16384) == 16384) {
                            c_20625292 = c_20625292.m_1112527(c_4742812, C_3327223.m_4516495(C_3580359.f_6399317.typeName(), "minecraft:splash_potion"));
                        }
                    }

                    if (s != 0) {
                        nbtCompound.putShort("Damage", (short)0);
                    }

                    return c_20625292.m_1112527(C_3580359.m_4619061(), nbtCompound);
                }
            }

            return c_2062529;
        });
    }

    static {
        IDS[0] = "minecraft:water";
        IDS[1] = "minecraft:regeneration";
        IDS[2] = "minecraft:swiftness";
        IDS[3] = "minecraft:fire_resistance";
        IDS[4] = "minecraft:poison";
        IDS[5] = "minecraft:healing";
        IDS[6] = "minecraft:night_vision";
        IDS[7] = null;
        IDS[8] = "minecraft:weakness";
        IDS[9] = "minecraft:strength";
        IDS[10] = "minecraft:slowness";
        IDS[11] = "minecraft:leaping";
        IDS[12] = "minecraft:harming";
        IDS[13] = "minecraft:water_breathing";
        IDS[14] = "minecraft:invisibility";
        IDS[15] = null;
        IDS[16] = "minecraft:awkward";
        IDS[17] = "minecraft:regeneration";
        IDS[18] = "minecraft:swiftness";
        IDS[19] = "minecraft:fire_resistance";
        IDS[20] = "minecraft:poison";
        IDS[21] = "minecraft:healing";
        IDS[22] = "minecraft:night_vision";
        IDS[23] = null;
        IDS[24] = "minecraft:weakness";
        IDS[25] = "minecraft:strength";
        IDS[26] = "minecraft:slowness";
        IDS[27] = "minecraft:leaping";
        IDS[28] = "minecraft:harming";
        IDS[29] = "minecraft:water_breathing";
        IDS[30] = "minecraft:invisibility";
        IDS[31] = null;
        IDS[32] = "minecraft:thick";
        IDS[33] = "minecraft:strong_regeneration";
        IDS[34] = "minecraft:strong_swiftness";
        IDS[35] = "minecraft:fire_resistance";
        IDS[36] = "minecraft:strong_poison";
        IDS[37] = "minecraft:strong_healing";
        IDS[38] = "minecraft:night_vision";
        IDS[39] = null;
        IDS[40] = "minecraft:weakness";
        IDS[41] = "minecraft:strong_strength";
        IDS[42] = "minecraft:slowness";
        IDS[43] = "minecraft:strong_leaping";
        IDS[44] = "minecraft:strong_harming";
        IDS[45] = "minecraft:water_breathing";
        IDS[46] = "minecraft:invisibility";
        IDS[47] = null;
        IDS[48] = null;
        IDS[49] = "minecraft:strong_regeneration";
        IDS[50] = "minecraft:strong_swiftness";
        IDS[51] = "minecraft:fire_resistance";
        IDS[52] = "minecraft:strong_poison";
        IDS[53] = "minecraft:strong_healing";
        IDS[54] = "minecraft:night_vision";
        IDS[55] = null;
        IDS[56] = "minecraft:weakness";
        IDS[57] = "minecraft:strong_strength";
        IDS[58] = "minecraft:slowness";
        IDS[59] = "minecraft:strong_leaping";
        IDS[60] = "minecraft:strong_harming";
        IDS[61] = "minecraft:water_breathing";
        IDS[62] = "minecraft:invisibility";
        IDS[63] = null;
        IDS[64] = "minecraft:mundane";
        IDS[65] = "minecraft:long_regeneration";
        IDS[66] = "minecraft:long_swiftness";
        IDS[67] = "minecraft:long_fire_resistance";
        IDS[68] = "minecraft:long_poison";
        IDS[69] = "minecraft:healing";
        IDS[70] = "minecraft:long_night_vision";
        IDS[71] = null;
        IDS[72] = "minecraft:long_weakness";
        IDS[73] = "minecraft:long_strength";
        IDS[74] = "minecraft:long_slowness";
        IDS[75] = "minecraft:long_leaping";
        IDS[76] = "minecraft:harming";
        IDS[77] = "minecraft:long_water_breathing";
        IDS[78] = "minecraft:long_invisibility";
        IDS[79] = null;
        IDS[80] = "minecraft:awkward";
        IDS[81] = "minecraft:long_regeneration";
        IDS[82] = "minecraft:long_swiftness";
        IDS[83] = "minecraft:long_fire_resistance";
        IDS[84] = "minecraft:long_poison";
        IDS[85] = "minecraft:healing";
        IDS[86] = "minecraft:long_night_vision";
        IDS[87] = null;
        IDS[88] = "minecraft:long_weakness";
        IDS[89] = "minecraft:long_strength";
        IDS[90] = "minecraft:long_slowness";
        IDS[91] = "minecraft:long_leaping";
        IDS[92] = "minecraft:harming";
        IDS[93] = "minecraft:long_water_breathing";
        IDS[94] = "minecraft:long_invisibility";
        IDS[95] = null;
        IDS[96] = "minecraft:thick";
        IDS[97] = "minecraft:regeneration";
        IDS[98] = "minecraft:swiftness";
        IDS[99] = "minecraft:long_fire_resistance";
        IDS[100] = "minecraft:poison";
        IDS[101] = "minecraft:strong_healing";
        IDS[102] = "minecraft:long_night_vision";
        IDS[103] = null;
        IDS[104] = "minecraft:long_weakness";
        IDS[105] = "minecraft:strength";
        IDS[106] = "minecraft:long_slowness";
        IDS[107] = "minecraft:leaping";
        IDS[108] = "minecraft:strong_harming";
        IDS[109] = "minecraft:long_water_breathing";
        IDS[110] = "minecraft:long_invisibility";
        IDS[111] = null;
        IDS[112] = null;
        IDS[113] = "minecraft:regeneration";
        IDS[114] = "minecraft:swiftness";
        IDS[115] = "minecraft:long_fire_resistance";
        IDS[116] = "minecraft:poison";
        IDS[117] = "minecraft:strong_healing";
        IDS[118] = "minecraft:long_night_vision";
        IDS[119] = null;
        IDS[120] = "minecraft:long_weakness";
        IDS[121] = "minecraft:strength";
        IDS[122] = "minecraft:long_slowness";
        IDS[123] = "minecraft:leaping";
        IDS[124] = "minecraft:strong_harming";
        IDS[125] = "minecraft:long_water_breathing";
        IDS[126] = "minecraft:long_invisibility";
        IDS[127] = null;
    }
}

