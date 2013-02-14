package net.minecraft.snooper;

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
                var1 = new HashMap(Snooper.m_5978955(this.f_3203363));
                var1.put("snooper_count", Snooper.m_7077062(this.f_3203363));
            }

            HttpUtil.post(Snooper.m_9178283(this.f_3203363).getLogger(), Snooper.m_8393031(this.f_3203363), var1, true);
        }
    }
}

