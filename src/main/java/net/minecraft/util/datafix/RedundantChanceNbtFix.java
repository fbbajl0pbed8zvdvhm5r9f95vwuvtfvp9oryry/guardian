package net.minecraft.util.datafix;

import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_78351241;

public class RedundantChanceNbtFix extends C_78351241 {
    public RedundantChanceNbtFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "EntityRedundantChanceTagsFix",
            this.m_72622138().m_12844247(C_17592268.f_06849254),
            c_32811432 -> c_32811432.m_21880976(
                C_17592268.m_72489512(),
                c_22499196 -> {
                    C_22499196<?> c_224991962 = c_22499196;
                    if (Objects.equals(
                        c_22499196.m_58132698("HandDropChances"),
                        Optional.of(c_22499196.m_24652055(Stream.generate(() -> c_224991962.m_10304392(0.0F)).limit(2L)))
                    )) {
                        c_22499196 = c_22499196.m_02104771("HandDropChances");
                    }

                    if (Objects.equals(
                        c_22499196.m_58132698("ArmorDropChances"),
                        Optional.of(c_22499196.m_24652055(Stream.generate(() -> c_224991962.m_10304392(0.0F)).limit(4L)))
                    )) {
                        c_22499196 = c_22499196.m_02104771("ArmorDropChances");
                    }

                    return c_22499196;
                }
            )
        );
    }
}

