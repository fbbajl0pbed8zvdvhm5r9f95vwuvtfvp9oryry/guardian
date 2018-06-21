package net.minecraft.util.datafix.fixes;

import java.util.Random;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_8215692;

public class ZombieVillagerTypeFix extends C_6128795 {
    private static final Random RANDOM = new Random();

    public ZombieVillagerTypeFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "EntityZombieVillagerTypeFix", C_3580359.f_1648932, "Zombie");
    }

    public C_8215692<?> m_2498905(C_8215692<?> c_8215692) {
        if (c_8215692.m_1542783("IsVillager")) {
            if (!c_8215692.m_4434135("ZombieType").isPresent()) {
                int i = this.convertProfessionToType(c_8215692.m_7804424("VillagerProfession", -1));
                if (i == -1) {
                    i = this.convertProfessionToType(RANDOM.nextInt(6));
                }

                c_8215692 = c_8215692.m_8354728("ZombieType", c_8215692.m_2000097(i));
            }

            c_8215692 = c_8215692.m_4282120("IsVillager");
        }

        return c_8215692;
    }

    private int convertProfessionToType(int i) {
        return i >= 0 && i < 6 ? i : -1;
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), this::m_2498905);
    }
}

