package net.minecraft.util.datafix.fixes;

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

public class WaterPotionFix extends C_2182729 {
    public WaterPotionFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751(C_3580359.f_6399317.typeName(), C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = c_9475358.m_7558365("tag");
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
                        C_8215692<?> c_8215692 = c_20625292.m_9099615(C_3580359.m_4619061());
                        if (!c_8215692.m_4434135("Potion").flatMap(C_8215692::m_4405949).isPresent()) {
                            c_8215692 = c_8215692.m_8354728("Potion", c_8215692.m_7591689("minecraft:water"));
                        }

                        return c_2062529.m_2792316(c_47428122, c_20625292.m_1112527(C_3580359.m_4619061(), c_8215692));
                    }
                }

                return c_2062529;
            }
        );
    }
}

