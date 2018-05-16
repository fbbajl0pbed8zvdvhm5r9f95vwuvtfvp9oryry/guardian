package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;

public class C_23347079 extends C_78351241 {
    public C_23347079(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_82644596<String> c_82644596 = C_17592268.m_30143339("id", C_17592268.m_73240577());
        return this.m_72574737(
            "BlockEntityCustomNameToComponentFix",
            this.m_72622138().m_12844247(C_17592268.f_52617100),
            c_32811432 -> c_32811432.m_21880976(C_17592268.m_72489512(), nbtCompound -> {
                Optional<String> optional = c_32811432.m_76937684(c_82644596);
                return optional.isPresent() && Objects.equals(optional.get(), "minecraft:command_block") ? nbtCompound : C_62969989.m_09242472(nbtCompound);
            })
        );
    }
}

