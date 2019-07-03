package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_06979176 {
    public final int f_11139338;
    public final String f_77852315;

    public C_06979176(int i, String string) {
        this.f_11139338 = i;
        this.f_77852315 = string;
    }

    @Environment(EnvType.CLIENT)
    public static class C_15791535 {
        private int f_29410516 = -1;
        private String f_06739282 = null;

        public C_06979176.C_15791535 m_89821285(int i) {
            this.f_29410516 = i;
            return this;
        }

        public C_06979176.C_15791535 m_76039774(String string) {
            this.f_06739282 = string;
            return this;
        }

        public C_06979176 m_84235312() {
            return new C_06979176(this.f_29410516, this.f_06739282);
        }
    }
}

