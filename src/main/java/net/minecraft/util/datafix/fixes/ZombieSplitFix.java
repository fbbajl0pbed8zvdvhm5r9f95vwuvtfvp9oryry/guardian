package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_57468525;

public class ZombieSplitFix extends C_57468525 {
    public ZombieSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityZombieSplitFix";
    }

    @Override
    protected C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196) {
        if (Objects.equals("Zombie", string)) {
            String string2 = "Zombie";
            int i = c_22499196.m_62446335("ZombieType");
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
                    c_22499196 = c_22499196.m_19569765("Profession", c_22499196.m_74323788(i - 1));
                    break;
                case 6:
                    string2 = "Husk";
            }

            c_22499196 = c_22499196.m_02104771("ZombieType");
            return C_16692459.m_80240729(string2, c_22499196);
        } else {
            return C_16692459.m_80240729(string, c_22499196);
        }
    }
}

