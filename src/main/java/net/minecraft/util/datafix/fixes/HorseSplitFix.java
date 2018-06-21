package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_1743393;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;

public class HorseSplitFix extends C_1743393 {
    public HorseSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityHorseSplitFix";
    }

    @Override
    protected C_3327223<String, C_2062529<?>> m_7154868(String string, C_2062529<?> c_2062529) {
        C_8215692<?> c_8215692 = c_2062529.m_9099615(C_3580359.m_4619061());
        if (Objects.equals("EntityHorse", string)) {
            int i = c_8215692.m_5130177("Type");
            String string2;
            switch (i) {
                case 0:
                default:
                    string2 = "Horse";
                    break;
                case 1:
                    string2 = "Donkey";
                    break;
                case 2:
                    string2 = "Mule";
                    break;
                case 3:
                    string2 = "ZombieHorse";
                    break;
                case 4:
                    string2 = "SkeletonHorse";
            }

            c_8215692.m_4282120("Type");
            C_9475358<?> c_9475358 = this.m_5723448().m_9798566(C_3580359.f_1648932).m_9153264().get(string2);
            return C_3327223.m_4516495(
                string2, c_9475358.m_6462567(c_2062529.m_0909115()).m_2074969().orElseThrow(() -> new IllegalStateException("Could not parse the new horse"))
            );
        } else {
            return C_3327223.m_4516495(string, c_2062529);
        }
    }
}

