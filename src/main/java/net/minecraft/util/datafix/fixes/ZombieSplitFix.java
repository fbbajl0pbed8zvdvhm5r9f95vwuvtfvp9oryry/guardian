package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5079365;
import net.minecraft.unmapped.C_8215692;

public class ZombieSplitFix extends C_5079365 {
    public ZombieSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityZombieSplitFix";
    }

    @Override
    protected C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692) {
        if (Objects.equals("Zombie", string)) {
            String string2 = "Zombie";
            int i = c_8215692.m_5130177("ZombieType");
            switch (i) {
                case 0:
                default:
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                    string2 = "ZombieVillager";
                    c_8215692 = c_8215692.m_8354728("Profession", c_8215692.m_2000097(i - 1));
                    break;
                case 6:
                    string2 = "Husk";
            }

            c_8215692 = c_8215692.m_4282120("ZombieType");
            return C_3327223.m_4516495(string2, c_8215692);
        } else {
            return C_3327223.m_4516495(string, c_8215692);
        }
    }
}

