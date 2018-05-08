package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6128795;

public class ZombieVillagerTypeFix extends C_6128795 {
    private static final Random RANDOM = new Random();

    public ZombieVillagerTypeFix(int i, boolean bl) {
        super(i, bl, "EntityZombieVillagerTypeFix", C_3580359.f_1648932, "Zombie");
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
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        NbtCompound nbtCompound = c_2062529.m_9099615(c_4742812);
        return c_2062529.m_1112527(c_4742812, this.m_2498905(nbtCompound));
    }
}

