package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_7971178 {
    public final int f_6082223;
    public final String f_8745245;

    public C_7971178(int i, String string) {
        this.f_6082223 = i;
        this.f_8745245 = string;
    }

    @Environment(EnvType.CLIENT)
    public static class C_8401918 {
        private int f_1059393 = -1;
        private String f_1031140 = null;

        public C_7971178.C_8401918 m_1552180(int i) {
            this.f_1059393 = i;
            return this;
        }

        public C_7971178.C_8401918 m_4015295(String string) {
            this.f_1031140 = string;
            return this;
        }

        public C_7971178 m_6748500() {
            return new C_7971178(this.f_1059393, this.f_1031140);
        }
    }
}

