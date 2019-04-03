package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.Collectors;

public class C_62243747 {
    private final C_03262695 f_47282550;
    private final List<C_62243747.C_64366171> f_53107353 = Lists.newArrayList();

    public C_62243747(C_03262695 c_03262695) {
        this.f_47282550 = c_03262695;
    }

    public C_62243747 m_73146920(int i, C_39532271 c_39532271) {
        this.f_53107353.add(new C_62243747.C_64366171(i, c_39532271));
        return this;
    }

    public C_03262695 m_73247551() {
        this.f_53107353.stream().map(C_62243747.C_64366171::m_07741910).collect(Collectors.toSet()).forEach(this.f_47282550::m_16099664);
        this.f_53107353.forEach(c_64366171 -> {
            C_39532271 c_39532271 = c_64366171.m_07741910();
            this.f_47282550.m_26556390(c_39532271).forEach(c_34292371 -> c_34292371.m_38997833(c_64366171.m_07112112(), 0.0F));
            this.f_47282550.m_76783539(c_39532271).m_38997833(c_64366171.m_07112112(), 1.0F);
        });
        return this.f_47282550;
    }

    static class C_64366171 {
        private final int f_18735848;
        private final C_39532271 f_13390504;

        public C_64366171(int i, C_39532271 c_39532271) {
            this.f_18735848 = i;
            this.f_13390504 = c_39532271;
        }

        public int m_07112112() {
            return this.f_18735848;
        }

        public C_39532271 m_07741910() {
            return this.f_13390504;
        }
    }
}

