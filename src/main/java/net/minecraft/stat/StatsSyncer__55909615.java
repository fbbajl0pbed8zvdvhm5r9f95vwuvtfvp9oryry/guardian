package net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class StatsSyncer__55909615 extends Thread {
    StatsSyncer__55909615(StatsSyncer var1) {
        this.f_62157457 = var1;
    }

    @Override
    public void run() {
        try {
            if (StatsSyncer.m_95171803(this.f_62157457) != null) {
                StatsSyncer.m_93117765(
                    this.f_62157457,
                    StatsSyncer.m_95171803(this.f_62157457),
                    StatsSyncer.m_65120841(this.f_62157457),
                    StatsSyncer.m_79210703(this.f_62157457),
                    StatsSyncer.m_54103793(this.f_62157457)
                );
            } else if (StatsSyncer.m_65120841(this.f_62157457).exists()) {
                StatsSyncer.m_13747221(
                    this.f_62157457,
                    StatsSyncer.m_53230402(
                        this.f_62157457,
                        StatsSyncer.m_65120841(this.f_62157457),
                        StatsSyncer.m_79210703(this.f_62157457),
                        StatsSyncer.m_54103793(this.f_62157457)
                    )
                );
            }
        } catch (Exception var5) {
            var5.printStackTrace();
        } finally {
            StatsSyncer.m_43383641(this.f_62157457, false);
        }
    }
}

