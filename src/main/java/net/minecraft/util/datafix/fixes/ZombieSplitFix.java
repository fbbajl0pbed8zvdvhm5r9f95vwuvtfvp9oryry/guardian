package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ZombieSplitFix implements DataFix {
    @Override
    public int getVersion() {
        return 702;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("Zombie".equals(nbtCompound.getString("id"))) {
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
                    nbtCompound.putString("id", "ZombieVillager");
                    nbtCompound.putInt("Profession", i - 1);
                    break;
                case 6:
                    nbtCompound.putString("id", "Husk");
            }

            nbtCompound.remove("ZombieType");
        }

        return nbtCompound;
    }
}

