package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_41040413;

public class ZombieSplitFix extends C_41040413 {
    public ZombieSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityZombieSplitFix";
    }

    @Override
    protected String m_24876418(String string, NbtCompound nbtCompound) {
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

