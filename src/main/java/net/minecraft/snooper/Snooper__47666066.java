package net.minecraft.snooper;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.TimerTask;
import net.minecraft.util.HttpUtil;

class Snooper__47666066 extends TimerTask {
    Snooper__47666066(Snooper var1) {
        this.f_11878291 = var1;
    }

    @Override
    public void run() {
        if (Snooper.m_13734679(this.f_11878291).isSnooperEnabled()) {
            HashMap var1;
            synchronized (Snooper.m_04244518(this.f_11878291)) {
                var1 = Maps.newHashMap(Snooper.m_64167483(this.f_11878291));
                if (Snooper.m_76372754(this.f_11878291) == 0) {
                    var1.putAll(Snooper.m_11041284(this.f_11878291));
                }

                var1.put("snooper_count", Snooper.m_73271600(this.f_11878291));
                var1.put("snooper_token", Snooper.m_72661208(this.f_11878291));
            }

            HttpUtil.post(Snooper.m_74156176(this.f_11878291), var1, true);
        }
    }
}

