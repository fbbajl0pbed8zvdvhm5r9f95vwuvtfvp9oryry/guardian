package net.minecraft.stat;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class StatsSyncer__93080346 extends Thread {
    StatsSyncer__93080346(StatsSyncer var1, Map var2) {
        this.f_34944283 = var1;
        this.f_01650388 = var2;
    }

    @Override
    public void run() {
        try {
            StatsSyncer.m_93117765(
                this.f_34944283,
                this.f_01650388,
                StatsSyncer.m_94638805(this.f_34944283),
                StatsSyncer.m_01724761(this.f_34944283),
                StatsSyncer.m_79822285(this.f_34944283)
            );
        } catch (Exception var5) {
            var5.printStackTrace();
        } finally {
            StatsSyncer.m_43383641(this.f_34944283, false);
        }
    }
}

