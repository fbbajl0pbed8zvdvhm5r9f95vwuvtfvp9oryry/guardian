package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ZombieVillagerTypeFix implements DataFix {
    private static final Random RANDOM = new Random();

    @Override
    public int getVersion() {
        return 502;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("Zombie".equals(nbtCompound.getString("id")) && nbtCompound.getBoolean("IsVillager")) {
            if (!nbtCompound.contains("ZombieType", 99)) {
                int i = -1;
                if (nbtCompound.contains("VillagerProfession", 99)) {
                    try {
                        i = this.convertProfessionToType(nbtCompound.getInt("VillagerProfession"));
                    } catch (RuntimeException var4) {
                    }
                }

                if (i == -1) {
                    i = this.convertProfessionToType(RANDOM.nextInt(5));
                }

                nbtCompound.putInt("ZombieType", i);
            }

            nbtCompound.remove("IsVillager");
        }

        return nbtCompound;
    }

    private int convertProfessionToType(int i) {
        return i >= 0 && i < 5 ? i : -1;
    }
}

