package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;

public class ZombieVillagerTypeFix extends C_6128795 {
    private static final Random RANDOM = new Random();

    public ZombieVillagerTypeFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityZombieVillagerTypeFix", C_3580359.f_1648932, "Zombie");
    }

    public NbtCompound m_2498905(NbtCompound nbtCompound) {
        if (nbtCompound.getBoolean("IsVillager")) {
            if (!nbtCompound.contains("ZombieType", 99)) {
                int i = -1;
                if (nbtCompound.contains("VillagerProfession", 99)) {
                    try {
                        i = this.convertProfessionToType(nbtCompound.getInt("VillagerProfession"));
                    } catch (RuntimeException var4) {
                    }
                }

                if (i == -1) {
                    i = this.convertProfessionToType(RANDOM.nextInt(6));
                }

                nbtCompound.putInt("ZombieType", i);
            }

            nbtCompound.remove("IsVillager");
        }

        return nbtCompound;
    }

    private int convertProfessionToType(int i) {
        return i >= 0 && i < 6 ? i : -1;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_2498905);
    }
}

