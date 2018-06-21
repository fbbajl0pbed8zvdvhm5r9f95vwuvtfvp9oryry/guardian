package net.minecraft.unmapped;

import java.util.Objects;

public class C_5323928 extends C_2182729 {
    public C_5323928(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_8006064);
        C_9475358<?> c_94753582 = this.m_5723448().m_2073957(C_3580359.f_8006064);
        C_9475358<C_3327223<String, C_6158535<Integer, String>>> c_94753583 = C_3580359.m_5125751(
            C_3580359.f_8006064.typeName(), C_3580359.m_4619582(C_3580359.m_2631574(), C_3580359.m_0433448())
        );
        C_9475358<C_3327223<String, String>> c_94753584 = C_3580359.m_5125751(C_3580359.f_8006064.typeName(), C_3580359.m_0433448());
        if (Objects.equals(c_9475358, c_94753583) && Objects.equals(c_94753582, c_94753584)) {
            return this.m_8592687(
                "BlockNameFlatteningFix",
                c_94753583,
                c_94753584,
                c_8785082 -> c_3327223 -> c_3327223.m_2027688(
                    c_6158535 -> c_6158535.m_5023407(C_2770879::m_4899528, string -> C_2770879.m_2852143(C_2367458.m_3583339(string)))
                )
            );
        } else {
            throw new IllegalStateException("Expected and actual types don't match.");
        }
    }
}

