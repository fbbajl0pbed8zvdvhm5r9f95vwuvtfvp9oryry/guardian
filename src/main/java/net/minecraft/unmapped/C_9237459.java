package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;

public class C_9237459 {
    private final C_9566064 f_0480719;
    private final List<C_9237459.C_0145418> f_8598597 = Lists.newArrayList();

    public C_9237459(C_9566064 c_9566064) {
        this.f_0480719 = c_9566064;
    }

    public C_9237459 m_7766308(int i, C_2900586 c_2900586) {
        this.f_8598597.add(new C_9237459.C_0145418(i, c_2900586));
        return this;
    }

    public C_9566064 m_5265741() {
        this.f_8598597.stream().map(C_9237459.C_0145418::m_5402423).collect(Collectors.toSet()).forEach(this.f_0480719::m_4769681);
        this.f_8598597.forEach(c_0145418 -> {
            C_2900586 c_2900586 = c_0145418.m_5402423();
            this.f_0480719.m_3449172(c_2900586).forEach(c_8276666 -> c_8276666.m_7738922(c_0145418.m_0312327(), 0.0F));
            this.f_0480719.m_7233474(c_2900586).m_7738922(c_0145418.m_0312327(), 1.0F);
        });
        return this.f_0480719;
    }

    static class C_0145418 {
        private final int f_9299008;
        private final C_2900586 f_5921527;

        public C_0145418(int i, C_2900586 c_2900586) {
            this.f_9299008 = i;
            this.f_5921527 = c_2900586;
        }

        public int m_0312327() {
            return this.f_9299008;
        }

        public C_2900586 m_5402423() {
            return this.f_5921527;
        }
    }
}

