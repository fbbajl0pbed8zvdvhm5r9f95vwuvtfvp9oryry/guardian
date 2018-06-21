package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;

public class ZombieVillagerTypeFix extends C_44893374 {
    private static final Random RANDOM = new Random();

    public ZombieVillagerTypeFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "EntityZombieVillagerTypeFix", C_17592268.f_06849254, "Zombie");
    }

    public C_22499196<?> m_94317550(C_22499196<?> c_22499196) {
        if (c_22499196.m_01521526("IsVillager")) {
            if (!c_22499196.m_58132698("ZombieType").isPresent()) {
                int i = this.convertProfessionToType(c_22499196.m_99166680("VillagerProfession", -1));
                if (i == -1) {
                    i = this.convertProfessionToType(RANDOM.nextInt(6));
                }

                c_22499196 = c_22499196.m_19569765("ZombieType", c_22499196.m_74323788(i));
            }

            c_22499196 = c_22499196.m_02104771("IsVillager");
        }

        return c_22499196;
    }

    private int convertProfessionToType(int i) {
        return i >= 0 && i < 6 ? i : -1;
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), this::m_94317550);
    }
}

