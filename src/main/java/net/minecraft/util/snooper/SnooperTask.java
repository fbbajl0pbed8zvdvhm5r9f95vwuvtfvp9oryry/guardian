package net.minecraft.util.snooper;

import java.util.HashMap;
import java.util.TimerTask;
import net.minecraft.client.util.NetworkUtils;

class SnooperTask extends TimerTask {
    SnooperTask(Snooper var1) {
        this.snooper = var1;
    }

    @Override
    public void run() {
        if (Snooper.isSnooped(this.snooper).isSnooperEnabled()) {
            HashMap var1;
            synchronized (Snooper.getLock(this.snooper)) {
                var1 = new HashMap(Snooper.method_2401(this.snooper));
                if (Snooper.method_8355(this.snooper) == 0) {
                    var1.putAll(Snooper.method_8356(this.snooper));
                }

                var1.put("snooper_count", Snooper.getSnoopedCount(this.snooper));
                var1.put("snooper_token", Snooper.method_8357(this.snooper));
            }

            NetworkUtils.post(Snooper.getSnooperUrl(this.snooper), var1, true);
        }
    }
}

