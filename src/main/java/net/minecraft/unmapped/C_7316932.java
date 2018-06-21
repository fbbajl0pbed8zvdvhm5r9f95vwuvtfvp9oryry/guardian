package net.minecraft.unmapped;

import java.util.stream.Collectors;

public class C_7316932 extends C_2182729 {
    public C_7316932(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "OptionsKeyTranslationFix",
            this.m_6724949().m_2073957(C_3580359.f_8066837),
            c_2062529 -> c_2062529.m_9613191(
                C_3580359.m_4619061(), c_8215692 -> c_8215692.m_6593643().map(map -> c_8215692.m_3926393(map.entrySet().stream().map(entry -> {
                    if (entry.getKey().m_4405949().orElse("").startsWith("key_")) {
                        String string = entry.getValue().m_4405949().orElse("");
                        if (!string.startsWith("key.mouse") && !string.startsWith("scancode.")) {
                            return C_3327223.m_4516495(entry.getKey(), c_8215692.m_7591689("key.keyboard." + string.substring("key.".length())));
                        }
                    }

                    return C_3327223.m_4516495(entry.getKey(), entry.getValue());
                }).collect(Collectors.toMap(C_3327223::m_1278000, C_3327223::m_2074969)))).orElse(c_8215692)
            )
        );
    }
}

