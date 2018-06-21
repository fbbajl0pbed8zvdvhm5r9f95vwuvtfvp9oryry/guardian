package net.minecraft.unmapped;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

public abstract class C_8473338 extends C_2182729 {
    private final String f_3099365;

    public C_8473338(C_2367458 c_2367458, String string) {
        super(c_2367458, false);
        this.f_3099365 = string;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_8006064);
        C_9475358<C_3327223<String, String>> c_94753582 = C_3580359.m_5125751(C_3580359.f_8006064.typeName(), C_3580359.m_0433448());
        if (!Objects.equals(c_9475358, c_94753582)) {
            throw new IllegalStateException("block type is not what was expected.");
        }

        C_6383824 c_6383824 = this.m_3175980(this.f_3099365 + " for block", c_94753582, c_8785082 -> c_3327223 -> c_3327223.m_2027688(this::m_3960166));
        C_6383824 c_63838242 = this.m_2540837(
            this.f_3099365 + " for block_state",
            this.m_6724949().m_2073957(C_3580359.f_5092771),
            c_2062529 -> c_2062529.m_9613191(C_3580359.m_4619061(), c_8215692 -> {
                Optional<String> optional = c_8215692.m_4434135("Name").flatMap(C_8215692::m_4405949);
                return optional.isPresent() ? c_8215692.m_8354728("Name", c_8215692.m_7591689(this.m_3960166(optional.get()))) : c_8215692;
            })
        );
        return C_6383824.m_1918997(c_6383824, c_63838242);
    }

    protected abstract String m_3960166(String string);

    public static C_2182729 m_7519824(C_2367458 c_2367458, String string, final Function<String, String> function) {
        return new C_8473338(c_2367458, string) {
            @Override
            protected String m_3960166(String string) {
                return function.apply(string);
            }
        };
    }
}

