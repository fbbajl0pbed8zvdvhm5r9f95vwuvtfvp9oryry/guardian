package net.minecraft.util.datafix.fixes;

import java.util.UUID;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;

public class StringUuidFix extends C_2182729 {
    public StringUuidFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "EntityStringUuidFix",
            this.m_6724949().m_2073957(C_3580359.f_1648932),
            c_2062529 -> c_2062529.m_9613191(
                C_3580359.m_4619061(),
                c_8215692 -> {
                    if (c_8215692.m_4434135("UUID").flatMap(C_8215692::m_4405949).isPresent()) {
                        UUID uUID = UUID.fromString(c_8215692.m_6577351("UUID"));
                        return c_8215692.m_4282120("UUID")
                            .m_8354728("UUIDMost", c_8215692.m_4007054(uUID.getMostSignificantBits()))
                            .m_8354728("UUIDLeast", c_8215692.m_4007054(uUID.getLeastSignificantBits()));
                    } else {
                        return c_8215692;
                    }
                }
            )
        );
    }
}

