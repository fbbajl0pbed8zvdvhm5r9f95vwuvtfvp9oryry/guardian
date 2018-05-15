package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;

public class ZombieVillagerTypeFix extends C_44893374 {
    private static final Random RANDOM = new Random();

    public ZombieVillagerTypeFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityZombieVillagerTypeFix", C_17592268.f_06849254, "Zombie");
    }

    public NbtCompound m_94317550(NbtCompound nbtCompound) {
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
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_94317550);
    }
}

