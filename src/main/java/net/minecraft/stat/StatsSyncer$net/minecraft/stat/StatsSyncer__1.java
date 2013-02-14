package net.minecraft.stat.StatsSyncer$net.minecraft.stat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.stat.StatsSyncer;

@Environment(EnvType.CLIENT)
class StatsSyncer__1 extends Thread {
    StatsSyncer__1(StatsSyncer var1) {
        this.f_7402497 = var1;
    }

    @Override
    public void run() {
        try {
            if (StatsSyncer.m_4567606(this.f_7402497) != null) {
                StatsSyncer.m_0294881(
                    this.f_7402497,
                    StatsSyncer.m_4567606(this.f_7402497),
                    StatsSyncer.m_6237796(this.f_7402497),
                    StatsSyncer.m_5478809(this.f_7402497),
                    StatsSyncer.m_3503104(this.f_7402497)
                );
            } else if (StatsSyncer.m_6237796(this.f_7402497).exists()) {
                StatsSyncer.m_4192310(
                    this.f_7402497,
                    StatsSyncer.m_4472146(
                        this.f_7402497, StatsSyncer.m_6237796(this.f_7402497), StatsSyncer.m_5478809(this.f_7402497), StatsSyncer.m_3503104(this.f_7402497)
                    )
                );
            }
        } catch (Exception var5) {
            var5.printStackTrace();
        } finally {
            StatsSyncer.m_7680089(this.f_7402497, false);
        }
    }
}

