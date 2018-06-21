package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import java.util.Optional;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;

public class LowerCaseLanguageFix extends C_2182729 {
    public LowerCaseLanguageFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        return this.m_2540837(
            "OptionsLowerCaseLanguageFix",
            this.m_6724949().m_2073957(C_3580359.f_8066837),
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), c_8215692 -> {
                Optional<String> optional = c_8215692.m_4434135("lang").flatMap(C_8215692::m_4405949);
                return optional.isPresent() ? c_8215692.m_8354728("lang", c_8215692.m_7591689(optional.get().toLowerCase(Locale.ROOT))) : c_8215692;
            })
        );
    }
}

