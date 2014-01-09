package net.minecraft.snooper;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.TimerTask;
import net.minecraft.util.HttpUtil;

class Snooper__6066025 extends TimerTask {
    Snooper__6066025(Snooper var1) {
        this.f_3203363 = var1;
    }

    @Override
    public void run() {
        if (Snooper.m_9178283(this.f_3203363).isSnooperEnabled()) {
            HashMap var1;
            synchronized (Snooper.m_0535717(this.f_3203363)) {
                var1 = Maps.newHashMap(Snooper.m_5978955(this.f_3203363));
                if (Snooper.m_9430109(this.f_3203363) == 0) {
                    var1.putAll(Snooper.m_3163717(this.f_3203363));
                }

                var1.put("snooper_count", Snooper.m_7077062(this.f_3203363));
                var1.put("snooper_token", Snooper.m_4672500(this.f_3203363));
            }

            HttpUtil.post(Snooper.m_8393031(this.f_3203363), var1, true);
        }
    }
}

