package net.minecraft.util.datafix;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;

public class RedundantChanceNbtFix extends C_2182729 {
    public RedundantChanceNbtFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "EntityRedundantChanceTagsFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            c_2062529 -> c_2062529.m_9613191(
                C_3580359.m_4619061(),
                c_8215692 -> {
                    C_8215692<?> c_82156922 = c_8215692;
                    if (Objects.equals(
                        c_8215692.m_4434135("HandDropChances"), Optional.of(c_8215692.m_9862181(Stream.generate(() -> c_82156922.m_5076417(0.0F)).limit(2L)))
                    )) {
                        c_8215692 = c_8215692.m_4282120("HandDropChances");
                    }

                    if (Objects.equals(
                        c_8215692.m_4434135("ArmorDropChances"), Optional.of(c_8215692.m_9862181(Stream.generate(() -> c_82156922.m_5076417(0.0F)).limit(4L)))
                    )) {
                        c_8215692 = c_8215692.m_4282120("ArmorDropChances");
                    }

                    return c_8215692;
                }
            )
        );
    }
}

