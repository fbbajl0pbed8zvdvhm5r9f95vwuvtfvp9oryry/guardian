package net.minecraft.util.datafix.fixes;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class WaterPotionFix extends C_2182729 {
    public WaterPotionFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_9475358<?> c_94753582 = c_9475358.m_7960740("tag");
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751("item_name", C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = C_3580359.m_8534045("tag", c_94753582);
        C_4742812<NbtCompound> c_47428123 = C_3580359.m_3300846().m_5629522();
        return this.m_2540837(
            "ItemWaterPotionFix",
            c_9475358,
            c_2062529 -> {
                Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
                if (optional.isPresent()) {
                    String string = optional.get().m_2074969();
                    if ("minecraft:potion".equals(string)
                        || "minecraft:splash_potion".equals(string)
                        || "minecraft:lingering_potion".equals(string)
                        || "minecraft:tipped_arrow".equals(string)) {
                        C_2062529<?> c_20625292 = c_2062529.m_2355268(c_47428122);
                        NbtCompound nbtCompound = c_20625292.m_9099615(c_47428123);
                        if (!nbtCompound.contains("Potion", 8)) {
                            nbtCompound.putString("Potion", "minecraft:water");
                        }

                        return c_2062529.m_2792316(c_47428122, c_20625292.m_1112527(c_47428123, nbtCompound));
                    }
                }

                return c_2062529;
            }
        );
    }
}

