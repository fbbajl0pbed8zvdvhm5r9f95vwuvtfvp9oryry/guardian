package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class HorseSplitFix implements DataFix {
    @Override
    public int getVersion() {
        return 703;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("EntityHorse".equals(nbtCompound.getString("id"))) {
            int i = nbtCompound.getInt("Type");
            switch (i) {
                case 0:
                default:
                    nbtCompound.putString("id", "Horse");
                    break;
                case 1:
                    nbtCompound.putString("id", "Donkey");
                    break;
                case 2:
                    nbtCompound.putString("id", "Mule");
                    break;
                case 3:
                    nbtCompound.putString("id", "ZombieHorse");
                    break;
                case 4:
                    nbtCompound.putString("id", "SkeletonHorse");
            }

            nbtCompound.remove("Type");
        }

        return nbtCompound;
    }
}

