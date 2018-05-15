package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_41040413;

public class HorseSplitFix extends C_41040413 {
    public HorseSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityHorseSplitFix";
    }

    @Override
    protected String m_24876418(String string, NbtCompound nbtCompound) {
        if (Objects.equals("EntityHorse", string)) {
            int i = nbtCompound.getInt("Type");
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

            nbtCompound.remove("Type");
            return string2;
        } else {
            return string;
        }
    }
}

