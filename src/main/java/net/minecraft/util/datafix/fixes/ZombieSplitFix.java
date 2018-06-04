package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_5079365;

public class ZombieSplitFix extends C_5079365 {
    public ZombieSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityZombieSplitFix";
    }

    @Override
    protected String m_1505701(String string, NbtCompound nbtCompound) {
        if (Objects.equals("Zombie", string)) {
            String string2 = "Zombie";
            int i = nbtCompound.getInt("ZombieType");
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
                    nbtCompound.putInt("Profession", i - 1);
                    break;
                case 6:
                    string2 = "Husk";
            }

            nbtCompound.remove("ZombieType");
            return string2;
        } else {
            return string;
        }
    }
}

