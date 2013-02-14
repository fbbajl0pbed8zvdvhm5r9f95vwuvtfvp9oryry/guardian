package net.minecraft.stat.StatsSyncer$net.minecraft.stat;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.stat.StatsSyncer;

@Environment(EnvType.CLIENT)
class StatsSyncer__2 extends Thread {
    StatsSyncer__2(StatsSyncer var1, Map var2) {
        this.f_1486309 = var1;
        this.f_1753356 = var2;
    }

    @Override
    public void run() {
        try {
            StatsSyncer.m_0294881(
                this.f_1486309,
                this.f_1753356,
                StatsSyncer.m_5128526(this.f_1486309),
                StatsSyncer.m_6718482(this.f_1486309),
                StatsSyncer.m_1594826(this.f_1486309)
            );
        } catch (Exception var5) {
            var5.printStackTrace();
        } finally {
            StatsSyncer.m_7680089(this.f_1486309, false);
        }
    }
}

