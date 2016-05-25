package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.entity.living.mob.monster.ZombieType;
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
                ZombieType zombieType = null;
                if (nbtCompound.contains("VillagerProfession", 99)) {
                    try {
                        zombieType = ZombieType.byId(nbtCompound.getInt("VillagerProfession") + 1);
                    } catch (RuntimeException var4) {
                    }
                }

                if (zombieType == null) {
                    zombieType = ZombieType.byId(RANDOM.nextInt(5) + 1);
                }

                nbtCompound.putInt("ZombieType", zombieType.getId());
            }

            nbtCompound.remove("IsVillager");
        }

        return nbtCompound;
    }
}

